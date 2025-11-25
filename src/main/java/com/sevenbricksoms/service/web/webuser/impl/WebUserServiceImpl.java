package com.sevenbricksoms.service.web.webuser.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webcategoryitem.WebCategoryItemSqlMapDAO;
import com.sevenbricksoms.dao.web.webhomeitem.WebHomeItemSqlMapDAO;
import com.sevenbricksoms.dao.web.webitem.WebItemSqlMapDAO;
import com.sevenbricksoms.dao.web.webphoneauth.WebPhoneAuthSqlMapDAO;
import com.sevenbricksoms.dao.web.webpolicyagreement.WebPolicyAgreementSqlMapDAO;
import com.sevenbricksoms.dao.web.webrecommendercode.WebRecommenderCodeSqlMapDAO;
import com.sevenbricksoms.dao.web.webstudytestenglish.WebStudyTestEnglishSqlMapDAO;
import com.sevenbricksoms.dao.web.webstudytestkorean.WebStudyTestKoreanSqlMapDAO;
import com.sevenbricksoms.dao.web.webstudytestmathematics.WebStudyTestMathematicsSqlMapDAO;
import com.sevenbricksoms.dao.web.webuirelation.WebUIRelationSqlMapDAO;
import com.sevenbricksoms.dao.web.webuser.WebUserSqlMapDAO;
import com.sevenbricksoms.dao.web.webuserlinkservicerelation.WebUserLinkServiceRelationSqlMapDAO;
import com.sevenbricksoms.service.web.webuser.WebUserService;
import com.sevenbricksoms.util.SecurityUtil;
import com.sevenbricksoms.util.ValidationCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service("WebUserService")
public class WebUserServiceImpl implements WebUserService {

	@Autowired
	private WebUserSqlMapDAO webUserSqlMapDAO;

	@Autowired
	private WebPhoneAuthSqlMapDAO webPhoneAuthSqlMapDAO;

	@Autowired
	private WebPolicyAgreementSqlMapDAO webPolicyAgreementSqlMapDAO;

	@Autowired
	private WebCategoryItemSqlMapDAO webCategoryItemSqlMapDAO;

	@Autowired
	private WebItemSqlMapDAO webItemSqlMapDAO;

	@Autowired
	private WebHomeItemSqlMapDAO webHomeItemSqlMapDAO;

	@Autowired
	private WebUIRelationSqlMapDAO webUIRelationSqlMapDAO;

	@Autowired
	private WebStudyTestKoreanSqlMapDAO webStudyTestKoreanSqlMapDAO;

	@Autowired
	private WebStudyTestMathematicsSqlMapDAO webStudyTestMathematicsSqlMapDAO;

	@Autowired
	private WebStudyTestEnglishSqlMapDAO webStudyTestEnglishSqlMapDAO;

	@Autowired
	private WebRecommenderCodeSqlMapDAO webRecommenderCodeSqlMapDAO;

	@Autowired
	private WebUserLinkServiceRelationSqlMapDAO webUserLinkServiceRelationSqlMapDAO;

	@Value("${defaultCharacterName}")
	String defaultCharacterName;

