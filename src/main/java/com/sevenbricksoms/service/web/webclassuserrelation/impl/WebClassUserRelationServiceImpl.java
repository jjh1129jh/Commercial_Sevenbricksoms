package com.sevenbricksoms.service.web.webclassuserrelation.impl;

import com.popbill.api.KakaoService;
import com.popbill.api.PopbillException;
import com.popbill.api.kakao.KakaoButton;
import com.popbill.api.kakao.KakaoReceiver;
import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.controller.web.webchatcontroller.WebChatController;
import com.sevenbricksoms.dao.web.webclassuserrelation.WebClassUserRelationSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakao.WebKakaoSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakaotemplate.WebKakaoTemplateSqlMapDAO;
import com.sevenbricksoms.dao.web.webuser.WebUserSqlMapDAO;
import com.sevenbricksoms.dao.web.webuserplan.WebUserPlanSqlMapDAO;
import com.sevenbricksoms.service.web.webclassuserrelation.WebClassUserRelationService;
import com.sevenbricksoms.util.ValidationCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Slf4j
@Service("WebClassUserRelationService")
public class WebClassUserRelationServiceImpl implements WebClassUserRelationService{

	@Autowired
	private WebClassUserRelationSqlMapDAO webClassUserRelationSqlMapDAO;

	@Autowired
	private WebUserSqlMapDAO webUserSqlMapDAO;

    @Autowired
    private WebUserPlanSqlMapDAO webUserPlanSqlMapDAO;

    @Autowired
    private SimpMessagingTemplate template;

	private final ApplicationEventPublisher eventPublisher;

