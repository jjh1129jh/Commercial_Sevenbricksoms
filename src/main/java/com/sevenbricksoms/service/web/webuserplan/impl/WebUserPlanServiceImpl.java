package com.sevenbricksoms.service.web.webuserplan.impl;

import com.popbill.api.KakaoService;
import com.popbill.api.PopbillException;
import com.popbill.api.kakao.KakaoButton;
import com.popbill.api.kakao.KakaoReceiver;
import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webclassuserrelation.WebClassUserRelationSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakao.WebKakaoSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakaotemplate.WebKakaoTemplateSqlMapDAO;
import com.sevenbricksoms.dao.web.webuser.WebUserSqlMapDAO;
import com.sevenbricksoms.dao.web.webuserplan.WebUserPlanSqlMapDAO;
import com.sevenbricksoms.service.web.webuserplan.WebUserPlanService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service("WebUserPlanService")
public class WebUserPlanServiceImpl implements WebUserPlanService {

    @Autowired
    private WebUserPlanSqlMapDAO webUserPlanSqlMapDAO;

    @Autowired
    private WebClassUserRelationSqlMapDAO webClassUserRelationSqlMapDAO;

    @Autowired
    private WebKakaoSqlMapDAO webKakaoSqlMapDAO;

    @Autowired
    private WebKakaoTemplateSqlMapDAO webKakaoTemplateSqlMapDAO;

    @Autowired
    private WebUserSqlMapDAO webUserSqlMapDAO;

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
     * 플래너 - 플랜 리스트 조회
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> selectPlanList(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl selectPlanList START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        try {
            boolean check = true;

            String sbUserId = (String) paramMap.get("sbUserId");
            String searchDate = (String) paramMap.get("searchDate");

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(searchDate)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "검색 일자 정보가 없습니다.");
            }

            if (check) {
                List<Map<String, Object>> planList = webUserPlanSqlMapDAO.selectPlanList(paramMap);

                map.put("msgCode", Constants.OK);
                map.put("rows", planList);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl selectPlanList END");
        return map;
    }

