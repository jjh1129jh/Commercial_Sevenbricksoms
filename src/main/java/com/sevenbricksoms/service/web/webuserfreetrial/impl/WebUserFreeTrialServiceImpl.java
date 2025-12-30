package com.sevenbricksoms.service.web.webuserfreetrial.impl;

import com.popbill.api.KakaoService;
import com.popbill.api.PopbillException;
import com.popbill.api.kakao.KakaoButton;
import com.popbill.api.kakao.KakaoReceiver;
import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webcategoryitem.WebCategoryItemSqlMapDAO;
import com.sevenbricksoms.dao.web.webhomeitem.WebHomeItemSqlMapDAO;
import com.sevenbricksoms.dao.web.webitem.WebItemSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakao.WebKakaoSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakaotemplate.WebKakaoTemplateSqlMapDAO;
import com.sevenbricksoms.dao.web.webphoneauth.WebPhoneAuthSqlMapDAO;
import com.sevenbricksoms.dao.web.webpolicyagreement.WebPolicyAgreementSqlMapDAO;
import com.sevenbricksoms.dao.web.webuirelation.WebUIRelationSqlMapDAO;
import com.sevenbricksoms.dao.web.webuser.WebUserSqlMapDAO;
import com.sevenbricksoms.dao.web.webuserfreetrial.WebUserFreeTrialSqlMapDAO;
import com.sevenbricksoms.dao.web.webuserlinkservicerelation.WebUserLinkServiceRelationSqlMapDAO;
import com.sevenbricksoms.service.web.webuserfreetrial.WebUserFreeTrialService;
import com.sevenbricksoms.util.SecurityUtil;
import com.sevenbricksoms.util.ValidationCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service("WebUserFreeTrialService")
public class WebUserFreeTrialServiceImpl implements WebUserFreeTrialService {

    @Autowired
    private WebCategoryItemSqlMapDAO webCategoryItemSqlMapDAO;

    @Autowired
    private WebUserSqlMapDAO webUserSqlMapDAO;

    @Autowired
    private WebPhoneAuthSqlMapDAO webPhoneAuthSqlMapDAO;

    @Autowired
    private WebPolicyAgreementSqlMapDAO webPolicyAgreementSqlMapDAO;

    @Autowired
    private WebItemSqlMapDAO webItemSqlMapDAO;

    @Autowired
    private WebHomeItemSqlMapDAO webHomeItemSqlMapDAO;

    @Autowired
    private WebUIRelationSqlMapDAO webUIRelationSqlMapDAO;

    @Autowired
    private WebUserLinkServiceRelationSqlMapDAO webUserLinkServiceRelationSqlMapDAO;

    @Autowired
    private WebUserFreeTrialSqlMapDAO webUserFreeTrialSqlMapDAO;

    @Autowired
    private WebKakaoTemplateSqlMapDAO webKakaoTemplateSqlMapDAO;

    @Autowired
    private WebKakaoSqlMapDAO webKakaoSqlMapDAO;

    @Autowired
    private KakaoService kakaoService;

    @Value("${senderPhoneNumber}")
    String senderPhoneNumber;

    @Value("${corpNum}")
    String corpNum;