    public WebClassUserRelationServiceImpl(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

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
	 * 수업 교실, 학생 릴레이션 정보 총 갯수 조회
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectListClassUserRelationTotalCount(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassUserRelationServiceImpl selectListClassUserRelationTotalCount START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("chatClassDetailId     : "+paramMap.get("chatClassDetailId"));
		log.debug("endYn                 : "+paramMap.get("endYn"));

		try{
			List<Map<String, Object>> totalCountListMap = webClassUserRelationSqlMapDAO.selectTotalClassUserRelationCount(paramMap);

			map.put("msgCode", Constants.OK);
			map.put("success","true");
			map.put("totalCount",totalCountListMap.get(0).get("totalCount"));

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebClassUserRelationServiceImpl selectListClassUserRelationTotalCount END");
		return map;
	}

    /**
	 * 수업 교실, 학생 릴레이션 정보 리스트 조회 (List)
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectListClassUserRelation(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassUserRelationServiceImpl selectListClassUserRelation START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("chatClassDetailId     : "+paramMap.get("chatClassDetailId"));
		log.debug("endYn                 : "+paramMap.get("endYn"));

		try{
			List<Map<String, Object>> totalCountListMap = webClassUserRelationSqlMapDAO.selectTotalClassUserRelationCount(paramMap);
			List<Map<String, Object>> listMap = webClassUserRelationSqlMapDAO.selectListClassUserRelation(paramMap);

			map.put("msgCode", Constants.OK);
			map.put("success","true");
			map.put("totalCount",totalCountListMap.get(0).get("totalCount"));
			map.put("rows",listMap);

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebClassUserRelationServiceImpl selectListClassUserRelation END");
		return map;
	}

    /**
	 * 학생 입퇴실 내역 리스트 조회
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectListClassUserRelationUserHist(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassUserRelationServiceImpl selectListClassUserRelationUserHist START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("chatClassDetailId     : "+paramMap.get("chatClassDetailId"));
		log.debug("endYn                 : "+paramMap.get("endYn"));

		try{
			List<Map<String, Object>> listMap = webClassUserRelationSqlMapDAO.selectListClassUserRelationUserHist(paramMap);

			map.put("msgCode", Constants.OK);
			map.put("success","true");
			map.put("rows",listMap);

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebClassUserRelationServiceImpl selectListClassUserRelationUserHist END");
		return map;
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 상세 조회 (one)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectClassUserRelation(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassUserRelationServiceImpl selectClassUserRelation START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("userType     : "+paramMap.get("userType"));
		log.debug("sbUserId     : "+paramMap.get("sbUserId"));
		
		log.debug("chatClassUserRelationId      : "+paramMap.get("chatClassUserRelationId"));
		
		try{
			boolean check  = true;
			
			if(true == check){
				List<Map<String, Object>> listMap = webClassUserRelationSqlMapDAO.selectClassUserRelation(paramMap);
				int listMapSize = listMap.size();

				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("rows",listMap);
				
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassUserRelationServiceImpl selectClassUserRelation END");
		return map;
	}

	/**
	 * 종료 확인 (END_YN)
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectClassUserRelationEndYnCheck(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassUserRelationServiceImpl selectClassUserRelationEndYnCheck START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("userType     : "+paramMap.get("userType"));
		log.debug("sbUserId     : "+paramMap.get("sbUserId"));

		try{
			boolean check  = true;

			if(true == check){
				List<Map<String, Object>> listMap = webClassUserRelationSqlMapDAO.selectClassUserRelationEndYnCheck(paramMap);

				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("endYn",listMap.get(0).get("endYn"));
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebClassUserRelationServiceImpl selectClassUserRelationEndYnCheck END");
		return map;
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 등록
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertClassUserRelation(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebClassUserRelationServiceImpl insertClassUserRelation START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId      : "+paramMap.get("sbUserId"));
		log.debug("parentName      : "+paramMap.get("parentName"));

		log.debug("chatClassId         : "+paramMap.get("chatClassId"));
		log.debug("chatClassDetailId   : "+paramMap.get("chatClassDetailId"));

		try{
			boolean check  = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String chatClassId         = String.valueOf(paramMap.get("chatClassId"));
			String chatClassDetailId   = String.valueOf(paramMap.get("chatClassDetailId"));

			if(true != ValidationCheckUtil.emptyCheck(chatClassId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","수업 교실 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(chatClassDetailId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","수업 교실 상세 정보가 없습니다.");
			}else{

			}

			// 동일 사용자 로그아웃
			List<Map<String, Object>> checkListMap = webClassUserRelationSqlMapDAO.selectClassUserRelationCheck(paramMap);
			int checkListMapSize = checkListMap.size();

			if(0<checkListMapSize){
				String sbUserId = String.valueOf(checkListMap.get(0).get("sbUserId"));
				String chatSessionId = String.valueOf(checkListMap.get(0).get("chatSessionId"));
				String chatClassUserRelationId = String.valueOf(checkListMap.get(0).get("chatClassUserRelationId"));

				StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.DISCONNECT);
				accessor.setSessionId(chatSessionId);

				// 속성
				HashMap<String, Object> attributeMap = new HashMap<>();
				attributeMap.put("userId", sbUserId);
				attributeMap.put("roomId", chatClassDetailId);
				attributeMap.put("type", "U");
				accessor.setSessionAttributes(attributeMap);

				Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
				SessionDisconnectEvent event = new SessionDisconnectEvent(this, message, chatSessionId, CloseStatus.NORMAL);

				eventPublisher.publishEvent(event);


				map.put("disconnectChatSessionId", chatSessionId);
				map.put("disconnectChatClassUserRelationId", chatClassUserRelationId);

				log.debug("disconnect chatSessionId : "+chatSessionId);
				log.debug("disconnect chatClassUserRelationId : "+chatClassUserRelationId);

				WebChatController.ChatMessage chatMessage2 = new WebChatController.ChatMessage();
				chatMessage2.roomId = chatClassDetailId;
				chatMessage2.chatSessionId = chatSessionId;
				chatMessage2.disconnectSessionId = chatSessionId;
				chatMessage2.disconnectRelationId = chatClassUserRelationId;
				chatMessage2.msgType = "DISCONNECT";
				chatMessage2.chatType = "ONE";

				template.convertAndSend("/topic/rooms/"+chatClassDetailId, chatMessage2);
			}

			if(true == check){
				String chatClassUserRelationId = ("CUR").concat(String.valueOf(System.currentTimeMillis()));
				paramMap.put("tId",tId);
				paramMap.put("tDate",tDate);
				paramMap.put("chatClassUserRelationId",chatClassUserRelationId);
				paramMap.put("sbUserId", paramMap.get("sbUserId"));
				webClassUserRelationSqlMapDAO.insertClassUserRelation(paramMap);
				log.debug("chatClassUserRelationId :"+paramMap.get("id"));
				paramMap.put("chatClassUserRelationId", paramMap.get("id"));
				map.put("chatClassUserRelationId", paramMap.get("chatClassUserRelationId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "등록되었습니다.");
				map.put("tId", paramMap.get("tId"));
				
				
				
				HashMap<String, Object> selectMap = new HashMap<String, Object>();
				selectMap.put("sbUserId", paramMap.get("sbUserId"));

				List<Map<String, Object>> userListMap = webUserSqlMapDAO.selectUser(selectMap);
				int userListMapSize = userListMap.size();
				
				if(0<userListMapSize){
					map.put("sbUserId", userListMap.get(0).get("sbUserId"));
					map.put("userName", userListMap.get(0).get("name"));
					map.put("type", userListMap.get(0).get("type"));					
					map.put("enterDate", userListMap.get(0).get("writeDate"));
					map.put("orgSeconds", userListMap.get(0).get("orgSeconds"));
					map.put("grade", userListMap.get(0).get("grade"));
					map.put("koreanLevelName", userListMap.get(0).get("koreanLevelName"));
					map.put("mathematicsLevelName", userListMap.get(0).get("mathematicsLevelName"));
					map.put("englishLevelName", userListMap.get(0).get("englishLevelName"));

					paramMap.put("parentPhoneNumber", userListMap.get(0).get("parentPhoneNumber"));
				}
			}


			if(true == check){
				// 시간 체크
				LocalTime time = LocalTime.now();
				int hour = time.getHour();

                // 09:00:00 ~ 21:59:59
				if(hour >= 9 && hour < 22){
					List<Map<String, Object>> listMap = webClassUserRelationSqlMapDAO.selectClassUserRelation(paramMap);
					String sbUserId = String.valueOf(String.valueOf(listMap.get(0).get("sbUserId")));
					String parentName = String.valueOf(paramMap.get("parentName"));
					String userName = String.valueOf(String.valueOf(listMap.get(0).get("userName")));
					String startDate = String.valueOf(String.valueOf(listMap.get(0).get("startDate")));
					String notificationTalkYn = String.valueOf(String.valueOf(listMap.get(0).get("notificationTalkYn")));

					// 입장 알림 메시지 전송
					HashMap<String, Object> selectKakaoMap = new HashMap<String, Object>();
					selectKakaoMap.put("sbUserId", paramMap.get("sbUserId"));
					selectKakaoMap.put("kakaoType", "IN");

					List<Map<String, Object>> checkMessageListMap = webKakaoSqlMapDAO.selectKakaoSendCheck(selectKakaoMap);
					int checkMessageListMapSize = checkMessageListMap.size();

                    // 하루 3회 제한
					if(3 > checkMessageListMapSize && ("Y").equals(notificationTalkYn)){
						// 템플릿 조회
						String templateCode = "025120000601";
						paramMap.put("templateCode", templateCode);
						List<Map<String, Object>> templateListMap = webKakaoTemplateSqlMapDAO.selectKakaoTemplate(paramMap);
						String kakaoContent = String.valueOf(templateListMap.get(0).get("content"));


						String receiverNumber = String.valueOf(paramMap.get("parentPhoneNumber"));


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
						kakaoInsertParamMap.put("kakaoType", "IN");
						kakaoInsertParamMap.put("chatKakaoId", ("K").concat(String.valueOf(System.currentTimeMillis())));

						// 알림톡 내용
						String content = kakaoContent;
						content = content.replace("#{학부모명}", parentName);
						content = content.replace("#{학생명}", userName);
						content = content.replace("#{입장시간}", startDate);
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
					}
				}
			}


		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassUserRelationServiceImpl insertClassUserRelation END");
		return map;
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 수정
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateClassUserRelation(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebClassUserRelationServiceImpl updateClassUserRelation START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("sbUserId            : "+paramMap.get("sbUserId"));
		log.debug("chatClassDetailId   : "+paramMap.get("chatClassDetailId"));
		log.debug("chatSessionId       : "+paramMap.get("chatSessionId"));

		try{
			boolean check  = true;

			String chatClassDetailId  = String.valueOf(paramMap.get("chatClassDetailId"));
			String sbUserId           = String.valueOf(paramMap.get("sbUserId"));
			String chatSessionId      = String.valueOf(paramMap.get("chatSessionId"));

			if(true != ValidationCheckUtil.emptyCheck(chatClassDetailId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","수업 교실 상세 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학생 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(chatSessionId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","채팅 소켓 세션 식별자 정보가 없습니다.");
			}

			if(true == check){
				webClassUserRelationSqlMapDAO.updateClassUserRelation(paramMap);
				map.put("chatClassUserRelationId", paramMap.get("chatClassUserRelationId"));

                // 전체 플랜 Do Study 타이머 진행 중 컬럼 종료 처리
                HashMap<String, Object> planUpdateMap = new HashMap<String, Object>();
                planUpdateMap.put("sbUserId", paramMap.get("sbUserId"));
                planUpdateMap.put("modId", paramMap.get("sbUserId"));
                planUpdateMap.put("cudFlag", "U");
                planUpdateMap.put("doStudyTimerYn", "N");

                webUserPlanSqlMapDAO.updatePlan(planUpdateMap);


                // 학습 종료 알림톡
                int planCompleteCount = Integer.parseInt(String.valueOf(paramMap.get("planCompleteCount")));

                List<Map<String, Object>> userListMap = webUserSqlMapDAO.selectUser(paramMap);
                String notificationTalkYn = String.valueOf(String.valueOf(userListMap.get(0).get("notificationTalkYn")));
                String receiverNumber = String.valueOf(userListMap.get(0).get("parentPhoneNumber"));
                String parentName = String.valueOf(userListMap.get(0).get("parentName"));
                String userName = String.valueOf(userListMap.get(0).get("userName"));


                if ("Y".equals(notificationTalkYn)) {
                    String tId = String.valueOf(System.currentTimeMillis());
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String tDate = simpleDateFormat.format(Long.parseLong(tId));

                    LocalDateTime now = LocalDateTime.now();
                    int hour = now.getHour();

                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    String formatedNow = now.format(formatter);
                    paramMap.put("searchDate", formatedNow); // 리포트, 플랜 조회 시 사용

                    Map<String, Object> reportMap = webUserPlanSqlMapDAO.selectDailyReport(paramMap);
                    if (planCompleteCount > 0 && (reportMap == null || "N".equals(reportMap.get("proudSendYn")))) { // 부모님께 자랑 안했을 때만 1, 2차 종료 알림

                        HashMap<String, Object> selectKakaoMap = new HashMap<String, Object>();
                        selectKakaoMap.put("sbUserId", paramMap.get("sbUserId"));
                        selectKakaoMap.put("kakaoType", "END");

                        List<Map<String, Object>> checkMessageListMap = webKakaoSqlMapDAO.selectKakaoSendCheck(selectKakaoMap);
                        if (checkMessageListMap == null || checkMessageListMap.isEmpty()) { // 오늘 기준 학습 1차 종료 알림 중복 방지

                            // 템플릿 조회
                            String templateCode = "026010002186";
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
                            kakaoInsertParamMap.put("kakaoType", "END");
                            kakaoInsertParamMap.put("chatKakaoId", ("K").concat(String.valueOf(System.currentTimeMillis())));

                            Map<String, Object> planMap = webUserPlanSqlMapDAO.selectPlanStats(paramMap);

                            // 달성률
                            int totalCount = Integer.parseInt(String.valueOf(planMap.get("totalCount")));
                            int doneCount = Integer.parseInt(String.valueOf(planMap.get("doneCount")));
                            int curRate = (totalCount > 0) ? (doneCount * 100 / totalCount) : 0;

                            // 시간 포맷
                            long totalSeconds = Long.parseLong(String.valueOf(planMap.get("totalSeconds")));

                            long h = totalSeconds / 3600;
                            long m = (totalSeconds % 3600) / 60;
                            long s = totalSeconds % 60;

                            List<String> timeParts = new ArrayList<>();

                            if (h > 0) {
                                timeParts.add(h + "시간");
                            }
                            if (m > 0) {
                                timeParts.add(m + "분");
                            }
                            if (s > 0 || timeParts.isEmpty()) {
                                timeParts.add(s + "초");
                            }

                            String totalStudyTime = String.join(" ", timeParts);

                            // 알림톡 내용
                            String content = kakaoContent;
                            content = content.replace("#{학생명}", userName);
                            content = content.replace("#{총학습시간}", totalStudyTime);
                            content = content.replace("#{전체개수}", String.valueOf(totalCount));
                            content = content.replace("#{완료개수}", String.valueOf(doneCount));
                            content = content.replace("#{달성률}", String.valueOf(curRate));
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

                        } else { // 오늘 기준 학습 1차 종료 알림 발송되었으면 2차 종료 알림 발송
                            HashMap<String, Object> selectReKakaoMap = new HashMap<String, Object>();
                            selectReKakaoMap.put("sbUserId", paramMap.get("sbUserId"));
                            selectReKakaoMap.put("kakaoType", "RND");

                            List<Map<String, Object>> checkMessageReListMap = webKakaoSqlMapDAO.selectKakaoSendCheck(selectReKakaoMap);
                            if (checkMessageReListMap == null || checkMessageReListMap.isEmpty()) { // 오늘 기준 학습 2차 종료 알림 중복 방지

                                // 템플릿 조회
                                String templateCode = "026010000929";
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
                                kakaoInsertParamMap.put("kakaoType", "RND");
                                kakaoInsertParamMap.put("chatKakaoId", ("K").concat(String.valueOf(System.currentTimeMillis())));

                                Map<String, Object> planMap = webUserPlanSqlMapDAO.selectPlanStats(paramMap);

                                // 달성률
                                int totalCount = Integer.parseInt(String.valueOf(planMap.get("totalCount")));
                                int doneCount = Integer.parseInt(String.valueOf(planMap.get("doneCount")));
                                int curRate = (totalCount > 0) ? (doneCount * 100 / totalCount) : 0;

                                // 시간 포맷
                                long totalSeconds = Long.parseLong(String.valueOf(planMap.get("totalSeconds")));

                                long h = totalSeconds / 3600;
                                long m = (totalSeconds % 3600) / 60;
                                long s = totalSeconds % 60;

                                List<String> timeParts = new ArrayList<>();

                                if (h > 0) {
                                    timeParts.add(h + "시간");
                                }
                                if (m > 0) {
                                    timeParts.add(m + "분");
                                }
                                if (s > 0 || timeParts.isEmpty()) {
                                    timeParts.add(s + "초");
                                }

                                String totalStudyTime = String.join(" ", timeParts);

                                // 알림톡 내용
                                String content = kakaoContent;
                                content = content.replace("#{학생명}", userName);
                                content = content.replace("#{총학습시간}", totalStudyTime);
                                content = content.replace("#{전체개수}", String.valueOf(totalCount));
                                content = content.replace("#{완료개수}", String.valueOf(doneCount));
                                content = content.replace("#{달성률}", String.valueOf(curRate));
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

                            }
                        }
                    }

                    // 09:00:00 ~ 21:59:59
                    if(hour >= 9 && hour < 22){
                        // 퇴실 알림 메시지 전송
                        HashMap<String, Object> selectKakaoMap = new HashMap<String, Object>();
                        selectKakaoMap.put("sbUserId", paramMap.get("sbUserId"));
                        selectKakaoMap.put("kakaoType", "OUT");

                        List<Map<String, Object>> checkMessageListMap = webKakaoSqlMapDAO.selectKakaoSendCheck(selectKakaoMap);
                        int checkMessageListMapSize = checkMessageListMap.size();

                        // 하루 3회 제한
                        if(3 > checkMessageListMapSize){
                            String endTimeStr = now.format(DateTimeFormatter.ofPattern("HH시 mm분"));

                            // 템플릿 조회
                            String templateCode = "026010002195";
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
                            kakaoInsertParamMap.put("kakaoType", "OUT");
                            kakaoInsertParamMap.put("chatKakaoId", ("K").concat(String.valueOf(System.currentTimeMillis())));

                            // 알림톡 내용
                            String content = kakaoContent;
                            content = content.replace("#{학부모명}", parentName);
                            content = content.replace("#{학생명}", userName);
                            content = content.replace("#{퇴장시간}", endTimeStr);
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
                        }
                    }

                }

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassUserRelationServiceImpl updateClassUserRelation END");
		return map;
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 sessionId 수정
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateClassUserRelationSessionId(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebClassUserRelationServiceImpl updateClassUserRelationSessionId START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId                 : "+paramMap.get("sbUserId"));
		log.debug("chatSessionId            : "+paramMap.get("chatSessionId"));
		log.debug("chatClassUserRelationId  : "+paramMap.get("chatClassUserRelationId"));
		log.debug("wsUrl                    : "+paramMap.get("wsUrl"));

		try{
			boolean check  = true;

			String sbUserId                 = String.valueOf(paramMap.get("sbUserId"));
			String chatSessionId            = String.valueOf(paramMap.get("chatSessionId"));
			String chatClassUserRelationId  = String.valueOf(paramMap.get("chatClassUserRelationId"));
			String wsUrl                    = String.valueOf(paramMap.get("wsUrl"));

			if(true != ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학생 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(chatSessionId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","채팅 소켓 세션 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(chatClassUserRelationId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","수업 교실, 학생 릴레이션 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(wsUrl)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","웹 소켓 url 정보가 없습니다.");
			}

			if(true == check){
				paramMap.put("modId", paramMap.get("sbUserId"));
				webClassUserRelationSqlMapDAO.updateClassUserRelationSessionId(paramMap);
				map.put("chatClassUserRelationId", paramMap.get("chatClassUserRelationId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebClassUserRelationServiceImpl updateClassUserRelationSessionId END");
		return map;
	}
}