	/**
	 * 로그인 아이디 중복체크 (아이디 중복확인)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectLoginIdCheck(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("LoginServiceImpl selectLoginIdCheck START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("loginId    : "+paramMap.get("loginId"));
		log.debug("sbUserId   : "+paramMap.get("sbUserId"));

		try{
			List<Map<String, Object>> listMap = webUserSqlMapDAO.selectLoginIdCheck(paramMap);
			int listMapSize = listMap.size();
			log.debug("listMapSize    : "+listMapSize);
			
			if(listMapSize>=1) {
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","이미 사용중인 이메일입니다. 다른 이메일를 입력해주세요.");
			}else {
				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("msgDesc","사용 가능한 이메일입니다.");
			}
			
		}catch(Exception e){
			throw new Exception(e.getMessage());
		}
		
		log.debug("LoginServiceImpl selectLoginId END");
		return map;
	}

	/**
	 * 사용자 서비스 이용 가능 체크
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectUserServiceCheck(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebUserServiceImpl selectUserServiceCheck START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId    :"+paramMap.get("sbUserId"));
		log.debug("sbCompanyId :"+paramMap.get("sbCompanyId"));
		log.debug("userType    :"+paramMap.get("userType"));

		try{
			boolean check  = true;

			String sbUserId = String.valueOf(paramMap.get("sbUserId"));
			String sbCompanyId = String.valueOf(paramMap.get("sbCompanyId"));
			String userType = String.valueOf(paramMap.get("userType"));

			if(null==ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","사용자 식별자 정보가 없습니다.");
			}

			if(null==ValidationCheckUtil.emptyCheck(sbCompanyId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학원 식별자 정보가 없습니다.");
			}

			if(null==ValidationCheckUtil.emptyCheck(userType)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학생 타입 정보가 없습니다.");
			}

			if(true == check){
				List<Map<String, Object>> listMap = webUserSqlMapDAO.selectUserServiceCheck(paramMap);
				String serviceCheckYn = String.valueOf(listMap.get(0).get("serviceCheckYn"));

				map.put("userType", userType);
				map.put("msgCode", Constants.OK);
				map.put("success","true");

				// 테스트 아이디 서비스 체크x
				if(("U169327411345300000000009").equals(sbUserId) || ("U169337386319900000000013").equals(sbUserId)
					|| ("U169812532673000000000307").equals(sbUserId) || ("U169812540831300000000308").equals(sbUserId)
					|| ("U169812570336500000000309").equals(sbUserId) || ("U169812583144900000000310").equals(sbUserId)
					|| ("U169812588620000000000311").equals(sbUserId) || ("U169812594049000000000312").equals(sbUserId)
					|| ("U169873139602400000000320").equals(sbUserId) || ("U169873155947600000000321").equals(sbUserId)
					|| ("U169873160205200000000322").equals(sbUserId) || ("U169873163365400000000323").equals(sbUserId)
					|| ("U169873166906400000000324").equals(sbUserId) || ("U169873170406300000000325").equals(sbUserId)
					|| ("U169085472632200000000002").equals(sbUserId)){

					map.put("serviceCheck","Y");

				} else if(("Y").equals(serviceCheckYn)) {
					map.put("serviceCheck","Y");

				}else {
					map.put("serviceCheck","N");

					if(("C").equals(userType)){
						map.put("msgDesc","서비스를 이용할 수 없습니다. 결제 페이지로 이동합니다.");
					}else if(("B").equals(userType)){
						map.put("msgDesc","서비스를 이용할 수 없습니다. 학원에 문의 해주세요.");
					}
				}
			}

		}catch(Exception e){
			e.printStackTrace();
            throw e;
		}

		log.debug("WebUserServiceImpl selectUserServiceCheck END");
		return map;
	}

	/**
	 * 사용자 정보 조회
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectUser(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebUserServiceImpl selectUser START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId    :"+paramMap.get("sbUserId"));

		try{

			boolean check  = true;

			String sbUserId = String.valueOf(paramMap.get("sbUserId"));

			if(null==ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","사용자 식별자 정보가 없습니다.");
			}


			if(true == check){
				List<Map<String, Object>> listMap = webUserSqlMapDAO.selectUser(paramMap);
				if(listMap.size() == 1) {

					map.put("msgCode", Constants.OK);
					map.put("success","true");
					map.put("rows",listMap);
					map.put("newPolicyYn", "N");

					String userType = String.valueOf(listMap.get(0).get("userType"));
					if(("C").equals(userType)){
						// 최신 개인정보취급방침, 이용약관 체크
						List<Map<String, Object>> policyListMap = webPolicyAgreementSqlMapDAO.selectPolicyAgreementNewCheck(paramMap);
						int policyListMapSize = policyListMap.size();
						if(0<policyListMapSize){
							for(int i=0; i<policyListMapSize; i++){
								String newPolicyYn = String.valueOf(policyListMap.get(i).get("newPolicyYn"));

								if(("Y").equals(newPolicyYn)){
									map.put("newPolicyYn", "Y");
								}
							}
						}
					}

				}else {
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","사용자 정보가 없습니다.");
				}
			}

		}catch(Exception e){
			e.printStackTrace();
            throw e;
		}

		log.debug("WebUserServiceImpl selectUser END");
		return map;
	}

	/**
	 * 사용자 메모 조회
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectUserMemo(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebUserServiceImpl selectUserMemo START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbManagerId :"+paramMap.get("sbManagerId"));
		log.debug("sbUserId    :"+paramMap.get("sbUserId"));

		try{

			boolean check  = true;

			String sbUserId = String.valueOf(paramMap.get("sbUserId"));

			if(null==ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","사용자 식별자 정보가 없습니다.");
			}

			if(true == check){
				List<Map<String, Object>> listMap = webUserSqlMapDAO.selectUserMemo(paramMap);
				if(listMap.size() == 1) {

					map.put("msgCode", Constants.OK);
					map.put("success","true");
					map.put("rows",listMap);

				}else {
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","사용자 정보가 없습니다.");
				}
			}

		}catch(Exception e){
			e.printStackTrace();
            throw e;
		}

		log.debug("WebUserServiceImpl selectUserMemo END");
		return map;
	}

	/**
	 * 사용자 정보 등록
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertUser(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebUserServiceImpl insertUser START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("loginId              :"+paramMap.get("loginId"));
		log.debug("password             :"+paramMap.get("password"));
		log.debug("passwordConfirm      :"+paramMap.get("passwordConfirm"));
		log.debug("userName             :"+paramMap.get("userName"));
		log.debug("birth                :"+paramMap.get("birth"));
//		log.debug("sbCompanyId          :"+paramMap.get("sbCompanyId"));
		log.debug("grade                :"+paramMap.get("grade"));
		log.debug("gradeName            :"+paramMap.get("gradeName"));
		log.debug("parentName           :"+paramMap.get("parentName"));
		log.debug("parentPhoneNumber    :"+paramMap.get("parentPhoneNumber"));
		log.debug("authNumber           :"+paramMap.get("authNumber"));
		log.debug("checkedPolicy        :"+paramMap.get("checkedPolicy"));
		log.debug("recommenderCode      :"+paramMap.get("recommenderCode"));

		try{
			boolean check = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String loginId            = String.valueOf(paramMap.get("loginId"));
			String password           = String.valueOf(paramMap.get("password"));
			String passwordConfirm    = String.valueOf(paramMap.get("passwordConfirm"));
			String userName           = String.valueOf(paramMap.get("userName"));
			String birth              = String.valueOf(paramMap.get("birth"));
//			String sbCompanyId        = String.valueOf(paramMap.get("sbCompanyId"));
			String grade              = String.valueOf(paramMap.get("grade"));
			String parentName         = String.valueOf(paramMap.get("parentName"));
			String parentPhoneNumber  = String.valueOf(paramMap.get("parentPhoneNumber"));
			String authNumber         = String.valueOf(paramMap.get("authNumber"));
			String recommenderCode    = String.valueOf(paramMap.get("recommenderCode"));

			if(true != ValidationCheckUtil.emptyCheck(loginId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","아이디 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(loginId,255)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","아이디 정보는 255자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(password)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","비밀번호 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(password,20)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","비밀번호 정보는 20자를 넘을 수 없습니다.");
				}
			}

			if(!(password).equals(passwordConfirm)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","비밀번호와 비밀번호 확인 정보가 다릅니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(userName)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","이름 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(userName,35)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","이름 정보는 35자를 넘을 수 없습니다.");
				}
			}

//			if(true != ValidationCheckUtil.emptyCheck(sbCompanyId)){
				// 하드코딩 : 리얼스터디
				paramMap.put("sbCompanyId", "C162849750816300000000001");
//			}

			if(true != ValidationCheckUtil.emptyCheck(birth)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","생년월일 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(grade)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학년 정보가 없습니다.");
			}else{

				int[] monthArr1 = {12, 1, 2, 3, 4, 5, 6};
				int[] monthArr2 = {7, 8, 9, 10, 11};

				Calendar calendar = Calendar.getInstance();
				int month = calendar.get(Calendar.MONTH)+1;
				int term = 0;

				for(int i=0; i<monthArr1.length; i++){
					if(month == monthArr1[i]){
						term = 0;
					}
				}

				for(int i=0; i<monthArr2.length; i++){
					if(month == monthArr2[i]){
						term = 1;
					}
				}
				// 학년에 따라 레벨 코드 등록
				List<Map<String, Object>> tempKoreanListMap = null;
				List<Map<String, Object>> tempMathematicsListMap = null;
				List<Map<String, Object>> tempEnglishListMap = null;
				for(int i=0; i<3; i++){
					if(0 == i){
						paramMap.put("contentType", "KO");
						tempKoreanListMap = webCategoryItemSqlMapDAO.selectCategoryItemCode(paramMap);
					}else if(1 == i){
						paramMap.put("contentType", "MA");
						tempMathematicsListMap = webCategoryItemSqlMapDAO.selectCategoryItemCode(paramMap);
					}else if(2 == i){
						paramMap.put("contentType", "EN");
						tempEnglishListMap = webCategoryItemSqlMapDAO.selectCategoryItemCode(paramMap);
					}
				}

				if(tempKoreanListMap.size()>0 && tempMathematicsListMap.size()>0 && tempEnglishListMap.size()>0){

					paramMap.put("levelCICodeKorean", tempKoreanListMap.get(term).get("code"));
					paramMap.put("levelCINameKorean", tempKoreanListMap.get(term).get("name"));
					paramMap.put("levelCICodeMathematics", tempMathematicsListMap.get(term).get("code"));
					paramMap.put("levelCINameMathematics", tempMathematicsListMap.get(term).get("name"));
					paramMap.put("levelCICodeEnglish", tempEnglishListMap.get(0).get("code"));
					paramMap.put("levelCINameEnglish", tempEnglishListMap.get(0).get("name"));
				}

			}

			if(true != ValidationCheckUtil.emptyCheck(parentName)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학부모 성함 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(parentName,35)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","학부모 성함 정보는 35자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(parentPhoneNumber)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학부모 연락처 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(parentPhoneNumber,11)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","학부모 연락처 정보는 11자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(authNumber)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","인증번호 정보가 없습니다.");
			}else{

			}

			// 추천인 유효체크
			/*if(true != ValidationCheckUtil.emptyCheck(recommenderCode)){
				paramMap.put("freeDateCount", 2);
			}else{
				List<Map<String, Object>> recommenderCodeListMap = webRecommenderCodeSqlMapDAO.selectRecommenderCodeCheck(paramMap);
				int recommenderCodeListMapSize = recommenderCodeListMap.size();

				if(0<recommenderCodeListMapSize){
					String expiryYn = String.valueOf(recommenderCodeListMap.get(0).get("expiryYn"));
					int freeDateCount = Integer.parseInt(String.valueOf(recommenderCodeListMap.get(0).get("freeDateCount")));

					if(("N").equals(expiryYn)){
//						map.put("msgDescRecommenderPopup", "마감된 이벤트 입니다.\n회원가입을 하셔도 혜택은 적용되지 않습니다.");
					}else if(("R").equals(expiryYn)){

					}else{
						paramMap.put("freeDateCount", freeDateCount);
					}
				}else{
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","유효하지 않은 추천인 코드입니다.");
				}
			}*/