    @Value("${userId}")
    String userId;

    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String, Object> insertFreeTrial(
            HashMap<String, Object> paramMap) throws Exception {
        log.debug("WebUserServiceImpl insertFreeTrial START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        log.debug("loginId              :"+paramMap.get("loginId"));
        log.debug("password             :"+paramMap.get("password"));
        log.debug("passwordConfirm      :"+paramMap.get("passwordConfirm"));
        log.debug("userName             :"+paramMap.get("userName"));
        log.debug("birth                :"+paramMap.get("birth"));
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
            String grade              = String.valueOf(paramMap.get("grade"));
            String parentName         = String.valueOf(paramMap.get("parentName"));
            String parentPhoneNumber  = String.valueOf(paramMap.get("parentPhoneNumber"));
            String authNumber         = String.valueOf(paramMap.get("authNumber"));

            if (true != ValidationCheckUtil.emptyCheck(loginId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","아이디 정보가 없습니다.");
            } else {
                if (true != ValidationCheckUtil.lengthCheck(loginId,255)) {
                    check = false;
                    map.put("msgCode", Constants.FAIL);
                    map.put("msgDesc","아이디 정보는 255자를 넘을 수 없습니다.");
                }
            }

            if (true != ValidationCheckUtil.emptyCheck(password)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","비밀번호 정보가 없습니다.");
            } else {
                if (true != ValidationCheckUtil.lengthCheck(password,20)) {
                    check = false;
                    map.put("msgCode", Constants.FAIL);
                    map.put("msgDesc","비밀번호 정보는 20자를 넘을 수 없습니다.");
                }
            }

            if (!(password).equals(passwordConfirm)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","비밀번호와 비밀번호 확인 정보가 다릅니다.");
            }

            if (true != ValidationCheckUtil.emptyCheck(userName)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","이름 정보가 없습니다.");
            } else {
                if (true != ValidationCheckUtil.lengthCheck(userName,35)) {
                    check = false;
                    map.put("msgCode", Constants.FAIL);
                    map.put("msgDesc","이름 정보는 35자를 넘을 수 없습니다.");
                }
            }

            // 하드코딩 : 리얼스터디
            paramMap.put("sbCompanyId", "C162849750816300000000001");

            if (true != ValidationCheckUtil.emptyCheck(birth)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","생년월일 정보가 없습니다.");
            }

            if (true != ValidationCheckUtil.emptyCheck(grade)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","학년 정보가 없습니다.");
            } else {

                int[] monthArr1 = {12, 1, 2, 3, 4, 5, 6};
                int[] monthArr2 = {7, 8, 9, 10, 11};

                Calendar calendar = Calendar.getInstance();
                int month = calendar.get(Calendar.MONTH)+1;
                int term = 0;

                for(int i=0; i<monthArr1.length; i++) {
                    if (month == monthArr1[i]) {
                        term = 0;
                    }
                }

                for(int i=0; i<monthArr2.length; i++) {
                    if (month == monthArr2[i]) {
                        term = 1;
                    }
                }
                // 학년에 따라 레벨 코드 등록
                List<Map<String, Object>> tempKoreanListMap = null;
                List<Map<String, Object>> tempMathematicsListMap = null;
                List<Map<String, Object>> tempEnglishListMap = null;
                for(int i=0; i<3; i++) {
                    if (0 == i) {
                        paramMap.put("contentType", "KO");
                        tempKoreanListMap = webCategoryItemSqlMapDAO.selectCategoryItemCode(paramMap);
                    } else if (1 == i) {
                        paramMap.put("contentType", "MA");
                        tempMathematicsListMap = webCategoryItemSqlMapDAO.selectCategoryItemCode(paramMap);
                    } else if (2 == i) {
                        paramMap.put("contentType", "EN");
                        tempEnglishListMap = webCategoryItemSqlMapDAO.selectCategoryItemCode(paramMap);
                    }
                }

                if (tempKoreanListMap.size()>0 && tempMathematicsListMap.size()>0 && tempEnglishListMap.size()>0) {

                    paramMap.put("levelCICodeKorean", tempKoreanListMap.get(term).get("code"));
                    paramMap.put("levelCINameKorean", tempKoreanListMap.get(term).get("name"));
                    paramMap.put("levelCICodeMathematics", tempMathematicsListMap.get(term).get("code"));
                    paramMap.put("levelCINameMathematics", tempMathematicsListMap.get(term).get("name"));
                    paramMap.put("levelCICodeEnglish", tempEnglishListMap.get(0).get("code"));
                    paramMap.put("levelCINameEnglish", tempEnglishListMap.get(0).get("name"));
                }

            }

            if (true != ValidationCheckUtil.emptyCheck(parentName)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","학부모 성함 정보가 없습니다.");
            } else {
                if (true != ValidationCheckUtil.lengthCheck(parentName,35)) {
                    check = false;
                    map.put("msgCode", Constants.FAIL);
                    map.put("msgDesc","학부모 성함 정보는 35자를 넘을 수 없습니다.");
                }
            }

            if (true != ValidationCheckUtil.emptyCheck(parentPhoneNumber)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","학부모 연락처 정보가 없습니다.");
            } else {
                if (true != ValidationCheckUtil.lengthCheck(parentPhoneNumber,11)) {
                    check = false;
                    map.put("msgCode", Constants.FAIL);
                    map.put("msgDesc","학부모 연락처 정보는 11자를 넘을 수 없습니다.");
                }
            }

            if (true != ValidationCheckUtil.emptyCheck(authNumber)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","인증번호 정보가 없습니다.");
            }

            // 중복확인
            if (check) {
                List<Map<String, Object>> listMapTemp = webUserSqlMapDAO.selectLoginIdCheck(paramMap);
                if (listMapTemp.size()==0) {

                } else {
                    check = false;
                    map.put("msgCode", Constants.FAIL);
                    map.put("msgDesc","사용할 수 없는 아이디 입니다.");
                }
            }

            if (check) {

                // 인증번호 체크
                HashMap<String, Object> mapTemp = new HashMap<String, Object>();
                mapTemp.put("phoneNumber", paramMap.get("parentPhoneNumber"));
                mapTemp.put("authNumber", paramMap.get("authNumber"));
                List<Map<String, Object>> listMapTemp = webPhoneAuthSqlMapDAO.selectPhoneAuthCheck(mapTemp);
                int cnt = Integer.parseInt(String.valueOf(listMapTemp.get(0).get("successCount")));

                if (cnt>0) {

                } else {
                    check = false;
                    map.put("msgCode", Constants.FAIL);
                    map.put("msgDesc", "인증번호가 다릅니다. 다시 입력해주세요.");
                }
            }

            // 사용자 등록
            if (check) {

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
            if (check) {
                HashMap<String, Object> policyMap = new HashMap<String, Object>();

                String selectId = String.valueOf(paramMap.get("checkedPolicy"));
                StringTokenizer selectData = new StringTokenizer(selectId, ",");

                while(selectData.hasMoreTokens()) {//토큰이 계속 있을때 까지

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
            if (check) {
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
            if (check) {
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
            if (check) {

                List<Map<String, Object>> listMap = webItemSqlMapDAO.selectListItemDefault(paramMap);

                if (listMap.size()>0) {
                    for(int i=0; i<listMap.size(); i++) {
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

            // 상담 질문
            if (check) {
                HashMap<String, Object> trialItemMap = new HashMap<String, Object>();

                trialItemMap.put("tId", tId);
                trialItemMap.put("tDate", tDate);
                trialItemMap.put("regId", paramMap.get("sbUserId"));
                trialItemMap.put("modId", paramMap.get("sbUserId"));
                trialItemMap.put("sbFreeTrialSurveyId", ("FTS").concat(String.valueOf(System.currentTimeMillis())));
                trialItemMap.put("sbUserId", paramMap.get("sbUserId"));
                trialItemMap.put("consultTime", paramMap.get("consultTime"));
                trialItemMap.put("knowPathCode", paramMap.get("knowPathCode"));
                trialItemMap.put("mainConcernCode", paramMap.get("mainConcernCode"));
                trialItemMap.put("expectPointCode", paramMap.get("expectPointCode"));
                trialItemMap.put("additionalMessage", paramMap.get("additionalMessage"));

                webUserFreeTrialSqlMapDAO.insertFreeTrial(trialItemMap);
            }

            // 메시지 전송
            if(true == check){
                // 템플릿 조회
                String templateCode = "025120000595";
                paramMap.put("templateCode", templateCode);
                List<Map<String, Object>> templateListMap = webKakaoTemplateSqlMapDAO.selectKakaoTemplate(paramMap);
                String kakaoContent = String.valueOf(templateListMap.get(0).get("content"));

                // 오늘 날짜
                LocalDate now = LocalDate.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy년 MM월 dd일");
                String formatedNow = now.format(formatter);

                String sbUserId = String.valueOf(paramMap.get("sbUserId"));

                log.debug("sbUserId                 :"+sbUserId);
                log.debug("parentName               :"+parentName);
                log.debug("parentPhoneNumber        :"+parentPhoneNumber);
                log.debug("loginId                  :"+loginId);
                log.debug("userName                 :"+userName);
                log.debug("gradeName                :"+paramMap.get("gradeName"));
                log.debug("consultTime              :"+paramMap.get("consultTime"));
                log.debug("formatedNow              :"+formatedNow);

                // 알림톡 등록
                HashMap<String, Object> kakaoInsertParamMap = new HashMap<String, Object>();
                kakaoInsertParamMap.put("regId",sbUserId);
                kakaoInsertParamMap.put("modId",sbUserId);
                kakaoInsertParamMap.put("sbUserId",sbUserId);
                kakaoInsertParamMap.put("userName",userName);
                kakaoInsertParamMap.put("receiver",parentPhoneNumber);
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
                content = content.replace("#{학부모명}", parentName);
                content = content.replace("#{아이디}", loginId);
                content = content.replace("#{이름}", userName);
                content = content.replace("#{학년}", String.valueOf(paramMap.get("gradeName")));
                content = content.replace("#{가입일}", formatedNow);
                content = content.replace("#{상담시간}", String.valueOf(paramMap.get("consultTime")) + "시");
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
                KakaoReceiver[] receivers = new KakaoReceiver[1];

                KakaoReceiver msg = new KakaoReceiver();
                msg.setReceiverNum(parentPhoneNumber); // 수신번호
                msg.setReceiverName(userName);      // 수신자명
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

            }

        }catch(Exception e) {
            e.printStackTrace();
            throw e;
        }
        log.debug("WebUserServiceImpl insertFreeTrial END");
        return map;
    }

    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public boolean promotionCheck(
            HashMap<String, Object> paramMap) throws Exception {
        log.debug("WebUserServiceImpl promotionCheck START");

        boolean result = false;
        log.debug("sbUserId  : " + paramMap.get("sbUserId"));

        try {
            boolean check = true;

            String sbUserId = (String) paramMap.get("sbUserId");

            if (!ValidationCheckUtil.emptyCheck(sbUserId)) {
                check = false;
            }

            if (check) {
                result = webUserFreeTrialSqlMapDAO.promotionCheck(paramMap);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("DailyKorApiServiceImpl insertTokenHist END");
        return result;
    }
}
