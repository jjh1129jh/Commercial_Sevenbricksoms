package com.sevenbricksoms.service.web.webmanagerattendancehist.impl;

import com.popbill.api.KakaoService;
import com.popbill.api.PopbillException;
import com.popbill.api.kakao.KakaoButton;
import com.popbill.api.kakao.KakaoReceiver;
import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webkakao.WebKakaoSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakaotemplate.WebKakaoTemplateSqlMapDAO;
import com.sevenbricksoms.dao.web.webmanagerattendancehist.WebManagerAttendanceHistSqlMapDAO;
import com.sevenbricksoms.dao.web.webmanager.WebManagerSqlMapDAO;
import com.sevenbricksoms.service.web.webmanagerattendancehist.WebManagerAttendanceHistService;
import com.sevenbricksoms.util.ValidationCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@Service("WebManagerAttendanceHistService")
public class WebManagerAttendanceHistServiceImpl implements WebManagerAttendanceHistService{

	@Autowired
	private WebManagerAttendanceHistSqlMapDAO webManagerAttendanceHistSqlMapDAO;

	@Autowired
	private WebManagerSqlMapDAO webManagerSqlMapDAO;

	@Value("${RECEIVE_MANAGER_PHONE_NUMBER}")
	String RECEIVE_MANAGER_PHONE_NUMBER;

    @Autowired
    private WebKakaoSqlMapDAO webKakaoSqlMapDAO;

	@Autowired
	private WebKakaoTemplateSqlMapDAO webKakaoTemplateSqlMapDAO;

	/*Popbill*/
    @Autowired
    private KakaoService kakaoService;

    @Value("${corpNum}")
	String corpNum;

    @Value("${userId}")
	String userId;

    @Value("${senderName}")
	String senderName;

    @Value("${senderPhoneNumber}")
	String senderPhoneNumber;

	/**
	 * 출퇴근 이력 정보 리스트 조회 (List)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectListManagerAttendanceHist(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebManagerAttendanceHistServiceImpl selectListManagerAttendanceHist START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("sbManagerId  : "+paramMap.get("sbManagerId"));
		log.debug("searchDate   : "+paramMap.get("searchDate"));

		try{
			List<Map<String, Object>> totalCountListMap = webManagerAttendanceHistSqlMapDAO.selectTotalManagerAttendanceHistCount(paramMap);
			List<Map<String, Object>> listMap = webManagerAttendanceHistSqlMapDAO.selectListManagerAttendanceHist(paramMap);

			map.put("msgCode", Constants.OK);
			map.put("success","true");
			map.put("totalCount",totalCountListMap.get(0).get("totalCount"));
			map.put("rows",listMap);
			
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebManagerAttendanceHistServiceImpl selectListManagerAttendanceHist END");
		return map;
	}

	/**
	 * 출퇴근 체크
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectManagerAttendanceHistEndYnCheck(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebManagerAttendanceHistServiceImpl selectManagerAttendanceHistEndYnCheck START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbManagerId  : "+paramMap.get("sbManagerId"));

		try{
			List<Map<String, Object>> listMap = webManagerAttendanceHistSqlMapDAO.selectManagerAttendanceHistEndYnCheck(paramMap);
			if(0 < listMap.size()){
				String endYn = String.valueOf(listMap.get(0).get("endYn"));
				if(("Y").equals(endYn)){
					// 퇴근완료일 때 출근 누르도록 checkYn을 N으로 넘김
					map.put("checkYn", "N");
					map.put("msgDesc", "출근하기 클릭 후 입실해 주시기 바랍니다.");
				}else if(("N").equals(endYn)){
					map.put("checkYn", "Y");
				}

			}else{
				// 출근 데이터가 없을 때 출근 누르도록 checkYn을 N으로 넘김
				map.put("checkYn", "N");
				map.put("msgDesc", "출근하기 클릭 후 입실해 주시기 바랍니다.");
			}

			map.put("msgCode", Constants.OK);
			map.put("success","true");

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebManagerAttendanceHistServiceImpl selectManagerAttendanceHistEndYnCheck END");
		return map;
	}

	/**
	 * 출퇴근 이력 정보 등록
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertManagerAttendanceHist(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebManagerAttendanceHistServiceImpl insertManagerAttendanceHist START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbManagerId      : "+paramMap.get("sbManagerId"));
		log.debug("sbCompanyId      : "+paramMap.get("sbCompanyId"));

		try{
			boolean check  = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));
			
			String sbCompanyId = String.valueOf(paramMap.get("sbCompanyId"));


			/*List<Map<String, Object>> listMap = webManagerAttendanceHistSqlMapDAO.selectManagerAttendanceHist(paramMap);
			int listMapSize = listMap.size();

			if(0<listMapSize){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc", "이미 출근하셨습니다.");
			}*/

