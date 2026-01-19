
package com.sevenbricksoms.service.web.webpaymenthist.impl;

import com.popbill.api.KakaoService;
import com.popbill.api.PopbillException;
import com.popbill.api.kakao.KakaoButton;
import com.popbill.api.kakao.KakaoReceiver;
import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webcoupon.WebCouponSqlMapDAO;
import com.sevenbricksoms.dao.web.webimppghist.WebImpPgHistSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakao.WebKakaoSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakaotemplate.WebKakaoTemplateSqlMapDAO;
import com.sevenbricksoms.dao.web.webmerchantuid.WebMerchantUidSqlMapDAO;
import com.sevenbricksoms.dao.web.webpaymenthist.WebPaymentHistSqlMapDAO;
import com.sevenbricksoms.dao.web.webpolicyagreement.WebPolicyAgreementSqlMapDAO;
import com.sevenbricksoms.dao.web.webproduct.WebProductSqlMapDAO;
import com.sevenbricksoms.dao.web.webuser.WebUserSqlMapDAO;
import com.sevenbricksoms.service.web.webpaymenthist.WebPaymentHistService;
import com.sevenbricksoms.util.ValidationCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHeaders;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Slf4j
@Service("WebPaymentHistService")
public class WebPaymentHistServiceImpl implements WebPaymentHistService{

	@Autowired
	private WebPaymentHistSqlMapDAO webPaymentHistSqlMapDAO;

	@Autowired
	private WebPolicyAgreementSqlMapDAO webPolicyAgreementSqlMapDAO;

	@Autowired
	private WebProductSqlMapDAO webProductSqlMapDAO;

	@Autowired
	private WebMerchantUidSqlMapDAO webMerchantUidSqlMapDAO;

	@Autowired
	private WebImpPgHistSqlMapDAO webImpPgHistSqlMapDAO;

	@Autowired
	private WebUserSqlMapDAO webUserSqlMapDAO;

	@Autowired
	private WebCouponSqlMapDAO webCouponSqlMapDAO;

    @Autowired
    private WebKakaoSqlMapDAO webKakaoSqlMapDAO;

    @Autowired
    private WebKakaoTemplateSqlMapDAO webKakaoTemplateSqlMapDAO;

    /*Popbill*/
    @Autowired
    private KakaoService kakaoService;

    @Value("${PORTONE_API_IMP_KEY}")
	String PORTONE_API_IMP_KEY;

	@Value("${PORTONE_API_IMP_SECRET}")
	String PORTONE_API_IMP_SECRET;

	@Value("${PORTONE_API_BASE_URL}")
	String PORTONE_API_BASE_URL;

	@Value("${PORTONE_API_GET_TOKEN_PATH}")
	String PORTONE_API_GET_TOKEN_PATH;

	@Value("${PORTONE_API_PAYMENT_PATH}")
	String PORTONE_API_PAYMENT_PATH;

    @Value("${corpNum}")
    String corpNum;

    @Value("${userId}")
    String userId;

    @Value("${senderName}")
    String senderName;

    @Value("${senderPhoneNumber}")
    String senderPhoneNumber;

    @Value("${RECEIVE_MANAGER_PHONE_NUMBER}")
    String RECEIVE_MANAGER_PHONE_NUMBER;