			// 중복확인
			if(true == check){
				List<Map<String, Object>> listMapTemp = webUserSqlMapDAO.selectLoginIdCheck(paramMap);
				if(listMapTemp.size()==0){

				}else{
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","사용할 수 없는 아이디 입니다.");
				}
			}

			if(true == check){

				// 인증번호 체크
				HashMap<String, Object> mapTemp = new HashMap<String, Object>();
				mapTemp.put("phoneNumber", paramMap.get("parentPhoneNumber"));
				mapTemp.put("authNumber", paramMap.get("authNumber"));
				List<Map<String, Object>> listMapTemp = webPhoneAuthSqlMapDAO.selectPhoneAuthCheck(mapTemp);
				int cnt = Integer.parseInt(String.valueOf(listMapTemp.get(0).get("successCount")));

				if(cnt>0){

				}else{
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc", "인증번호가 다릅니다. 다시 입력해주세요.");
				}
			}

			// 사용자 등록
			if(true == check){

				HashMap<String, Object> userMap = new HashMap<String, Object>();

				userMap.put("regId", "SYSTEM");
				userMap.put("modId", "SYSTEM");
				userMap.put("loginId", paramMap.get("loginId"));
				userMap.put("password", SecurityUtil.encryptSHA256((String) paramMap.get("password")));
				userMap.put("userName", paramMap.get("userName"));
				userMap.put("birth", paramMap.get("birth"));
				userMap.put("sbCompanyId", paramMap.get("sbCompanyId"));
				userMap.put("gradeCICode", paramMap.get("grade"));
				userMap.put("gradeCIName", paramMap.get("gradeName"));
//				userMap.put("characterName", defaultCharacterName);	// 기본 캐릭터 이름 : 비버
				userMap.put("characterName", "비버");	// 기본 캐릭터 이름 : 비버
				userMap.put("parentName", paramMap.get("parentName"));
				userMap.put("parentPhoneNumber", paramMap.get("parentPhoneNumber"));
				userMap.put("levelCICodeKorean", paramMap.get("levelCICodeKorean"));
				userMap.put("levelCINameKorean", paramMap.get("levelCINameKorean"));
				userMap.put("levelCICodeMathematics", paramMap.get("levelCICodeMathematics"));
				userMap.put("levelCINameMathematics", paramMap.get("levelCINameMathematics"));
				userMap.put("levelCICodeEnglish", paramMap.get("levelCICodeEnglish"));
				userMap.put("levelCINameEnglish", paramMap.get("levelCINameEnglish"));
				userMap.put("recommenderCode", paramMap.get("recommenderCode"));
				userMap.put("freeDateCount", paramMap.get("freeDateCount"));

				userMap.put("tId", tId);
				userMap.put("sbUserId", ("U").concat(String.valueOf(System.currentTimeMillis())));

				webUserSqlMapDAO.insertUser(userMap);

				userMap.put("sbUserId", userMap.get("id"));
				paramMap.put("sbUserId", userMap.get("id"));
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

			// 연동 서비스 등록
			if(true == check){
				// 오늘할일
				HashMap<String, Object> linkServiceMap = new HashMap<String, Object>();

				linkServiceMap.put("tId", tId);
				linkServiceMap.put("tDate", tDate);
				linkServiceMap.put("regId", "SYSTEM");
				linkServiceMap.put("modId", "SYSTEM");
				linkServiceMap.put("chatUserLinkServiceRelationId", ("ULSR").concat(String.valueOf(System.currentTimeMillis())));
				linkServiceMap.put("sbUserId", paramMap.get("sbUserId"));
				linkServiceMap.put("sbLinkServiceId", "LS17164356845360000000004"); // 오늘할일 연동 서비스 식별자 하드코딩
				linkServiceMap.put("serviceStatus", "Y");

				webUserLinkServiceRelationSqlMapDAO.insertUserLinkServiceRelation(linkServiceMap);
			}

			// 홈 아이템 등록
			if(true == check){
				HashMap<String, Object> homeItemMap = new HashMap<String, Object>();

				homeItemMap.put("tId", tId);
				homeItemMap.put("regId", "SYSTEM");
				homeItemMap.put("modId", "SYSTEM");
				homeItemMap.put("sbHomeItemId", ("HI").concat(String.valueOf(System.currentTimeMillis())));
				homeItemMap.put("sbUserId", paramMap.get("sbUserId"));
				homeItemMap.put("filePath", "/image/web/");

				webHomeItemSqlMapDAO.insertHomeItem(homeItemMap);
			}

			// 기본 아이템 등록
			if(true == check){

				List<Map<String, Object>> listMap = webItemSqlMapDAO.selectListItemDefault(paramMap);

				if(listMap.size()>0){
					for(int i=0; i<listMap.size(); i++){
						HashMap<String, Object> insertMap = new HashMap<String, Object>();
						insertMap.put("tId", tId);
						insertMap.put("regId", "SYSTEM");
						insertMap.put("modId", "SYSTEM");
						insertMap.put("sbUIRelationId", ("UIR").concat(String.valueOf(System.currentTimeMillis())));
						insertMap.put("applyYn", "Y");
						insertMap.put("sbUserId", paramMap.get("sbUserId"));
						insertMap.put("sbItemId", listMap.get(i).get("sbItemId"));

						webUIRelationSqlMapDAO.insertUIRelation(insertMap);

						HashMap<String, Object> updateMap = new HashMap<String, Object>();

						updateMap.put("modId", "SYSTEM");
						updateMap.put("sbUserId", paramMap.get("sbUserId"));
						updateMap.put("orgFileName", listMap.get(i).get("orgFileName"));
						updateMap.put("position", listMap.get(i).get("position"));
						updateMap.put("applyYn", "Y");

						webHomeItemSqlMapDAO.updateHomeItem(updateMap);
					}
				}


				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "회원가입 되었습니다.\n로그인 해주시기 바랍니다.");


				// 사용자 조회
				List<Map<String, Object>> userListMap = webUserSqlMapDAO.selectUser(paramMap);

				map.put("userName", userListMap.get(0).get("userName"));
				map.put("recommenderCode", userListMap.get(0).get("recommenderCode"));
				map.put("serviceEndDate", userListMap.get(0).get("serviceEndDate"));
			}
		}catch(Exception e){
			e.printStackTrace();
            throw e;
		}
		log.debug("WebUserServiceImpl insertUser END");
		return map;
	}

	/**
	 * 사용자 정보 수정 
	 * 
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateUser(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebUserServiceImpl updateUser START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId                :"+paramMap.get("sbUserId"));
		log.debug("loginId                 :"+paramMap.get("loginId"));
		log.debug("userName                :"+paramMap.get("userName"));
		log.debug("birth                   :"+paramMap.get("birth"));
//		log.debug("sbCompanyId             :"+paramMap.get("sbCompanyId"));
		log.debug("grade                   :"+paramMap.get("grade"));
		log.debug("parentName              :"+paramMap.get("parentName"));
		log.debug("parentPhoneNumber       :"+paramMap.get("parentPhoneNumber"));
		log.debug("authNumber              :"+paramMap.get("authNumber"));

		try{
			boolean check = true;

			String sbUserId           = String.valueOf(paramMap.get("sbUserId"));
			String loginId            = String.valueOf(paramMap.get("loginId"));
			String userName           = String.valueOf(paramMap.get("userName"));
			String birth              = String.valueOf(paramMap.get("birth"));
//			String sbCompanyId        = String.valueOf(paramMap.get("sbCompanyId"));
			String grade              = String.valueOf(paramMap.get("grade"));
			String parentName         = String.valueOf(paramMap.get("parentName"));
			String parentPhoneNumber  = String.valueOf(paramMap.get("parentPhoneNumber"));
			String authNumber         = String.valueOf(paramMap.get("authNumber"));

			if(true != ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","사용자 식별자 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(sbUserId,25)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","사용자 식별자 정보는 25자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(loginId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","아이디 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(loginId,255)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","아이디 정보는 255자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(userName)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","이름 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(userName,35)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","이름 정보는 35자를 넘을 수 없습니다.");
				}
			}

//			if(true != ValidationCheckUtil.emptyCheck(sbCompanyId)){
				// 하드코딩 : 리얼스터디
				paramMap.put("sbCompanyId", "C162849750816300000000001");
//			}

			if(true != ValidationCheckUtil.emptyCheck(birth)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","생년월일 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(grade)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학년 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(parentName)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학부모 성함 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(parentName,35)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","학부모 성함 정보는 35자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(parentPhoneNumber)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학부모 연락처 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(parentPhoneNumber,11)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","학부모 연락처 정보는 11자를 넘을 수 없습니다.");
				}
			}

			if(true == check){
				List<Map<String, Object>> listMapTemp = webUserSqlMapDAO.selectLoginIdCheck(paramMap);
				if(listMapTemp.size()==0){

				}else{
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","사용할 수 없는 아이디 입니다.");
				}
			}

			if(true == check){

				// 학부모 연락처 변경 체크
				List<Map<String, Object>> checkListMap = webUserSqlMapDAO.selectParentPhoneNumberCheck(paramMap);

				String updateCheckYn = String.valueOf(checkListMap.get(0).get("updateCheckYn"));

				if(("Y").equals(updateCheckYn)){

					if(true != ValidationCheckUtil.emptyCheck(authNumber)){
						check = false;
						map.put("msgCode", Constants.FAIL);
						map.put("msgDesc","인증번호 정보가 없습니다.");
					}else{
						// 인증번호 체크
						HashMap<String, Object> mapTemp = new HashMap<String, Object>();
						mapTemp.put("phoneNumber", paramMap.get("parentPhoneNumber"));
						mapTemp.put("authNumber", paramMap.get("authNumber"));
						List<Map<String, Object>> listMapTemp = webPhoneAuthSqlMapDAO.selectPhoneAuthCheck(mapTemp);
						int cnt = Integer.parseInt(String.valueOf(listMapTemp.get(0).get("successCount")));

						if(cnt>0){

						}else{
							check = false;
							map.put("msgCode", Constants.FAIL);
							map.put("msgDesc", "인증번호가 다릅니다. 다시 입력해주세요.");
						}
					}
				}
			}

			// 사용자 수정
			if(true == check){

				HashMap<String, Object> userMap = new HashMap<String, Object>();

				userMap.put("modId", paramMap.get("modId"));
				userMap.put("loginId", paramMap.get("loginId"));
				userMap.put("userName", paramMap.get("userName"));
				userMap.put("birth", paramMap.get("birth"));
				userMap.put("sbCompanyId", paramMap.get("sbCompanyId"));
				userMap.put("gradeCICode", paramMap.get("grade"));
				userMap.put("gradeCIName", paramMap.get("gradeName"));
				userMap.put("parentName", paramMap.get("parentName"));
				userMap.put("parentPhoneNumber", paramMap.get("parentPhoneNumber"));

				userMap.put("sbUserId", paramMap.get("sbUserId"));

				webUserSqlMapDAO.updateUser(userMap);

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정 되었습니다.");
			}

		}catch(Exception e){
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebUserServiceImpl updateUser END");
		return map;
	}

	/**
	 * 사용자 메모 수정
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateUserMemo(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebUserServiceImpl updateUserMemo START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbManagerId     :"+paramMap.get("sbManagerId"));
		log.debug("sbUserId        :"+paramMap.get("sbUserId"));
		log.debug("memo            :"+paramMap.get("memo"));

		try{
			boolean check = true;

			String sbUserId       = String.valueOf(paramMap.get("sbUserId"));
			String memo           = String.valueOf(paramMap.get("memo"));

			if(true != ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","사용자 식별자 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(sbUserId,25)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","사용자 식별자 정보는 25자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(memo)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","메모 정보가 없습니다.");
			}

			// 사용자 수정
			if(true == check){

				webUserSqlMapDAO.updateUserMemo(paramMap);

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "저장되었습니다.");
			}

		}catch(Exception e){
			e.printStackTrace();
            throw e;
		}

		log.debug("WebUserServiceImpl updateUserMemo END");
		return map;
	}

	/**
	 * 사용자 레벨 수정
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateUserLevel(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebUserServiceImpl updateUserLevel START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId               :"+paramMap.get("sbUserId"));
		log.debug("koreanLevelCode        :"+paramMap.get("koreanLevelCode"));
		log.debug("koreanLevelName        :"+paramMap.get("koreanLevelName"));
		log.debug("englishLevelCode       :"+paramMap.get("englishLevelCode"));
		log.debug("englishLevelName       :"+paramMap.get("englishLevelName"));
		log.debug("mathematicsLevelCode   :"+paramMap.get("mathematicsLevelCode"));
		log.debug("mathematicsLevelName   :"+paramMap.get("mathematicsLevelName"));

		try{
			boolean check = true;

			String sbUserId             = String.valueOf(paramMap.get("sbUserId"));
			String koreanLevelCode      = String.valueOf(paramMap.get("koreanLevelCode"));
			String englishLevelCode     = String.valueOf(paramMap.get("englishLevelCode"));
			String mathematicsLevelCode = String.valueOf(paramMap.get("mathematicsLevelCode"));

			if(true != ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","사용자 식별자 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(sbUserId,25)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","사용자 식별자 정보는 25자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(koreanLevelCode)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","국어 레벨 코드 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(englishLevelCode)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","영어 레벨 코드 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(mathematicsLevelCode)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","수학 레벨 코드 정보가 없습니다.");
			}else{

			}

			if(true == check){
				if(("U169327411345300000000009").equals(sbUserId) || ("U169337386319900000000013").equals(sbUserId)
					|| ("U169812532673000000000307").equals(sbUserId) || ("U169812540831300000000308").equals(sbUserId)
					|| ("U169812570336500000000309").equals(sbUserId) || ("U169812583144900000000310").equals(sbUserId)
					|| ("U169812588620000000000311").equals(sbUserId) || ("U169812594049000000000312").equals(sbUserId)
					|| ("U169873139602400000000320").equals(sbUserId) || ("U169873155947600000000321").equals(sbUserId)
					|| ("U169873160205200000000322").equals(sbUserId) || ("U169873163365400000000323").equals(sbUserId)
					|| ("U169873166906400000000324").equals(sbUserId) || ("U169873170406300000000325").equals(sbUserId)
					|| ("U169085472632200000000002").equals(sbUserId)){

				}else{
					// 한 달에 레벨 변경 횟수 조회 : 한 달에 한 번만 레벨 변경 가능
					List<Map<String, Object>> studyTestKoreanListMap = webStudyTestKoreanSqlMapDAO.selectKoreanLevelCount(paramMap);
					List<Map<String, Object>> studyTestMathematicsListMap = webStudyTestMathematicsSqlMapDAO.selectMathematicsLevelCount(paramMap);
					List<Map<String, Object>> studyTestEnglishListMap = webStudyTestEnglishSqlMapDAO.selectEnglishLevelCount(paramMap);

					if(1<studyTestKoreanListMap.size()){
						check = false;
						map.put("msgCode", Constants.FAIL);
						map.put("msgDesc","국어 레벨을 변경할 수 없습니다. 다음 달에 다시 시도해주세요.");
					}else if(1<studyTestMathematicsListMap.size()){
						check = false;
						map.put("msgCode", Constants.FAIL);
						map.put("msgDesc","수학 레벨을 변경할 수 없습니다. 다음 달에 다시 시도해주세요.");
					}else if(1<studyTestEnglishListMap.size()){
						check = false;
						map.put("msgCode", Constants.FAIL);
						map.put("msgDesc","영어 레벨을 변경할 수 없습니다. 다음 달에 다시 시도해주세요.");
					}
				}
			}


			if(true == check){

				webUserSqlMapDAO.updateUserLevel(paramMap);

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}

		}catch(Exception e){
			e.printStackTrace();
            throw e;
		}

		log.debug("WebUserServiceImpl updateUserLevel END");
		return map;
	}

	/**
	 * 사용자 이름, 학년 수정
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateUserNameGrade(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebUserServiceImpl updateUserNameGrade START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId               :"+paramMap.get("sbUserId"));
		log.debug("userName               :"+paramMap.get("userName"));
		log.debug("gradeCode              :"+paramMap.get("gradeCode"));
		log.debug("gradeName              :"+paramMap.get("gradeName"));

		try{
			boolean check = true;

			String sbUserId             = String.valueOf(paramMap.get("sbUserId"));
			String userName             = String.valueOf(paramMap.get("userName"));
			String gradeCode            = String.valueOf(paramMap.get("gradeCode"));

			if(true != ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","사용자 식별자 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(sbUserId,25)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","사용자 식별자 정보는 25자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(userName)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","닉네임 정보가 없습니다.");
			}else{
				if(true != ValidationCheckUtil.lengthCheck(userName,35)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","닉네임 정보는 35자를 넘을 수 없습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(gradeCode)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학년 정보가 없습니다.");
			}else{
				paramMap.put("grade", gradeCode);

				int[] monthArr1 = {12, 1, 2, 3, 4, 5, 6};
				int[] monthArr2 = {7, 8, 9, 10, 11};

				Calendar calendar = Calendar.getInstance();
				int month = calendar.get(Calendar.MONTH)+1;
				int term = 0;

				for(int i=0; i<monthArr1.length; i++){
					if(month == monthArr1[i]){
						term = 0;
					}
				}

				for(int i=0; i<monthArr2.length; i++){
					if(month == monthArr2[i]){
						term = 1;
					}
				}
				// 학년에 따라 레벨 코드 등록
				List<Map<String, Object>> tempKoreanListMap = null;
				List<Map<String, Object>> tempMathematicsListMap = null;
				List<Map<String, Object>> tempEnglishListMap = null;
				for(int i=0; i<3; i++){
					if(0 == i){
						paramMap.put("contentType", "KO");
						tempKoreanListMap = webCategoryItemSqlMapDAO.selectCategoryItemCode(paramMap);
					}else if(1 == i){
						paramMap.put("contentType", "MA");
						tempMathematicsListMap = webCategoryItemSqlMapDAO.selectCategoryItemCode(paramMap);
					}else if(2 == i){
						paramMap.put("contentType", "EN");
						tempEnglishListMap = webCategoryItemSqlMapDAO.selectCategoryItemCode(paramMap);
					}
				}

				if(tempKoreanListMap.size()>0 && tempMathematicsListMap.size()>0 && tempEnglishListMap.size()>0){

					paramMap.put("levelCICodeKorean", tempKoreanListMap.get(term).get("code"));
					paramMap.put("levelCINameKorean", tempKoreanListMap.get(term).get("name"));
					paramMap.put("levelCICodeMathematics", tempMathematicsListMap.get(term).get("code"));
					paramMap.put("levelCINameMathematics", tempMathematicsListMap.get(term).get("name"));
					paramMap.put("levelCICodeEnglish", tempEnglishListMap.get(0).get("code"));
					paramMap.put("levelCINameEnglish", tempEnglishListMap.get(0).get("name"));
				}

			}

			if(true == check){
				// 최초 로그인 N 처리까지
				webUserSqlMapDAO.updateUserNameGrade(paramMap);

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "저장되었습니다.");
			}

		}catch(Exception e){
			e.printStackTrace();
            throw e;
		}

		log.debug("WebUserServiceImpl updateUserNameGrade END");
		return map;
	}

	/**
	 * 사용자 비밀번호 수정
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updatePassword(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebUserServiceImpl updatePassword START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId        		:"+paramMap.get("sbUserId"));
		log.debug("oldPassword          :"+paramMap.get("oldPassword"));
		log.debug("newPassword          :"+paramMap.get("newPassword"));
		log.debug("newPasswordConfirm   :"+paramMap.get("newPasswordConfirm"));

		try{
			boolean check = true;

			paramMap.put("passwordCheck", SecurityUtil.encryptSHA256((String) paramMap.get("newPassword")));
			List<Map<String, Object>> listMap = webUserSqlMapDAO.selectUserPasswordUpdateCheck(paramMap);

			String oldPassword        = String.valueOf(paramMap.get("oldPassword"));
			String newPassword        = String.valueOf(paramMap.get("newPassword"));
			String newPasswordConfirm = String.valueOf(paramMap.get("newPasswordConfirm"));

			if(true != ValidationCheckUtil.emptyCheck(oldPassword)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","현재 비밀번호 정보가 없습니다.");
			}else if(true != ValidationCheckUtil.lengthCheck(oldPassword,100)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","현재 비밀번호 정보는 100자를 넘을 수 없습니다.");
			}else{
				String password = String.valueOf(listMap.get(0).get("password"));
				String oldPassword2 = SecurityUtil.encryptSHA256(oldPassword);

				if(!(oldPassword2).equals(password)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","현재 비밀번호 정보가 다릅니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(newPassword)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","신규 비밀번호 정보가 없습니다.");
			}else if(true != ValidationCheckUtil.lengthCheck(newPassword,100)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","신규 비밀번호 정보는 100자를 넘을 수 없습니다.");
			}else{

				String updateCheckYn = String.valueOf(listMap.get(0).get("updateCheckYn"));

				if(("N").equals(updateCheckYn)){
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","신규 비밀번호 정보는 현재 비밀번호와 일치할 수 없습니다.");
				}
			}

			if(!(newPassword).equals(newPasswordConfirm)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","신규 비밀번호와 신규 비밀번호 확인 정보가 일치하지 않습니다.");
			}

			// 사용자 수정
			if(true == check){

				HashMap<String, Object> userMap = new HashMap<String, Object>();

				userMap.put("modId", paramMap.get("modId"));
				userMap.put("password", SecurityUtil.encryptSHA256((String) paramMap.get("newPassword")));
				userMap.put("sbUserId", paramMap.get("sbUserId"));

				webUserSqlMapDAO.updatePassword(userMap);

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정 되었습니다.");

				// PASSWORD_CHANGE_DATE 업데이트
				webUserSqlMapDAO.updatePasswordChangeDate(userMap);
			}

		}catch(Exception e){
			e.printStackTrace();
            throw e;
		}

		log.debug("WebUserServiceImpl updatePassword END");
		return map;
	}
}