			if(true == check){
				String chatManagerAttendanceHistId = ("MAH").concat(String.valueOf(System.currentTimeMillis()));
				paramMap.put("tId",tId);
				paramMap.put("tDate",tDate);
				paramMap.put("chatManagerAttendanceHistId",chatManagerAttendanceHistId);
				paramMap.put("sbManagerId", paramMap.get("sbManagerId"));
				webManagerAttendanceHistSqlMapDAO.insertManagerAttendanceHist(paramMap);
				log.debug("chatManagerAttendanceHistId :"+paramMap.get("id"));
				paramMap.put("chatManagerAttendanceHistId", paramMap.get("id"));
				map.put("chatManagerAttendanceHistId", paramMap.get("chatManagerAttendanceHistId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "등록되었습니다.");
			}

			// 리얼스터디 학원만
			if(true == check && ("C162849750816300000000001").equals(sbCompanyId)){
				// 관리자에게 출근 메시지 전송
				String [] receivePhoneNumberArr = RECEIVE_MANAGER_PHONE_NUMBER.split(",");

				if(0<receivePhoneNumberArr.length){
					// 선생님 조회
					List<Map<String, Object>> listMap = webManagerAttendanceHistSqlMapDAO.selectManagerAttendanceHist(paramMap);
					String sbManagerId    = String.valueOf(listMap.get(0).get("sbManagerId"));
					String orgManagerName = String.valueOf(listMap.get(0).get("orgManagerName"));
					String startTime      = String.valueOf(listMap.get(0).get("startTime"));


					for(int i=0; i<receivePhoneNumberArr.length; i++){
						// 템플릿 조회
						String templateCode = "024090000583";
						paramMap.put("templateCode", templateCode);
						List<Map<String, Object>> templateListMap = webKakaoTemplateSqlMapDAO.selectKakaoTemplate(paramMap);
						String kakaoContent = String.valueOf(templateListMap.get(0).get("content"));


						String receiverNumber = receivePhoneNumberArr[i];


						log.debug("corpNum              :"+corpNum);
						log.debug("userId               :"+userId);
						log.debug("senderName           :"+senderName);
						log.debug("senderPhoneNumber    :"+senderPhoneNumber);
						log.debug("receiverNumber       :"+receiverNumber);

						// 알림톡 등록
						HashMap<String, Object> kakaoInsertParamMap = new HashMap<String, Object>();
						kakaoInsertParamMap.put("regId",sbManagerId);
						kakaoInsertParamMap.put("modId",sbManagerId);
						kakaoInsertParamMap.put("sbUserId",sbManagerId);
						kakaoInsertParamMap.put("userName",orgManagerName);
						kakaoInsertParamMap.put("receiver",receiverNumber);
						kakaoInsertParamMap.put("templateCode", paramMap.get("templateCode"));
						kakaoInsertParamMap.put("state","R");
						kakaoInsertParamMap.put("tId", tId);
						kakaoInsertParamMap.put("tDate", tDate);
						kakaoInsertParamMap.put("sender",senderPhoneNumber);
						kakaoInsertParamMap.put("popbillState", 0);
						kakaoInsertParamMap.put("kakaoType", "IN");
						kakaoInsertParamMap.put("chatKakaoId", ("K").concat(String.valueOf(System.currentTimeMillis())));

						// 알림톡 내용
						String content = kakaoContent;
						content = content.replace("#{선생님명}", orgManagerName);
						content = content.replace("#{시간}", startTime);
						kakaoInsertParamMap.put("content",content);
						webKakaoSqlMapDAO.insertKakao(kakaoInsertParamMap);


						// kakao 상태 수정
						HashMap<String, Object> kakaoUpdateParamMap = new HashMap<String, Object>();
						kakaoUpdateParamMap.put("oldState", "R");
						kakaoUpdateParamMap.put("chgState", "G");
						kakaoUpdateParamMap.put("modId", sbManagerId);
						kakaoUpdateParamMap.put("chatKakaoId", kakaoInsertParamMap.get("id"));
						kakaoUpdateParamMap.put("sendDateYn", "N");
						webKakaoSqlMapDAO.updateKakaoState(kakaoUpdateParamMap);
						KakaoReceiver[] receivers = new KakaoReceiver[1];

						KakaoReceiver msg = new KakaoReceiver();
						msg.setReceiverNum(receiverNumber); // 수신번호
						msg.setReceiverName(orgManagerName);      // 수신자명
						msg.setMessage(content);            // 알림톡 템플릿 내용

						receivers[0] = msg;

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

						// 로컬에서는 주석
						/*try {
							receiptNum = kakaoService.sendATS(corpNum, templateCode, senderPhoneNumber, altSendType, receivers, sndDT, userId, requestNum, btns);

						} catch (PopbillException e){
							log.debug("오류 코드   :" + e.getCode());
							log.debug("오류 메시지 :" + e.getMessage());
						}*/

						// kakao 상태 수정
						kakaoUpdateParamMap = new HashMap<String, Object>();
						kakaoUpdateParamMap.put("oldState", "G");
						kakaoUpdateParamMap.put("chgState", "Y");
						kakaoUpdateParamMap.put("modId", sbManagerId);
						kakaoUpdateParamMap.put("chatKakaoId", kakaoInsertParamMap.get("id"));
						kakaoUpdateParamMap.put("receiptNum", receiptNum);
						kakaoUpdateParamMap.put("sendDateYn", "Y");
						webKakaoSqlMapDAO.updateKakaoState(kakaoUpdateParamMap);
					}
				}
			}

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebManagerAttendanceHistServiceImpl insertManagerAttendanceHist END");
		return map;
	}

	/**
	 * 출퇴근 이력 정보 수정
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateManagerAttendanceHist(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebManagerAttendanceHistServiceImpl updateManagerAttendanceHist START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("sbManagerId         : "+paramMap.get("sbManagerId"));
		log.debug("sbCompanyId         : "+paramMap.get("sbCompanyId"));

		try{
			boolean check  = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String sbManagerId = String.valueOf(paramMap.get("sbManagerId"));
			String sbCompanyId = String.valueOf(paramMap.get("sbCompanyId"));

			if(true != ValidationCheckUtil.emptyCheck(sbManagerId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","선생님 식별자 정보가 없습니다.");
			}

			// 제일 마지막 출퇴근 이력 조회
			List<Map<String, Object>> listMap = webManagerAttendanceHistSqlMapDAO.selectManagerAttendanceHistLast(paramMap);
			int listMapSize = listMap.size();

			if(0<listMapSize){
				paramMap.put("chatManagerAttendanceHistId", listMap.get(0).get("chatManagerAttendanceHistId"));
			}else{
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","출퇴근 이력 정보가 없습니다.");
			}

			if(true == check){
				webManagerAttendanceHistSqlMapDAO.updateManagerAttendanceHist(paramMap);
				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");


				List<Map<String, Object>> listMap2 = webManagerAttendanceHistSqlMapDAO.selectManagerAttendanceHist(paramMap);
				map.put("rows", listMap2);
			}

			// 리얼스터디 학원만
			if(true == check && ("C162849750816300000000001").equals(sbCompanyId)){
				// 관리자에게 퇴근 메시지 전송
				String [] receivePhoneNumberArr = RECEIVE_MANAGER_PHONE_NUMBER.split(",");

				if(0<receivePhoneNumberArr.length){
					// 선생님 조회
					List<Map<String, Object>> listMap2 = webManagerAttendanceHistSqlMapDAO.selectManagerAttendanceHist(paramMap);
					String sbManagerId2   = String.valueOf(listMap2.get(0).get("sbManagerId"));
					String orgManagerName = String.valueOf(listMap2.get(0).get("orgManagerName"));
					String endTime        = String.valueOf(listMap2.get(0).get("endTime"));


					for(int i=0; i<receivePhoneNumberArr.length; i++){
						// 템플릿 조회
						String templateCode = "024090000584";
						paramMap.put("templateCode", templateCode);
						List<Map<String, Object>> templateListMap = webKakaoTemplateSqlMapDAO.selectKakaoTemplate(paramMap);
						String kakaoContent = String.valueOf(templateListMap.get(0).get("content"));


						String receiverNumber = receivePhoneNumberArr[i];


						log.debug("corpNum              :"+corpNum);
						log.debug("userId               :"+userId);
						log.debug("senderName           :"+senderName);
						log.debug("senderPhoneNumber    :"+senderPhoneNumber);
						log.debug("receiverNumber       :"+receiverNumber);

						// 알림톡 등록
						HashMap<String, Object> kakaoInsertParamMap = new HashMap<String, Object>();
						kakaoInsertParamMap.put("regId",sbManagerId2);
						kakaoInsertParamMap.put("modId",sbManagerId2);
						kakaoInsertParamMap.put("sbUserId",sbManagerId2);
						kakaoInsertParamMap.put("userName",orgManagerName);
						kakaoInsertParamMap.put("receiver",receiverNumber);
						kakaoInsertParamMap.put("templateCode", paramMap.get("templateCode"));
						kakaoInsertParamMap.put("state","R");
						kakaoInsertParamMap.put("tId", tId);
						kakaoInsertParamMap.put("tDate", tDate);
						kakaoInsertParamMap.put("sender",senderPhoneNumber);
						kakaoInsertParamMap.put("popbillState", 0);
						kakaoInsertParamMap.put("kakaoType", "OUT");
						kakaoInsertParamMap.put("chatKakaoId", ("K").concat(String.valueOf(System.currentTimeMillis())));

						// 알림톡 내용
						String content = kakaoContent;
						content = content.replace("#{선생님명}", orgManagerName);
						content = content.replace("#{시간}", endTime);
						kakaoInsertParamMap.put("content",content);
						webKakaoSqlMapDAO.insertKakao(kakaoInsertParamMap);


						// kakao 상태 수정
						HashMap<String, Object> kakaoUpdateParamMap = new HashMap<String, Object>();
						kakaoUpdateParamMap.put("oldState", "R");
						kakaoUpdateParamMap.put("chgState", "G");
						kakaoUpdateParamMap.put("modId", sbManagerId2);
						kakaoUpdateParamMap.put("chatKakaoId", kakaoInsertParamMap.get("id"));
						kakaoUpdateParamMap.put("sendDateYn", "N");
						webKakaoSqlMapDAO.updateKakaoState(kakaoUpdateParamMap);
						KakaoReceiver[] receivers = new KakaoReceiver[1];

						KakaoReceiver msg = new KakaoReceiver();
						msg.setReceiverNum(receiverNumber); // 수신번호
						msg.setReceiverName(orgManagerName);      // 수신자명
						msg.setMessage(content);            // 알림톡 템플릿 내용

						receivers[0] = msg;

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

						// 로컬에서는 주석
						/*try {
							receiptNum = kakaoService.sendATS(corpNum, templateCode, senderPhoneNumber, altSendType, receivers, sndDT, userId, requestNum, btns);

						} catch (PopbillException e){
							log.debug("오류 코드   :" + e.getCode());
							log.debug("오류 메시지 :" + e.getMessage());
						}*/

						// kakao 상태 수정
						kakaoUpdateParamMap = new HashMap<String, Object>();
						kakaoUpdateParamMap.put("oldState", "G");
						kakaoUpdateParamMap.put("chgState", "Y");
						kakaoUpdateParamMap.put("modId", sbManagerId2);
						kakaoUpdateParamMap.put("chatKakaoId", kakaoInsertParamMap.get("id"));
						kakaoUpdateParamMap.put("receiptNum", receiptNum);
						kakaoUpdateParamMap.put("sendDateYn", "Y");
						webKakaoSqlMapDAO.updateKakaoState(kakaoUpdateParamMap);
					}
				}
			}

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebManagerAttendanceHistServiceImpl updateManagerAttendanceHist END");
		return map;
	}
}