	/**
	 * 결제이력 정보 리스트 조회 (List)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectListPaymentHist(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebPaymentHistServiceImpl selectListPaymentHist START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("searchStartDate      : "+paramMap.get("searchStartDate"));
		log.debug("searchEndDate        : "+paramMap.get("searchEndDate"));
		log.debug("searchStatus         : "+paramMap.get("searchStatus"));
		log.debug("start                : "+paramMap.get("start"));
		log.debug("limit                : "+paramMap.get("limit"));

		try{
			List<Map<String, Object>> totalCountListMap = webPaymentHistSqlMapDAO.selectTotalPaymentHistCount(paramMap);
			List<Map<String, Object>> listMap = webPaymentHistSqlMapDAO.selectListPaymentHist(paramMap);

			map.put("msgCode", Constants.OK);
			map.put("success","true");
			map.put("totalCount",totalCountListMap.get(0).get("totalCount"));
			map.put("rows",listMap);
			
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebPaymentHistServiceImpl selectListPaymentHist END");
		return map;
	}

	/**
	 * 결제이력 상세 조회 (모바일) - 조회 후 업데이트
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectPaymentHistCompleteMobile(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebPaymentHistServiceImpl selectPaymentHistCompleteMobile START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId      : "+paramMap.get("sbUserId"));
		log.debug("imp_uid       : "+paramMap.get("imp_uid"));
		log.debug("merchant_uid  : "+paramMap.get("merchant_uid"));
		log.debug("error_code    : "+paramMap.get("error_code"));
		log.debug("error_msg     : "+paramMap.get("error_msg"));

		try{
			String paymentYn = "N";

			paramMap.put("impUid", paramMap.get("imp_uid"));
			paramMap.put("merchantUid", paramMap.get("merchant_uid"));
			paramMap.put("errorCode", paramMap.get("error_code"));
			paramMap.put("errorMsg", paramMap.get("error_msg"));

			HashMap<String, Object> paymentsParamMap = new HashMap<String, Object>();
			String accessToken = "";

            // 인증 토큰 발급
			accessToken = getToken();

			paymentsParamMap.put("imp_uid", paramMap.get("imp_uid"));
			paymentsParamMap.put("merchant_uid", paramMap.get("merchant_uid"));

			if(true == ValidationCheckUtil.emptyCheck(accessToken)){

				HashMap<String, Object> paymentMap = payments(paymentsParamMap, accessToken);

				String responseCode = String.valueOf(paymentMap.get("code"));
				String responseMessage = String.valueOf(paymentMap.get("message"));

				if(("0").equals(responseCode)){
					String status = "";
					String usingStatus = "";

					HashMap<String, Object> updateMap = new HashMap<String, Object>();
					HashMap<String, Object> responseMap = new HashMap<String, Object>();
					updateMap.put("modId", paramMap.get("modId"));
					updateMap.put("sbUserId", paramMap.get("sbUserId"));

					responseMap = (HashMap<String, Object>) paymentMap.get("response");
//					updateMap.put("success", responseMap.get("success")); // 파라미터 넘어오지 않음
					updateMap.put("errorCode", paramMap.get("errorCode"));
					updateMap.put("errorMsg", paramMap.get("errorMsg"));
					updateMap.put("impUid", responseMap.get("imp_uid"));
					updateMap.put("merchantUid", responseMap.get("merchant_uid"));
					updateMap.put("payMethod", responseMap.get("pay_method"));
					updateMap.put("paidAmount", responseMap.get("amount"));
					updateMap.put("status", responseMap.get("status"));
					updateMap.put("name", responseMap.get("name"));
					updateMap.put("pgProvider", responseMap.get("pg_provider"));
					updateMap.put("embPgProvider", responseMap.get("emb_pg_provider"));
					updateMap.put("pgTid", responseMap.get("pg_tid"));
					updateMap.put("buyerName", responseMap.get("buyer_name"));
					updateMap.put("buyerEmail", responseMap.get("buyer_email"));
					updateMap.put("buyerTel", responseMap.get("buyer_tel"));
					updateMap.put("buyerAddr", responseMap.get("buyer_addr"));
					updateMap.put("buyerPostCode", responseMap.get("buyer_postcode"));
					updateMap.put("cardName", responseMap.get("card_name"));
					updateMap.put("cardNumber", responseMap.get("card_number"));
					updateMap.put("cardQuota", responseMap.get("card_quota"));
					updateMap.put("customData", responseMap.get("custom_data"));
					updateMap.put("paidAt", responseMap.get("paid_at"));
					updateMap.put("receiptUrl", responseMap.get("receipt_url"));
					updateMap.put("applyNum", responseMap.get("apply_num"));
					updateMap.put("vbankNum", responseMap.get("vbank_num"));
					updateMap.put("vbankName", responseMap.get("vbank_name"));
					updateMap.put("vbankHolder", responseMap.get("vbank_holder"));
					updateMap.put("vbankDate", responseMap.get("vbank_date"));
					if(("paid").equals(String.valueOf(responseMap.get("status")))) {
						updateMap.put("success", "true");
						status = "G";
						usingStatus = "G";
						paymentYn = "Y";
					}else{
						updateMap.put("success", "false");
						status = "N";
						usingStatus = "N";
						paymentYn = "N";
					}

					// 아임포트 히스토리 업데이트
					// merchantUid 매칭
					List<Map<String, Object>> listMap = webImpPgHistSqlMapDAO.selectImpPgHist(paramMap);
					updateMap.put("sbImpPgHistId", listMap.get(0).get("sbImpPgHistId"));

					webImpPgHistSqlMapDAO.updateImpPgHist(updateMap);


					// 결제내역 히스토리 업데이트
					// paymentDateType
					// A : 연장기간이 남아있는 경우 -> startDate = endDate 1일 추가
					// B : 연장기간이 지난 경우 -> startDate = 오늘 일자
					// C : 데이터가 없는 경우 -> startDate = 오늘 일자
					List<Map<String, Object>> userListMap = webUserSqlMapDAO.selectUserServiceDate(paramMap);

					HashMap<String, Object> updateMap2 = new HashMap<String, Object>();
					updateMap2 = updateMap;

					// merchantUid 매칭
					List<Map<String, Object>> listMap2 = webPaymentHistSqlMapDAO.selectPaymentHist(paramMap);
					String sbProductId = "";


					if(listMap2.size()>0){
						for(int i=0; i< listMap2.size(); i++){
							sbProductId = String.valueOf(listMap2.get(i).get("sbProductId"));
							updateMap2.put("sbPaymentHistId", listMap2.get(i).get("sbPaymentHistId"));
							updateMap2.put("sbUserId", userListMap.get(i).get("sbUserId"));
							updateMap2.put("status", status);
							updateMap2.put("usingStatus", usingStatus);
							updateMap2.put("paymentDateType", userListMap.get(i).get("paymentDateType"));
							updateMap2.put("monthCount", listMap2.get(i).get("monthCount"));
							updateMap2.put("serviceStartDate", userListMap.get(i).get("serviceStartDate"));
							updateMap2.put("serviceEndDate", userListMap.get(i).get("serviceEndDate"));

							// 사용일자, 종료일자 업데이트
							webPaymentHistSqlMapDAO.updatePaymentHist(updateMap2);
							if(("G").equals(status)){
								webUserSqlMapDAO.updateUserServiceDate(updateMap2);
							}
						}

						map.put("msgCode", Constants.OK);
						map.put("success","true");
						map.put("paymentYn", paymentYn);
						if(("Y").equals(paymentYn)){
							map.put("msgDesc", "결제되었습니다.");
						}else{
							// 쿠폰 조회
							paramMap.put("sbProductId", sbProductId);
							List<Map<String, Object>> couponListMap = webProductSqlMapDAO.selectProductCheck(paramMap);
							map.put("couponNumber", couponListMap.get(0).get("couponNumber"));

							map.put("msgDesc", paramMap.get("errorMsg"));
						}
					}
				}
			}

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebPaymentHistServiceImpl selectPaymentHistCompleteMobile END");
		return map;
	}

	/**
	 * 결제이력 등록
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertPaymentHist(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebPaymentHistServiceImpl insertPaymentHist START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId             :"+paramMap.get("sbUserId"));
		log.debug("paymentType          :"+paramMap.get("paymentType"));
		log.debug("sbProductId          :"+paramMap.get("sbProductId"));
		log.debug("checkedPolicy        :"+paramMap.get("checkedPolicy"));

		try{
			boolean check = true;
			String tId = String.valueOf(System.currentTimeMillis());

			// 결제요청에 필요한 정보
			HashMap<String, Object> requestPayParamMap = new HashMap<String, Object>();

			String sbUserId            = String.valueOf(paramMap.get("sbUserId"));
			String paymentType         = String.valueOf(paramMap.get("paymentType"));
			String sbProductId         = String.valueOf(paramMap.get("sbProductId"));
			String checkedPolicy       = String.valueOf(paramMap.get("checkedPolicy"));

			if(true != ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","사용자 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(sbUserId,25)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","사용자 정보는 25자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(sbProductId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학습개월 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(sbProductId,25)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","이용권 식별자 정보는 25자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(paymentType)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","결제방법 정보가 없습니다.");
			}else{
				if(!("card").equals(paymentType) && !("vbank").equals(paymentType)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0145)");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(checkedPolicy)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","결제 동의 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(checkedPolicy,25)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","결제 동의 식별자 정보는 25자를 넘을 수 없습니다.");
				}
			}

			// 이용권 체크
			paramMap.put("tId", tId);
			List<Map<String, Object>> productCheckListMap = webProductSqlMapDAO.selectProductCheck(paramMap);
			int productCheckListMapSize = productCheckListMap.size();

			if(productCheckListMapSize==0){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","이용권 정보가 없습니다.");
			}else{
				paramMap.put("sbProductId", productCheckListMap.get(0).get("sbProductId"));
				paramMap.put("productName", productCheckListMap.get(0).get("productName"));
				paramMap.put("amount", productCheckListMap.get(0).get("amount"));
				paramMap.put("monthCount", productCheckListMap.get(0).get("monthCount"));
			}

			if(true == check){

				// 결제번호 조회
				List<Map<String, Object>> merchantUidListMap = webMerchantUidSqlMapDAO.selectMerchantUid(paramMap);
				String merchantUid = String.valueOf(merchantUidListMap.get(0).get("merchantUid"));
				requestPayParamMap.put("merchantUid", merchantUid);

				// 결제이력 등록
				String sbPaymentHistId = ("PH").concat(String.valueOf(System.currentTimeMillis()));
				paramMap.put("sbPaymentHistId", sbPaymentHistId);
				paramMap.put("status", "R");
				paramMap.put("usingStatus", "R");
				paramMap.put("merchantUid", merchantUid);

				webPaymentHistSqlMapDAO.insertPaymentHist(paramMap);
				paramMap.put("sbPaymentHistId", paramMap.get("id"));
			}

			// 아임포트 히스토리 등록
			if(true == check){
				String sbImpPgHistId = ("PG").concat(String.valueOf(System.currentTimeMillis()));

				HashMap<String, Object> insertImpMap = new HashMap<String, Object>();
				insertImpMap.put("tId", tId);
				insertImpMap.put("sbImpPgHistId", sbImpPgHistId);
				insertImpMap.put("sbUserId", sbUserId);
				insertImpMap.put("sbProductId", paramMap.get("sbProductId"));
				insertImpMap.put("merchantUid", paramMap.get("merchantUid"));
				insertImpMap.put("regId", paramMap.get("regId"));
				insertImpMap.put("modId", paramMap.get("modId"));

				webImpPgHistSqlMapDAO.insertImpPgHist(insertImpMap);
			}

			// 약관 등록
			if(true == check){
				HashMap<String, Object> policyMap = new HashMap<String, Object>();

				String selectId = String.valueOf(paramMap.get("checkedPolicy"));
				StringTokenizer selectData = new StringTokenizer(selectId, ",");

				while(selectData.hasMoreTokens()){//토큰이 계속 있을때 까지

					String policyAgreementId = ("PA").concat(String.valueOf(System.currentTimeMillis()));
					String data = selectData.nextToken();

					policyMap.put("regId", paramMap.get("sbUserId"));
					policyMap.put("modId", paramMap.get("sbUserId"));
					policyMap.put("tId", tId);
					policyMap.put("id", policyAgreementId);
					policyMap.put("sbPolicyId", data);
					policyMap.put("sbUserId", paramMap.get("sbUserId"));

					webPolicyAgreementSqlMapDAO.insertPolicyAgreement(policyMap);
				}
			}

			if(true == check){
				HashMap<String, Object> selectMap = new HashMap<String, Object>();
				selectMap.put("sbUserId", paramMap.get("sbUserId"));
				List<Map<String, Object>> listMap = webUserSqlMapDAO.selectUser(selectMap);

				requestPayParamMap.put("sbProductId", paramMap.get("sbProductId"));
				requestPayParamMap.put("productName", paramMap.get("productName"));
				requestPayParamMap.put("amount", paramMap.get("amount"));
				requestPayParamMap.put("email", listMap.get(0).get("loginId"));
				requestPayParamMap.put("userName", listMap.get(0).get("userName"));
				requestPayParamMap.put("phoneNumber", listMap.get(0).get("parentPhoneNumber"));
				requestPayParamMap.put("paymentType", paramMap.get("paymentType"));
				requestPayParamMap.put("monthCount", paramMap.get("monthCount"));

				List<Map<String, Object>> requestPayListMap = new ArrayList<Map<String,Object>>();
				requestPayListMap.add(requestPayParamMap);

				map.put("rows", requestPayListMap);
				map.put("msgCode", Constants.OK);
			}

		}catch(Exception e){
			e.printStackTrace();
            throw e;
		}
		log.debug("WebPaymentHistServiceImpl insertPaymentHist END");
		return map;
	}

	/**
	 * 결제이력 등록
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertPaymentHistCoupon(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebPaymentHistServiceImpl insertPaymentHistCoupon START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId             :"+paramMap.get("sbUserId"));
		log.debug("paymentType          :"+paramMap.get("paymentType"));
		log.debug("sbProductId          :"+paramMap.get("sbProductId"));
		log.debug("checkedPolicy        :"+paramMap.get("checkedPolicy"));
		log.debug("couponNumber         :"+paramMap.get("couponNumber"));

		try{
			boolean check = true;
			String tId = String.valueOf(System.currentTimeMillis());

			// 결제요청에 필요한 정보
			HashMap<String, Object> requestPayParamMap = new HashMap<String, Object>();

			String sbUserId            = String.valueOf(paramMap.get("sbUserId"));
			String paymentType         = String.valueOf(paramMap.get("paymentType"));
			String sbProductId         = String.valueOf(paramMap.get("sbProductId"));
			String checkedPolicy       = String.valueOf(paramMap.get("checkedPolicy"));
			String couponNumber        = String.valueOf(paramMap.get("couponNumber"));

			if(true != ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","사용자 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(sbUserId,25)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","사용자 정보는 25자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(sbProductId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학습개월 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(sbProductId,25)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","이용권 식별자 정보는 25자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(paymentType)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","결제방법 정보가 없습니다.");
			}else{
				if(!("card").equals(paymentType) && !("vbank").equals(paymentType)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0146)");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(checkedPolicy)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","결제 동의 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(checkedPolicy,25)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","결제 동의 식별자 정보는 25자를 넘을 수 없습니다.");
				}
			}

			// 이용권 체크
			paramMap.put("tId", tId);
			List<Map<String, Object>> productCheckListMap = webProductSqlMapDAO.selectProductCheck(paramMap);
			int productCheckListMapSize = productCheckListMap.size();

			if(productCheckListMapSize==0){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","이용권 정보가 없습니다.");
			}else{
				paramMap.put("sbProductId", productCheckListMap.get(0).get("sbProductId"));
				paramMap.put("productName", productCheckListMap.get(0).get("productName"));
				paramMap.put("amount", productCheckListMap.get(0).get("amount"));
				paramMap.put("monthCount", productCheckListMap.get(0).get("monthCount"));
			}

			// 쿠폰 체크
			if(true == ValidationCheckUtil.emptyCheck(couponNumber)){
				List<Map<String, Object>> couponCheckListMap = webCouponSqlMapDAO.selectCouponCheck(paramMap);
				int couponCheckListMapSize = couponCheckListMap.size();

				if(couponCheckListMapSize==0){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","쿠폰 정보가 없습니다.");
				}else{
					String expiryYn = String.valueOf(couponCheckListMap.get(0).get("expiryYn"));
					String discountType = String.valueOf(couponCheckListMap.get(0).get("discountType"));

					String monthCount = String.valueOf(paramMap.get("monthCount"));

					if(("Y").equals(expiryYn)){
						paramMap.put("sbCouponId", couponCheckListMap.get(0).get("sbCouponId"));

						// 할인 타입과 개월수에 따라 계산
						if(("C").equals(discountType)){
							// 개월수 추가

							int amount = Integer.parseInt(String.valueOf(paramMap.get("amount")));
							int addMonth = 0;

							if(("1").equals(monthCount)){
								addMonth = Integer.parseInt(String.valueOf(couponCheckListMap.get(0).get("discountAmount1")));
								int newMonthCount = Integer.parseInt(monthCount) + addMonth;
								paramMap.put("monthCount", newMonthCount);

							}else if(("3").equals(monthCount)){
								addMonth = Integer.parseInt(String.valueOf(couponCheckListMap.get(0).get("discountAmount2")));
								int newMonthCount = Integer.parseInt(monthCount) + addMonth;
								paramMap.put("monthCount", newMonthCount);

							}else if(("6").equals(monthCount)){
								addMonth = Integer.parseInt(String.valueOf(couponCheckListMap.get(0).get("discountAmount3")));
								int newMonthCount = Integer.parseInt(monthCount) + addMonth;
								paramMap.put("monthCount", newMonthCount);
							}

							paramMap.put("amount", amount);

							// 이용권명 쿠폰 개월수 추가
							String newProductName = String.valueOf(paramMap.get("productName")).concat(" (+ ").concat(String.valueOf(addMonth)).concat("개월)");
							paramMap.put("productName", newProductName);
						}else{
							// 쿠폰 결제 금액으로 계산

							int discountAmount = 0;

							if(("1").equals(monthCount)){
								discountAmount = Integer.parseInt(String.valueOf(couponCheckListMap.get(0).get("discountAmount1")));
							}else if(("3").equals(monthCount)){
								discountAmount = Integer.parseInt(String.valueOf(couponCheckListMap.get(0).get("discountAmount2")));
							}else if(("6").equals(monthCount)){
								discountAmount = Integer.parseInt(String.valueOf(couponCheckListMap.get(0).get("discountAmount3")));
							}

							int totalAmount = discountAmount;

							paramMap.put("amount", totalAmount);
						}

					}else{
						check = false;
						map.put("msgCode", Constants.FAIL);
						map.put("msgDesc","만료된 쿠폰입니다.");
					}
				}
			}

			if(true == check){

				// 결제번호 조회
				List<Map<String, Object>> merchantUidListMap = webMerchantUidSqlMapDAO.selectMerchantUid(paramMap);
				String merchantUid = String.valueOf(merchantUidListMap.get(0).get("merchantUid"));
				requestPayParamMap.put("merchantUid", merchantUid);

				// 결제이력 등록
				String sbPaymentHistId = ("PH").concat(String.valueOf(System.currentTimeMillis()));
				paramMap.put("sbPaymentHistId", sbPaymentHistId);
				paramMap.put("status", "R");
				paramMap.put("usingStatus", "R");
				paramMap.put("merchantUid", merchantUid);

				webPaymentHistSqlMapDAO.insertPaymentHist(paramMap);
				paramMap.put("sbPaymentHistId", paramMap.get("id"));
			}

			// 아임포트 히스토리 등록
			if(true == check){
				String sbImpPgHistId = ("PG").concat(String.valueOf(System.currentTimeMillis()));

				HashMap<String, Object> insertImpMap = new HashMap<String, Object>();
				insertImpMap.put("tId", tId);
				insertImpMap.put("sbImpPgHistId", sbImpPgHistId);
				insertImpMap.put("sbProductId", paramMap.get("sbProductId"));
				insertImpMap.put("merchantUid", paramMap.get("merchantUid"));
				insertImpMap.put("regId", paramMap.get("regId"));
				insertImpMap.put("modId", paramMap.get("modId"));

				webImpPgHistSqlMapDAO.insertImpPgHist(insertImpMap);
			}

			// 약관 등록
			if(true == check){
				HashMap<String, Object> policyMap = new HashMap<String, Object>();

				String selectId = String.valueOf(paramMap.get("checkedPolicy"));
				StringTokenizer selectData = new StringTokenizer(selectId, ",");

				while(selectData.hasMoreTokens()){//토큰이 계속 있을때 까지

					String policyAgreementId = ("PA").concat(String.valueOf(System.currentTimeMillis()));
					String data = selectData.nextToken();

					policyMap.put("regId", paramMap.get("sbUserId"));
					policyMap.put("modId", paramMap.get("sbUserId"));
					policyMap.put("tId", tId);
					policyMap.put("id", policyAgreementId);
					policyMap.put("sbPolicyId", data);
					policyMap.put("sbUserId", paramMap.get("sbUserId"));

					webPolicyAgreementSqlMapDAO.insertPolicyAgreement(policyMap);
				}
			}

			if(true == check){
				HashMap<String, Object> selectMap = new HashMap<String, Object>();
				selectMap.put("sbUserId", paramMap.get("sbUserId"));
				List<Map<String, Object>> listMap = webUserSqlMapDAO.selectUser(selectMap);

				requestPayParamMap.put("sbProductId", paramMap.get("sbProductId"));
				requestPayParamMap.put("productName", paramMap.get("productName"));
				requestPayParamMap.put("amount", paramMap.get("amount"));
				requestPayParamMap.put("email", listMap.get(0).get("loginId"));
				requestPayParamMap.put("userName", listMap.get(0).get("userName"));
				requestPayParamMap.put("phoneNumber", listMap.get(0).get("parentPhoneNumber"));
				requestPayParamMap.put("paymentType", paramMap.get("paymentType"));
				requestPayParamMap.put("monthCount", paramMap.get("monthCount"));

				List<Map<String, Object>> requestPayListMap = new ArrayList<Map<String,Object>>();
				requestPayListMap.add(requestPayParamMap);

				map.put("rows", requestPayListMap);
				map.put("msgCode", Constants.OK);
			}

		}catch(Exception e){
			e.printStackTrace();
            throw e;
		}
		log.debug("WebPaymentHistServiceImpl insertPaymentHistCoupon END");
		return map;
	}

	/**
	 * 결제이력 수정
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updatePaymentHist(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebPaymentHistServiceImpl updatePaymentHist START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId             :"+paramMap.get("sbUserId"));
		
		log.debug("success          : "+paramMap.get("success"));
		log.debug("status           : "+paramMap.get("status"));
		log.debug("receiptUrl       : "+paramMap.get("receiptUrl"));
		log.debug("pgType           : "+paramMap.get("pgType"));
		log.debug("pgTid            : "+paramMap.get("pgTid"));
		log.debug("pgProvider       : "+paramMap.get("pgProvider"));
		log.debug("payMethod        : "+paramMap.get("payMethod"));
		log.debug("paidAt           : "+paramMap.get("paidAt"));
		log.debug("paidAmount       : "+paramMap.get("paidAmount"));
		log.debug("name             : "+paramMap.get("name"));
		log.debug("merchantUid      : "+paramMap.get("merchantUid"));
		log.debug("impUid           : "+paramMap.get("impUid"));
		log.debug("customData       : "+paramMap.get("customData"));
		log.debug("currency         : "+paramMap.get("currency"));
		log.debug("cardQuota        : "+paramMap.get("cardQuota"));
		log.debug("cardNumber       : "+paramMap.get("cardNumber"));
		log.debug("cardName         : "+paramMap.get("cardName"));
		log.debug("buyerTel         : "+paramMap.get("buyerTel"));
		log.debug("buyerPostcode    : "+paramMap.get("buyerPostcode"));
		log.debug("buyerName        : "+paramMap.get("buyerName"));
		log.debug("buyerEmail       : "+paramMap.get("buyerEmail"));
		log.debug("buyerAddr        : "+paramMap.get("buyerAddr"));
		log.debug("bankName         : "+paramMap.get("bankName"));
		log.debug("applyNum         : "+paramMap.get("applyNum"));

		log.debug("monthCount       : "+paramMap.get("monthCount"));

		try{
			boolean check = true;
			String tId = String.valueOf(System.currentTimeMillis());

			String monthCount = String.valueOf(paramMap.get("monthCount"));
			int monthCount2 = 0;
			String status = "";
			String usingStatus = "";

			if(("true").equals(String.valueOf(paramMap.get("success")))){
				status = "G";
				usingStatus = "G";
			}else if(("false").equals(String.valueOf(paramMap.get("success")))){
				status = "N";
				usingStatus = "N";
			}

			if(true == ValidationCheckUtil.emptyCheck(monthCount)){
				monthCount2 = Integer.parseInt(monthCount);
			}

			// 아임포트 히스토리 업데이트
			if(true == check){

				HashMap<String, Object> updateMap = new HashMap<String, Object>();
				updateMap = paramMap;

				// merchantUid 매칭
				List<Map<String, Object>> listMap = webImpPgHistSqlMapDAO.selectImpPgHist(paramMap);
				updateMap.put("sbImpPgHistId", listMap.get(0).get("sbImpPgHistId"));

				webImpPgHistSqlMapDAO.updateImpPgHist(updateMap);
			}

			// 결제내역 히스토리 업데이트
			if(true == check){

				// paymentDateType
				// A : 연장기간이 남아있는 경우 -> startDate = endDate 1일 추가
				// B : 연장기간이 지난 경우 -> startDate = 오늘 일자
				// C : 데이터가 없는 경우 -> startDate = 오늘 일자
				List<Map<String, Object>> userListMap = webUserSqlMapDAO.selectUserServiceDate(paramMap);

				HashMap<String, Object> updateMap = new HashMap<String, Object>();
				updateMap = paramMap;

				// merchantUid 매칭
				List<Map<String, Object>> listMap2 = webPaymentHistSqlMapDAO.selectPaymentHist(paramMap);

				if(listMap2.size()>0){
					for(int i=0; i< listMap2.size(); i++){
						updateMap.put("sbPaymentHistId", listMap2.get(i).get("sbPaymentHistId"));
						updateMap.put("sbUserId", userListMap.get(i).get("sbUserId"));
						updateMap.put("status", status);
						updateMap.put("usingStatus", usingStatus);
						updateMap.put("paymentDateType", userListMap.get(i).get("paymentDateType"));
						updateMap.put("monthCount", paramMap.get("monthCount"));
						updateMap.put("serviceStartDate", userListMap.get(i).get("serviceStartDate"));
						updateMap.put("serviceEndDate", userListMap.get(i).get("serviceEndDate"));

						// 사용일자, 종료일자 업데이트
						webPaymentHistSqlMapDAO.updatePaymentHist(updateMap);
						if(("G").equals(status)){
							webUserSqlMapDAO.updateUserServiceDate(updateMap); // updateMap : 시작일, 종료일 return

                            // 알림톡
                            try {
                                LocalDateTime now = LocalDateTime.now();
                                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                                String formatedNow = now.format(formatter);

                                // 서비스 일자
                                String serviceStartDate = (String) updateMap.get("serviceStartDate");
                                String serviceEndDate = (String) updateMap.get("serviceEndDate");

                                // 구매자/상품명
                                String sbUserId = (String) userListMap.get(i).get("sbUserId");
                                String buyerName = (String) paramMap.get("buyerName");
                                String productName = (String) paramMap.get("name");

                                // 결제 금액
                                String formattedPrice = "0";
                                Object paidAmountObj = paramMap.get("paidAmount");

                                if (paidAmountObj != null) {
                                    // 숫자로 변환
                                    long price = Long.parseLong(String.valueOf(paidAmountObj));
                                    formattedPrice = String.format("%,d", price); // 세자리 콤마 적용
                                }

                                String notificationTalkYn = String.valueOf(String.valueOf(userListMap.get(i).get("notificationTalkYn")));
                                String parentName = String.valueOf(String.valueOf(userListMap.get(i).get("parentName")));
                                String parentPhoneNumber = String.valueOf(String.valueOf(userListMap.get(i).get("parentPhoneNumber")));

                                if ("Y".equals(notificationTalkYn)) {
                                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                    String tDate = simpleDateFormat.format(Long.parseLong(tId));

                                    // 템플릿 조회
                                    String templateCode = "025120000599";
                                    paramMap.put("templateCode", templateCode);
                                    List<Map<String, Object>> templateListMap = webKakaoTemplateSqlMapDAO.selectKakaoTemplate(paramMap);
                                    String kakaoContent = String.valueOf(templateListMap.get(0).get("content"));

                                    log.debug("corpNum              :"+corpNum);
                                    log.debug("userId               :"+userId);
                                    log.debug("senderName           :"+senderName);
                                    log.debug("senderPhoneNumber    :"+senderPhoneNumber);
                                    log.debug("receiverNumber       :"+parentPhoneNumber);

                                    // 알림톡 등록
                                    HashMap<String, Object> kakaoInsertParamMap = new HashMap<String, Object>();
                                    kakaoInsertParamMap.put("regId",sbUserId);
                                    kakaoInsertParamMap.put("modId",sbUserId);
                                    kakaoInsertParamMap.put("sbUserId",sbUserId);
                                    kakaoInsertParamMap.put("userName",buyerName);
                                    kakaoInsertParamMap.put("receiver",parentPhoneNumber);
                                    kakaoInsertParamMap.put("templateCode", paramMap.get("templateCode"));
                                    kakaoInsertParamMap.put("state","R");
                                    kakaoInsertParamMap.put("tId", tId);
                                    kakaoInsertParamMap.put("tDate", tDate);
                                    kakaoInsertParamMap.put("sender",senderPhoneNumber);
                                    kakaoInsertParamMap.put("popbillState", 0);
                                    kakaoInsertParamMap.put("kakaoType", "PG");
                                    kakaoInsertParamMap.put("chatKakaoId", ("K").concat(String.valueOf(System.currentTimeMillis())));

                                    // 알림톡 내용
                                    String content = kakaoContent;
                                    content = content.replace("#{학생명}", buyerName);
                                    content = content.replace("#{결제일자}", formatedNow);
                                    content = content.replace("#{상품명}", productName);
                                    content = content.replace("#{결제금액}", formattedPrice + "원");
                                    content = content.replace("#{시작일}", serviceStartDate);
                                    content = content.replace("#{종료일}", serviceEndDate);
                                    kakaoInsertParamMap.put("content",content);
                                    webKakaoSqlMapDAO.insertKakao(kakaoInsertParamMap);


                                    // kakao 상태 수정
                                    HashMap<String, Object> kakaoUpdateParamMap = new HashMap<String, Object>();
                                    kakaoUpdateParamMap.put("oldState", "R");
                                    kakaoUpdateParamMap.put("chgState", "G");
                                    kakaoUpdateParamMap.put("modId", sbUserId);
                                    kakaoUpdateParamMap.put("chatKakaoId", kakaoInsertParamMap.get("id"));
                                    kakaoUpdateParamMap.put("sendDateYn", "N");
                                    webKakaoSqlMapDAO.updateKakaoState(kakaoUpdateParamMap);
                                    KakaoReceiver[] receivers = new KakaoReceiver[2];

                                    // 학부모
                                    KakaoReceiver msg1 = new KakaoReceiver();
                                    msg1.setReceiverNum(parentPhoneNumber);
                                    msg1.setReceiverName(parentName);
                                    msg1.setMessage(content);
                                    receivers[0] = msg1;

                                    // 관리자
                                    KakaoReceiver msg2 = new KakaoReceiver();
                                    msg2.setReceiverNum(RECEIVE_MANAGER_PHONE_NUMBER);
                                    msg2.setReceiverName("문현경");
                                    msg2.setMessage(content);
                                    receivers[1] = msg2;

                                    String receiptNum = "미전송";

                                    // 예약전송일시, 형태(yyyyMMddHHmmss)
                                    String sndDT = "";

                                    // 전송요청번호
                                    // 파트너가 전송 건에 대해 관리번호를 구성하여 관리하는 경우 사용.
                                    // 1~36자리로 구성. 영문, 숫자, 하이픈(-), 언더바(_)를 조합하여 팝빌 회원별로 중복되지 않도록 할당.
                                    String requestNum = "";

                                    // 알림톡 버튼정보를 템플릿 신청시 기재한 버튼정보와 동일하게 전송하는 경우 null 처리.
                                    KakaoButton[] btns = null;

                                    // 대체문자 전송유형, 공백-미전송, C-알림톡 내용전송, A-대체문자 내용 전송
                                    String altSendType = "C";

                                    try {
                                        receiptNum = kakaoService.sendATS(corpNum, templateCode, senderPhoneNumber, altSendType, receivers, sndDT, userId, requestNum, btns);

                                    } catch (PopbillException e){
                                        log.debug("오류 코드   :" + e.getCode());
                                        log.debug("오류 메시지 :" + e.getMessage());
                                    }

                                    // kakao 상태 수정
                                    kakaoUpdateParamMap = new HashMap<String, Object>();
                                    kakaoUpdateParamMap.put("oldState", "G");
                                    kakaoUpdateParamMap.put("chgState", "Y");
                                    kakaoUpdateParamMap.put("modId", sbUserId);
                                    kakaoUpdateParamMap.put("chatKakaoId", kakaoInsertParamMap.get("id"));
                                    kakaoUpdateParamMap.put("receiptNum", receiptNum);
                                    kakaoUpdateParamMap.put("sendDateYn", "Y");
                                    webKakaoSqlMapDAO.updateKakaoState(kakaoUpdateParamMap);

                                    map.put("msgDesc", "발송 되었습니다.");
                                }

                            } catch (Exception e) {;
                                e.printStackTrace();
                            }
						}
					}

					map.put("msgCode", Constants.OK);
					if(("true").equals(String.valueOf(paramMap.get("success")))){
						map.put("msgDesc", "결제되었습니다.");
					}
				}
			}

		}catch(Exception e){
			e.printStackTrace();
            throw e;
		}
		log.debug("WebPaymentHistServiceImpl updatePaymentHist END");
		return map;
	}


	/**
	 * 인증 토큰 발급
	 */
	public String getToken(){

		HashMap<String, Object> bodyMap = new HashMap<String, Object>();

		bodyMap.put("imp_key", PORTONE_API_IMP_KEY);
		bodyMap.put("imp_secret", PORTONE_API_IMP_SECRET);

		WebClient webClient = WebClient.builder()
					.baseUrl(PORTONE_API_BASE_URL)
					.defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
					.build();

		Map<String, Object> response = webClient.post()
				.uri(PORTONE_API_GET_TOKEN_PATH)
				.bodyValue(bodyMap)
				.retrieve()
				.bodyToMono(Map.class)
				.block();

		String accessToken = "";

		if(("0").equals(String.valueOf(response.get("code")))){

			HashMap<String, Object> responseMap = new HashMap<String, Object>();
			responseMap = (HashMap<String, Object>) response.get("response");

			accessToken = String.valueOf(responseMap.get("access_token"));

			log.debug("accessToken : "+accessToken);
		}

		return accessToken;
	}

	/**
	 * 결제내역 단건조회
	 */
	public HashMap<String, Object> payments(HashMap<String, Object> paymentsParamMap, String accessToken){

		log.debug("imp_uid       : "+paymentsParamMap.get("imp_uid"));
		log.debug("merchant_uid  : "+paymentsParamMap.get("merchant_uid"));

		HashMap<String, Object> resultMap = new HashMap<String, Object>();

		String param = ("/").concat(String.valueOf(paymentsParamMap.get("imp_uid")));

		WebClient webClient = WebClient.builder()
					.baseUrl(PORTONE_API_BASE_URL)
					.defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
					.defaultHeader("Authorization", accessToken)
					.build();

		Map<String, Object> response = webClient.get()
				.uri(PORTONE_API_PAYMENT_PATH.concat(param))
				.retrieve()
				.bodyToMono(Map.class)
				.block();

		resultMap.put("code", response.get("code"));
		resultMap.put("message", response.get("message"));
		resultMap.put("response", response.get("response"));

		return resultMap;
	}
}