    /**
     * 플래너 - 플랜 등록
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> insertPlan(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl insertPlan START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        try {
            boolean check = true;

            String sbUserId = (String) paramMap.get("sbUserId");
            String planOriginCode = (String) paramMap.get("planOriginCode");
            String planSubjectCode = (String) paramMap.get("planSubjectCode");
            String expectedTime = (String) paramMap.get("expectedTime");

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(planOriginCode)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "출처 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(planSubjectCode)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "과목 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(expectedTime)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "예상 시간 정보가 없습니다.");
            }

            if (check) {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                String tId = String.valueOf(System.currentTimeMillis());
                String tDate = simpleDateFormat.format(Long.parseLong(tId));
                String chatPlanId = ("CP").concat(String.valueOf(System.currentTimeMillis()));

                paramMap.put("tId",tId);
                paramMap.put("tDate",tDate);
                paramMap.put("chatPlanId",chatPlanId);

                paramMap.put("orderNumber", webUserPlanSqlMapDAO.selectMaxOrder(paramMap));

                webUserPlanSqlMapDAO.insertPlan(paramMap);

                map.put("msgCode", Constants.OK);
                map.put("msgDesc", "등록 되었습니다.");
                map.put("tId", paramMap.get("tId"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl insertPlan END");
        return map;
    }

    /**
     * 플래너 - 플랜 업데이트
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> updatePlan(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl updatePlan START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        try {
            boolean check = true;

            String sbUserId = (String) paramMap.get("sbUserId");
            String chatPlanId = (String) paramMap.get("chatPlanId");

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(chatPlanId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "플랜 식별자 정보가 없습니다.");
            }

            if (check) {
                webUserPlanSqlMapDAO.updatePlan(paramMap);

                map.put("msgCode", Constants.OK);
                map.put("msgDesc", "적용 되었습니다.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl updatePlan END");
        return map;
    }

    /**
     * 플래너 - 플랜 업데이트
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> sortOrder(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl sortOrder START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        log.debug("sbUserId      : "+paramMap.get("sbUserId"));
        log.debug("completeYn    : "+paramMap.get("completeYn"));

        try {
            boolean check = true;

            String sbUserId = (String) paramMap.get("sbUserId");
            Object chatPlanIdObj = paramMap.get("chatPlanIdArr");
            String[] chatPlanIdArr = null;

            if (chatPlanIdObj instanceof String) {
                String chatPlanIdsStr = (String) chatPlanIdObj;

                if (!StringUtils.isEmpty(chatPlanIdsStr)) {
                    chatPlanIdArr = chatPlanIdsStr.replaceAll(" ", "").split(",");
                }
            }

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "사용자 정보가 없습니다.");
            }

            if (chatPlanIdArr == null || chatPlanIdArr.length == 0) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "플랜 식별자 정보가 없습니다.");
            }

            if (check) {

                for (int i = 0; i < chatPlanIdArr.length; i++) {
                    paramMap.put("chatPlanId", chatPlanIdArr[i]);
                    paramMap.put("orderNumber", i+1);
                    webUserPlanSqlMapDAO.updateOrder(paramMap);
                }

                map.put("msgCode", Constants.OK);
                map.put("msgDesc", "변경 되었습니다.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl sortOrder END");
        return map;
    }

    /**
     * 플래너 - 플랜 리포트 조회
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> selectDailyReport(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl selectDailyReport START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        try {
            boolean check = true;

            String sbUserId = (String) paramMap.get("sbUserId");
            String searchDate = (String) paramMap.get("searchDate");
            String totalCount = (String) paramMap.get("totalCount");
            String curRate = (String) paramMap.get("curRate");

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(searchDate)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "검색 일자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(totalCount)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "개수 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(curRate)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "달성률 정보가 없습니다.");
            }

            if (check) {

                // 해당 일자에 등록된 플랜이 없으면
                if (Integer.parseInt(paramMap.get("totalCount").toString()) == 0) {
                    map.put("msgCode", Constants.OK);
                    return map;
                }

                // 한줄평 템플릿
                Map<String, Object> commentMap = webUserPlanSqlMapDAO.selectDailyReportTemplate(paramMap);
                Map<String, Object> reportMap = webUserPlanSqlMapDAO.selectDailyReport(paramMap);

                paramMap.put("reportCommentCode", commentMap.get("chatDailyReportTemplateId"));

                if (reportMap != null && !reportMap.isEmpty()) {
                    // UPDATE : 달성률이 다르면 (DB 저장된 기준 > 사용자 Check&Action 탭 접근)
                    int orgRate = Integer.parseInt(reportMap.get("curRate").toString());
                    int newRate = Integer.parseInt(paramMap.get("curRate").toString());

                    if (orgRate != newRate) {
                        paramMap.put("chatDailyReportId", reportMap.get("chatDailyReportId"));
                        paramMap.put("cudFlag", "U");
                        paramMap.put("modId", sbUserId);
                        paramMap.put("curRate", newRate);
                        webUserPlanSqlMapDAO.updateDailyReport(paramMap);
                    }

                } else {
                    // INSERT
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                    String tId = String.valueOf(System.currentTimeMillis());
                    String tDate = simpleDateFormat.format(Long.parseLong(tId));
                    String chatDailyReportId = ("CDR").concat(String.valueOf(System.currentTimeMillis()));

                    paramMap.put("regId", sbUserId);
                    paramMap.put("modId", sbUserId);
                    paramMap.put("tId", tId);
                    paramMap.put("tDate", tDate);
                    paramMap.put("chatDailyReportId", chatDailyReportId);

                    webUserPlanSqlMapDAO.insertDailyReport(paramMap);
                }

                reportMap = webUserPlanSqlMapDAO.selectDailyReport(paramMap);

                map.put("msgCode", Constants.OK);
                map.put("result", reportMap);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl selectDailyReport END");
        return map;
    }

    /**
     * 플래너 - 리포트 업데이트
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> updateDailyReport(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl updateDailyReport START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        try {
            boolean check = true;

            String sbUserId = (String) paramMap.get("sbUserId");
            String chatDailyReportId = (String) paramMap.get("chatDailyReportId");
            String totalStudyTime = (String) paramMap.get("totalStudyTime");
            String totalCount = (String) paramMap.get("totalCount");
            String doneCount = (String) paramMap.get("doneCount");
            String curRate = (String) paramMap.get("curRate");

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(chatDailyReportId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "리포트 식별자가 없습니다.");
            }

            if (StringUtils.isEmpty(totalStudyTime)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "총 학습 시간 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(totalCount)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "총 학습 수 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(doneCount)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "완료된 학습 수 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(curRate)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "달성률 정보가 없습니다.");
            }

            if (check) {
                List<Map<String, Object>> userListMap = webUserSqlMapDAO.selectUser(paramMap);
                String notificationTalkYn = String.valueOf(String.valueOf(userListMap.get(0).get("notificationTalkYn")));
                String receiverNumber = String.valueOf(userListMap.get(0).get("parentPhoneNumber"));
                String userName = String.valueOf(userListMap.get(0).get("userName"));

                if ("Y".equals(notificationTalkYn)) {
                    String tId = String.valueOf(System.currentTimeMillis());
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String tDate = simpleDateFormat.format(Long.parseLong(tId));

                    HashMap<String, Object> selectKakaoMap = new HashMap<String, Object>();
                    selectKakaoMap.put("sbUserId", sbUserId);
                    selectKakaoMap.put("kakaoType", "PR");

                    // 템플릿 조회
                    String templateCode = "026010000934";
                    paramMap.put("templateCode", templateCode);
                    List<Map<String, Object>> templateListMap = webKakaoTemplateSqlMapDAO.selectKakaoTemplate(paramMap);
                    String kakaoContent = String.valueOf(templateListMap.get(0).get("content"));

                    log.debug("corpNum              :"+corpNum);
                    log.debug("userId               :"+userId);
                    log.debug("senderName           :"+senderName);
                    log.debug("senderPhoneNumber    :"+senderPhoneNumber);
                    log.debug("receiverNumber       :"+receiverNumber);

                    // 알림톡 등록
                    HashMap<String, Object> kakaoInsertParamMap = new HashMap<String, Object>();
                    kakaoInsertParamMap.put("regId",sbUserId);
                    kakaoInsertParamMap.put("modId",sbUserId);
                    kakaoInsertParamMap.put("sbUserId",sbUserId);
                    kakaoInsertParamMap.put("userName",userName);
                    kakaoInsertParamMap.put("receiver",receiverNumber);
                    kakaoInsertParamMap.put("templateCode", paramMap.get("templateCode"));
                    kakaoInsertParamMap.put("state","R");
                    kakaoInsertParamMap.put("tId", tId);
                    kakaoInsertParamMap.put("tDate", tDate);
                    kakaoInsertParamMap.put("sender",senderPhoneNumber);
                    kakaoInsertParamMap.put("popbillState", 0);
                    kakaoInsertParamMap.put("kakaoType", "PR");
                    kakaoInsertParamMap.put("chatKakaoId", ("K").concat(String.valueOf(System.currentTimeMillis())));

                    // 알림톡 내용
                    String content = kakaoContent;
                    content = content.replace("#{학생명}", userName);
                    content = content.replace("#{총학습시간}", totalStudyTime);
                    content = content.replace("#{전체개수}", totalCount);
                    content = content.replace("#{완료개수}", doneCount);
                    content = content.replace("#{달성률}", curRate);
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
                    msg.setReceiverNum(receiverNumber); // 수신번호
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

                    map.put("msgDesc", "발송 되었습니다.");
                } else {
                    map.put("msgDesc", "알림톡 수신 거부");
                }

                paramMap.put("proudSendYn", "Y");
                paramMap.put("cudFlag", "U");
                paramMap.put("modId", sbUserId);

                webUserPlanSqlMapDAO.updateDailyReport(paramMap);

                map.put("msgCode", Constants.OK);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl updateDailyReport END");
        return map;
    }

    /**
     * 플래너 - 복습 플랜 등록
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> insertReviewPlan(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl insertReviewPlan START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        try {
            boolean check = true;

            String sbUserId = (String) paramMap.get("sbUserId");
            String orgPlanId = (String) paramMap.get("orgPlanId");
            String reviewDate = (String) paramMap.get("reviewDate");
            String expectedTime = (String) paramMap.get("expectedTime");
            String reviewChatPlanId = (String) paramMap.get("reviewChatPlanId");

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(orgPlanId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "원본 플랜 식별자가 없습니다.");
            }

            if (StringUtils.isEmpty(reviewDate)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "복습 일자가 없습니다.");
            }

            if (StringUtils.isEmpty(expectedTime)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "목표 시간 정보가 없습니다.");
            }

            if (check) {

                //  복습이 등록된 상태라면 UPDATE
                if (!StringUtils.isEmpty(reviewChatPlanId)) {
                    paramMap.put("cudFlag", "U");
                    paramMap.put("modId", sbUserId);

                    webUserPlanSqlMapDAO.updateReviewPlan(paramMap);

                    map.put("msgDesc", "수정 되었습니다.");

                } else {
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                    String tId = String.valueOf(System.currentTimeMillis());
                    String tDate = simpleDateFormat.format(Long.parseLong(tId));
                    String chatPlanId = ("CP").concat(String.valueOf(System.currentTimeMillis()));

                    paramMap.put("tId",tId);
                    paramMap.put("tDate",tDate);
                    paramMap.put("chatPlanId",chatPlanId);

                    paramMap.put("planDate", reviewDate);
                    paramMap.put("orderNumber", webUserPlanSqlMapDAO.selectMaxOrder(paramMap));

                    webUserPlanSqlMapDAO.insertReviewPlan(paramMap);

                    map.put("tId", paramMap.get("tId"));
                    map.put("msgDesc", "등록 되었습니다.");
                }

                map.put("msgCode", Constants.OK);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl insertReviewPlan END");
        return map;
    }

    /**
     * 플래너 - 플랜 통계
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> selectPlanStats(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl selectPlanStats START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        try {
            boolean check = true;

            String sbUserId = (String) paramMap.get("sbUserId");
            String searchDate = (String) paramMap.get("searchDate");

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(searchDate)) {
                LocalDate now = LocalDate.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                String formatedNow = now.format(formatter);

                paramMap.put("searchDate", formatedNow);
            }

            if (check) {
                Map<String, Object> planMap = webUserPlanSqlMapDAO.selectPlanStats(paramMap);

                map.put("result", planMap);
                map.put("msgCode", Constants.OK);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl selectPlanStats END");
        return map;
    }

    /**
     * 플래너 - 반복 플랜 리스트 조회
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> selectRepeatPlanList(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl selectRepeatPlanList START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        try {
            boolean check = true;

            String sbUserId = (String) paramMap.get("sbUserId");
            String searchDate = (String) paramMap.get("searchDate");

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc", "사용자 정보가 없습니다.");
            }

            if (check) {
                List<Map<String, Object>> planList = webUserPlanSqlMapDAO.selectRepeatPlanList(paramMap);

                map.put("msgCode", Constants.OK);
                map.put("rows", planList);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl selectRepeatPlanList END");
        return map;
    }

    /**
     * 플래너 - 반복 플랜 등록
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> insertRepeatPlan(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl insertRepeatPlan START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        try {
            boolean check = true;

            String startDate = (String) paramMap.get("startDate");
            String endDate = (String) paramMap.get("endDate");
            String repeatDays = (String) paramMap.get("repeatDays");

            Map<String, String> requiredFields = new LinkedHashMap<>(); // 순서 보장
            requiredFields.put("sbUserId", "사용자 정보가 없습니다.");
            requiredFields.put("planOriginCode", "출처 정보가 없습니다.");
            requiredFields.put("planSubjectCode", "과목 정보가 없습니다.");
            requiredFields.put("periodType", "반복 기간 정보가 없습니다.");
            requiredFields.put("startDate", "시작일 정보가 없습니다.");
            requiredFields.put("endDate", "종료일 정보가 없습니다.");
            requiredFields.put("repeatDays", "반복 요일 정보가 없습니다.");
            requiredFields.put("contentName", "콘텐츠 정보가 없습니다.");
            requiredFields.put("studyRange", "학습 범위 정보가 없습니다.");
            requiredFields.put("expectedTime", "예상 시간 정보가 없습니다.");

            for (String key : requiredFields.keySet()) {
                if (StringUtils.isEmpty((String) paramMap.get(key))) {
                    map.put("msgCode", Constants.FAIL);
                    map.put("msgDesc", requiredFields.get(key));
                    check = false;
                    break;
                }
            }

            if (check) {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String tId = String.valueOf(System.currentTimeMillis());
                String tDate = simpleDateFormat.format(Long.parseLong(tId));
                String chatPlanRepeatIdParts = ("CPR").concat(String.valueOf(System.currentTimeMillis()));

                // 개별 플랜 생성을 위한 날짜 처리
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate startLocalDate = LocalDate.parse(startDate, formatter);
                LocalDate endLocalDate = LocalDate.parse(endDate, formatter);

                // 반복 요일
                List<Integer> selectedDays = Arrays.stream(repeatDays.split(","))
                        .map(String::trim)
                        .map(Integer::parseInt)
                        .collect(Collectors.toList());

                // 반복 플랜 마스터 등록
                paramMap.put("tId", tId);
                paramMap.put("tDate", tDate);
                paramMap.put("chatPlanRepeatIdParts", chatPlanRepeatIdParts);

                webUserPlanSqlMapDAO.insertPlanRepeat(paramMap);
                // selectKey return chatPlanRepeatId

                List<Map<String, Object>> planList = generatePlanList(startLocalDate, endLocalDate, selectedDays, paramMap);

                if (!planList.isEmpty()) {
                    webUserPlanSqlMapDAO.insertPlanBatch(planList);
                }

                map.put("msgCode", Constants.OK);
                map.put("msgDesc", "등록 되었습니다.");
                map.put("tId", paramMap.get("tId"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl insertRepeatPlan END");
        return map;
    }

    /**
     * 플래너 - 반복 플랜 업데이트
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> updateRepeatPlan(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl updateRepeatPlan START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        try {
            boolean check = true;

            String sbUserId = (String) paramMap.get("sbUserId");
            String chatPlanRepeatId = (String) paramMap.get("chatPlanRepeatId");
            String updateOption = (String) paramMap.get("updateOption");
            String startDate = (String) paramMap.get("startDate");
            String endDate = (String) paramMap.get("endDate");
            String repeatDays = (String) paramMap.get("repeatDays");

            Map<String, String> requiredFields = new LinkedHashMap<>(); // 순서 보장
            requiredFields.put("sbUserId", "사용자 정보가 없습니다.");
            requiredFields.put("chatPlanRepeatId", "반복 플랜 식별자 정보가 없습니다.");

            if (!"DELETE".equals(updateOption)) { // 업데이트만 해당
                requiredFields.put("updateOption", "수정 범위 정보가 없습니다.");
                requiredFields.put("planOriginCode", "출처 정보가 없습니다.");
                requiredFields.put("planSubjectCode", "과목 정보가 없습니다.");
                requiredFields.put("startDate", "시작일 정보가 없습니다.");
                requiredFields.put("endDate", "종료일 정보가 없습니다.");
                requiredFields.put("repeatDays", "반복 요일 정보가 없습니다.");
                requiredFields.put("contentName", "콘텐츠 정보가 없습니다.");
                requiredFields.put("studyRange", "학습 범위 정보가 없습니다.");
                requiredFields.put("expectedTime", "예상 시간 정보가 없습니다.");
            }

            for (String key : requiredFields.keySet()) {
                if (StringUtils.isEmpty((String) paramMap.get(key))) {
                    map.put("msgCode", Constants.FAIL);
                    map.put("msgDesc", requiredFields.get(key));
                    check = false;
                    break;
                }
            }

            if (check) {
                LocalDate tomorrow = LocalDate.now().plusDays(1);

                if ("DELETE".equals(updateOption)) { // 반복 플랜 삭제
                    // 기존 플랜 삭제 (오늘 이후)
                    HashMap<String, Object> delMap = new HashMap<>();
                    delMap.put("sbUserId", sbUserId);
                    delMap.put("modId", sbUserId);
                    delMap.put("cudFlag", "D");
                    delMap.put("chatPlanRepeatId", chatPlanRepeatId);
                    delMap.put("minimumDate", tomorrow.toString());
                    delMap.put("useYn", "N");
                    webUserPlanSqlMapDAO.updatePlan(delMap);

                    // 기존 플랜 반복 플랜 식별자 제거 (오늘 이전)
                    HashMap<String, Object> updateMap = new HashMap<>();
                    updateMap.put("sbUserId", sbUserId);
                    updateMap.put("modId", sbUserId);
                    updateMap.put("cudFlag", "U");
                    updateMap.put("chatPlanRepeatId", chatPlanRepeatId);
                    updateMap.put("repeatDelete", "Y");
                    updateMap.put("maximumDate", tomorrow.toString());
                    webUserPlanSqlMapDAO.updatePlan(updateMap);

                    // 반복 플랜 업데이트
                    paramMap.put("cudFlag", "D");
                    paramMap.put("useYn", "N");
                    webUserPlanSqlMapDAO.updatePlanRepeat(paramMap);

                    map.put("msgDesc", "삭제 되었습니다.");

                } else {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    LocalDate startLocalDate = LocalDate.parse(startDate, formatter);
                    LocalDate endLocalDate = LocalDate.parse(endDate, formatter);
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String tId = String.valueOf(System.currentTimeMillis());
                    String tDate = simpleDateFormat.format(Long.parseLong(tId));

                    paramMap.put("tId", tId);
                    paramMap.put("tDate", tDate);

                    // 반복 요일
                    List<Integer> selectedDays = Arrays.stream(repeatDays.split(","))
                            .map(String::trim)
                            .map(Integer::parseInt)
                            .collect(Collectors.toList());

                    if ("OPTION1".equals(updateOption)) { // OPTION1 : 내일부터 새 규칙 적용
                        // 기존 플랜 삭제 (오늘 이후)
                        HashMap<String, Object> delMap = new HashMap<>();
                        delMap.put("sbUserId", sbUserId);
                        delMap.put("modId", sbUserId);
                        delMap.put("cudFlag", "D");
                        delMap.put("chatPlanRepeatId", chatPlanRepeatId);
                        delMap.put("minimumDate", tomorrow.toString());
                        delMap.put("useYn", "N");
                        webUserPlanSqlMapDAO.updatePlan(delMap);

                        // 반복 플랜 업데이트
                        webUserPlanSqlMapDAO.updatePlanRepeat(paramMap);

                        List<Map<String, Object>> planList = generatePlanList(tomorrow, endLocalDate, selectedDays, paramMap);

                        if (!planList.isEmpty()) {
                            webUserPlanSqlMapDAO.insertPlanBatch(planList);
                        }

                    } else if ("OPTION2".equals(updateOption)) { // OPTION2 : 시작일 하루 뒤부터 새 규칙 적용
                        /*String chatPlanRepeatIdParts = ("CPR").concat(String.valueOf(System.currentTimeMillis()));

                        // 새 시작일 이후의 기존 플랜들 삭제
                        HashMap<String, Object> delMap = new HashMap<>();
                        delMap.put("sbUserId", sbUserId);
                        delMap.put("modId", sbUserId);
                        delMap.put("cudFlag", "D");
                        delMap.put("chatPlanRepeatId", chatPlanRepeatId);
                        delMap.put("minimumDate", startLocalDate.plusDays(1).toString());
                        delMap.put("useYn", "N");
                        webUserPlanSqlMapDAO.updatePlan(delMap);

                        // 기존 반복 플랜 종료일을 새 시작일
                        HashMap<String, Object> oldMap = new HashMap<>();
                        oldMap.put("sbUserId", sbUserId);
                        oldMap.put("modId", sbUserId);
                        oldMap.put("cudFlag", "U");
                        oldMap.put("chatPlanRepeatId", chatPlanRepeatId);
                        oldMap.put("endDate", startLocalDate.toString());

                        // 반복 플랜 업데이트
                        webUserPlanSqlMapDAO.updatePlanRepeat(oldMap);

                        // 신규 반복 플랜 등록
                        paramMap.put("chatPlanRepeatIdParts", chatPlanRepeatIdParts);
                        webUserPlanSqlMapDAO.insertPlanRepeat(paramMap);
                        // selectKey return chatPlanRepeatId

                        List<Map<String, Object>> planList = generatePlanList(startLocalDate, endLocalDate, selectedDays, paramMap);

                        if (!planList.isEmpty()) {
                            webUserPlanSqlMapDAO.insertPlanBatch(planList);
                        }*/
                        map.put("msgDesc", "수정 범위를 변경할 수 없습니다.");
                        map.put("msgCode", Constants.FAIL);
                    }

                    map.put("msgDesc", "수정 되었습니다.");
                }

                map.put("msgCode", Constants.OK);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl updateRepeatPlan END");
        return map;
    }

    /**
     * 날짜 루프 및 개별 플랜 등록
     * @param startDate
     * @param endDate
     * @param selectedDays
     * @param paramMap
     * @return
     * @throws Exception
     */
    private List<Map<String, Object>> generatePlanList(
            LocalDate startDate
            , LocalDate endDate
            , List<Integer> selectedDays
            , Map<String, Object> paramMap) throws Exception {

        List<Map<String, Object>> planList = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate date = startDate;

        while (!date.isAfter(endDate)) {
            int currentDayOfWeek = date.getDayOfWeek().getValue();

            if (selectedDays.contains(currentDayOfWeek)) {
                HashMap<String, Object> planMap = new HashMap<String, Object>(paramMap);
                String chatPlanId = ("CP").concat(String.valueOf(System.currentTimeMillis()));

                planMap.put("planDate", date.format(formatter));
                planMap.put("chatPlanId", chatPlanId);
                planMap.put("orderNumber",  webUserPlanSqlMapDAO.selectMaxOrder(planMap));

                planList.add(planMap);
            }

            date = date.plusDays(1);
        }

        return planList;
    }

}
