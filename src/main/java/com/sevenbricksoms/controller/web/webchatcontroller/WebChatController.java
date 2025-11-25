package com.sevenbricksoms.controller.web.webchatcontroller;


import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webclassmanagerrelation.WebClassManagerRelationService;
import com.sevenbricksoms.service.web.webclasstalk.WebClassTalkService;
import com.sevenbricksoms.service.web.webclasstalkcontent.WebClassTalkContentService;
import com.sevenbricksoms.service.web.webclassuserrelation.WebClassUserRelationService;
import com.sevenbricksoms.service.web.webrtcapiutil.WebRTCApiUtilService;
import com.sevenbricksoms.util.HttpUtil;
import com.sevenbricksoms.util.RequestLogUtil;
import com.sevenbricksoms.util.ValidationCheckUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;


@Slf4j
@RestController
public class WebChatController {

    @Autowired
    private SimpMessagingTemplate template;

    @Autowired
    private WebClassTalkContentService webClassTalkContentService;

    @Autowired
    private WebClassUserRelationService webClassUserRelationService;

    @Autowired
    private WebClassManagerRelationService webClassManagerRelationService;

    @Autowired
    private WebClassTalkService webClassTalkService;

    @Autowired
    private WebRTCApiUtilService webRTCApiUtilService;

    @Autowired
    private LogHistoryService logHistoryService;

    private final List<Map<String, Object>> classTalk;
    private final List<Map<String, Object>> classUserRelation;

    private final ApplicationEventPublisher eventPublisher;

    public WebChatController(List<Map<String, Object>> classTalk, List<Map<String, Object>> classUserRelation, ApplicationEventPublisher eventPublisher) {
        this.classTalk = classTalk;
        this.classUserRelation = classUserRelation;
        this.eventPublisher = eventPublisher;
    }

    public static class ChatMessage {
        public String roomId; // 방식별자
        public String userId; // 사용자 식별자
        public String userName; // 사용자 이름
        public String type; // 사용자 타입 (M : 선생님, U : 학생)
        public String enterDate; // 입실시간
        public String grade; // 학년
        public String koreanLevelName; // 국어 레벨 이름
        public String mathematicsLevelName; // 수학 레벨 이름
        public String englishLevelName; // 영어 레벨 이름
        public String content; // 메시지 내용
        public String fileUrl; // 이미지 URL
        public String chatSessionId; // session Id
        public String msgType; // 메시지 구분 (ENTER, LEAVE, MESSAGE)
        public String chatType; // 채팅 구분 (ALL, ONE)
        public List<Map<String, Object>> classTalkList; // 왼쪽 상담대기 리스트
        public List<Map<String, Object>> classUserRelationList; // 오른쪽 학생 리스트
        public String newRoomId; // 새로운 roomId (일대일 채팅 roomId)
        public String sendId; // 보내는 사람 식별자
        public String receiveId; // 받는 사람 식별자
        public String chatClassUserRelationId; // 방 - 학생 릴레이션 식별자
        public String chatClassManagerRelationId; // 방 - 선생님 릴레이션 식별자
        public String wsUrl; // 웹 소켓 url
        public String disconnectSessionId;
        public String disconnectRelationId;
    }

    /****************************************************************************************************/

    private final List<String> connectedSessions = new ArrayList<>();

    private final AtomicInteger activeSessions = new AtomicInteger(0);

    /****************************************************************************************************/

	/**
	 * 채팅 소켓 SESSION ID 리스트 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webchat/selectListChatSessionId.do")
	public ModelAndView selectListChatSessionId(HttpSession session, HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebChatController selectListChatSessionId START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

        List<String> sessionIdList = getConnectedSessions();

        map.put("sessionIdList", sessionIdList);

		log.debug("WebChatController selectListChatSessionId END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

    @MessageMapping("/chat/enterRoom")
    public void enterRoom(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor) {

        String msgType  = chatMessage.msgType;
        String chatType = chatMessage.chatType;

        if(("ENTER").equals(msgType)){
            if(("ALL").equals(chatType)){
                if(true == ValidationCheckUtil.emptyCheck(chatMessage.disconnectSessionId)){
                    // 강제 종료해야 할 사용자가 있는 경우
                    String disconnectSessionId = chatMessage.disconnectSessionId;
                    log.debug("disconnectSessionId : "+disconnectSessionId);

                    /*StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.DISCONNECT);
                    accessor.setSessionId(chatMessage.disconnectSessionId);

                    HashMap<String, Object> tempMap = new HashMap<>();
                    tempMap.put("userId", chatMessage.userId);
                    tempMap.put("roomId", chatMessage.roomId);
                    tempMap.put("type", "U");


                    accessor.setSessionAttributes(tempMap);

                    Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
                    SessionDisconnectEvent event = new SessionDisconnectEvent(this, message, disconnectSessionId, CloseStatus.NORMAL);

                    eventPublisher.publishEvent(event);*/


                    /*ChatMessage chatMessage2 = new ChatMessage();
                    chatMessage2.roomId = chatMessage.roomId;
                    chatMessage2.chatSessionId = chatMessage.disconnectSessionId;
                    chatMessage2.disconnectSessionId = chatMessage.disconnectSessionId;
                    chatMessage2.disconnectRelationId = chatMessage.disconnectRelationId;
                    chatMessage2.msgType = "DISCONNECT";
                    chatMessage2.chatType = "ONE";

                    template.convertAndSend("/topic/rooms/"+chatMessage.roomId, chatMessage2);*/
                }

                HashMap<String, Object> map = new HashMap<String, Object>();
                String tId = String.valueOf(System.currentTimeMillis());

                map.put("roomId", chatMessage.roomId);
                map.put("userId", chatMessage.userId);
                map.put("userName", chatMessage.userName);
                map.put("type", chatMessage.type);
                map.put("enterDate", chatMessage.enterDate);
                map.put("grade", chatMessage.grade);
                map.put("koreanLevelName", chatMessage.koreanLevelName);
                map.put("mathematicsLevelName", chatMessage.mathematicsLevelName);
                map.put("englishLevelName", chatMessage.englishLevelName);
                map.put("chatSessionId", chatMessage.chatSessionId);

                classUserRelation.add(map);

                headerAccessor.getSessionAttributes().put("userId", chatMessage.userId);
                headerAccessor.getSessionAttributes().put("roomId", chatMessage.roomId);
                headerAccessor.getSessionAttributes().put("type", chatMessage.type);

                chatMessage.classUserRelationList = classUserRelation;
                chatMessage.classTalkList = classTalk;

                template.convertAndSend("/topic/rooms/"+chatMessage.roomId, chatMessage);

                // 세션 아이디 업데이트
                try {
                    HashMap<String, Object> updateMap = new HashMap<String, Object>();

                    updateMap.put("chatSessionId", chatMessage.chatSessionId);
                    if(("M").equals(chatMessage.type)){
                        updateMap.put("sbManagerId", chatMessage.userId);
                        updateMap.put("chatClassManagerRelationId", chatMessage.chatClassManagerRelationId);
                        updateMap.put("wsUrl", chatMessage.wsUrl);

                        webClassManagerRelationService.updateClassManagerRelationSessionId(updateMap);
                    }else if(("U").equals(chatMessage.type)){
                        updateMap.put("sbUserId", chatMessage.userId);
                        updateMap.put("chatClassUserRelationId", chatMessage.chatClassUserRelationId);
                        updateMap.put("wsUrl", chatMessage.wsUrl);

                        webClassUserRelationService.updateClassUserRelationSessionId(updateMap);
                    }

//                    logHistoryService.insertLogHistoryChat(updateMap);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                // 로그 히스토리 저장 (들어올 때)
                try {
                    HashMap<String, Object> insertMap = new HashMap<String, Object>();

                    insertMap.put("url", "/chat/enterRoom");
                    insertMap.put("func", "enterRoom");
                    insertMap.put("funcName", "방 들어오기");
                    insertMap.put("service", "WebChatController");
                    insertMap.put("serviceName", "채팅소켓");
                    insertMap.put("requestValue", String.valueOf(map));
                    insertMap.put("responseValue", "");
                    insertMap.put("tId", tId);
                    insertMap.put("resultCode", "SUCCESS");
                    insertMap.put("resultMsg", "");
                    if(("M").equals(chatMessage.type)){
                        insertMap.put("sbManagerId", chatMessage.userId);
                    }else if(("U").equals(chatMessage.type)){
                        insertMap.put("sbUserId", chatMessage.userId);
                    }

                    logHistoryService.insertLogHistoryChat(insertMap);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

            }else if(("ONE").equals(chatType)){

                template.convertAndSend("/topic/rooms/"+chatMessage.roomId, chatMessage);

                // 상담 수정
                try{
                    HashMap<String, Object> paramMap = new HashMap<String, Object>();
                    paramMap.put("roomId", chatMessage.roomId);
                    paramMap.put("userId", chatMessage.userId);
                    paramMap.put("type", chatMessage.type);
                    paramMap.put("newRoomId", chatMessage.newRoomId);
                    paramMap.put("status", "G");

                    webClassTalkService.updateClassTalk(paramMap);

                }catch(Exception e){
                    e.printStackTrace();
                }

            }else if(("TALK").equals(chatType)){

                // 현재 시간
                LocalDateTime now = LocalDateTime.now();
                String formatedNow = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

                chatMessage.enterDate = formatedNow;

                // 상담 대기 추가
                HashMap<String, Object> map = new HashMap<String, Object>();

                map.put("roomId", chatMessage.roomId);
                map.put("userId", chatMessage.userId);
                map.put("userName", chatMessage.userName);
                map.put("type", chatMessage.type);
                map.put("enterDate", chatMessage.enterDate);
                map.put("chatSessionId", chatMessage.chatSessionId);

                classTalk.add(map);

                chatMessage.classTalkList = classTalk;

                template.convertAndSend("/topic/rooms/"+chatMessage.roomId, chatMessage);

                try{
                    // 상담 등록
                    HashMap<String, Object> paramMap = new HashMap<String, Object>();

                    paramMap.put("roomId", chatMessage.roomId);
                    paramMap.put("userId", chatMessage.userId);
                    paramMap.put("type", chatMessage.type);

                    webClassTalkService.insertClassTalk(paramMap);

                }catch(Exception e){
                    e.printStackTrace();
                }
            }
        }
    }

    @MessageMapping("/chat/leaveRoom")
    public void leaveRoom(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor) {

        String msgType  = chatMessage.msgType;
        String chatType = chatMessage.chatType;

        if(("LEAVE").equals(msgType)){
            if(("ALL").equals(chatType)){

            }else if(("ONE").equals(chatType)){

                String receiveId = chatMessage.receiveId;

                for(int i = 0; i<classTalk.size(); i++){
                    if((receiveId).equals(classTalk.get(i).get("userId"))){
                        classTalk.remove(i);
                        break;
                    }
                }

                chatMessage.classUserRelationList = classUserRelation;
                chatMessage.classTalkList = classTalk;

                template.convertAndSend("/topic/rooms/"+chatMessage.roomId, chatMessage);


                // 상담 수정
                try{
                    HashMap<String, Object> paramMap = new HashMap<String, Object>();
                    paramMap.put("roomId", chatMessage.roomId);
                    paramMap.put("userId", chatMessage.userId);
                    paramMap.put("type", chatMessage.type);
                    paramMap.put("newRoomId", chatMessage.roomId);
                    paramMap.put("status", "Y");

                    webClassTalkService.updateClassTalk(paramMap);

                }catch(Exception e){
                    e.printStackTrace();
                }


            }else if(("TALK").equals(chatType)){

                // 상담 대기 삭제
                HashMap<String, Object> map = new HashMap<String, Object>();

                map.put("roomId", chatMessage.roomId);
                map.put("userId", chatMessage.userId);
                map.put("userName", chatMessage.userName);
                map.put("type", chatMessage.type);
                map.put("chatSessionId", chatMessage.chatSessionId);

                String userId = chatMessage.userId;


                // 상담대기 목록 리스트에서 제거
                for(int i = 0; i<classTalk.size(); i++){
                    if((userId).equals(classTalk.get(i).get("userId"))){
                        classTalk.remove(i);
                        break;
                    }
                }

                chatMessage.classTalkList = classTalk;

                template.convertAndSend("/topic/rooms/"+chatMessage.roomId, chatMessage);

                try{
                    // 상담 삭제
                    HashMap<String, Object> paramMap = new HashMap<String, Object>();

                    paramMap.put("roomId", chatMessage.roomId);
                    paramMap.put("userId", chatMessage.userId);
                    paramMap.put("type", chatMessage.type);
                    paramMap.put("status", "R");

                    webClassTalkService.deleteClassTalk(paramMap);

                }catch(Exception e){
                    e.printStackTrace();
                }
            }
        }
    }

    @MessageMapping("/chat/disconnect")
    public void disconnect(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor) {

        log.debug("disconnect session Start");

        String disconnectSessionId  = chatMessage.disconnectSessionId;
        String disconnectRelationId = chatMessage.disconnectRelationId;

        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.DISCONNECT);
        accessor.setSessionId(disconnectSessionId);

        log.debug("disconnect session End");
    }


    @MessageMapping("/chat/{roomId}/sendMessage")
    public void sendMessage(@Payload ChatMessage chatMessage) {

        template.convertAndSend("/topic/rooms/"+chatMessage.roomId, chatMessage);

        // DB 저장
        try{
            if(("MESSAGE").equals(chatMessage.msgType)){
                HashMap<String, Object> paramMap = new HashMap<String, Object>();
                if(("M").equals(chatMessage.type)){
                    paramMap.put("sbManagerId", chatMessage.sendId);
                    paramMap.put("sbUserId", chatMessage.receiveId);
                }else if(("U").equals(chatMessage.type)){
                    paramMap.put("sbUserId", chatMessage.sendId);
                    paramMap.put("sbManagerId", chatMessage.receiveId);
                }

                paramMap.put("chatClassTalkId", null);
                paramMap.put("sendId", chatMessage.sendId);
                paramMap.put("content", chatMessage.content);
                paramMap.put("chatType", chatMessage.chatType);

                webClassTalkContentService.insertClassTalkContent(paramMap);
            }else if(("LEAVE").equals(chatMessage.msgType)){

            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

/****************************************************************************************************/

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        log.debug("=======================================================================");
        log.debug(" handleWebSocketConnectListener SessionConnectedEvent  1   :"+ event);
        log.debug(" handleWebSocketConnectListener SessionConnectedEvent  2   :"+ event.getMessage().getHeaders().get("simpSessionId"));

        Message<?> connectMessage = (Message<?>) event.getMessage().getHeaders().get("simpConnectMessage");
        if (connectMessage != null) {
            StompHeaderAccessor connectHeaderAccessor = StompHeaderAccessor.wrap(connectMessage);

            // 방법 2: 각각의 헤더를 개별적으로 가져오기 (권장)
            String userId = connectHeaderAccessor.getFirstNativeHeader("userId");
            String roomId = connectHeaderAccessor.getFirstNativeHeader("roomId");
            String type = connectHeaderAccessor.getFirstNativeHeader("type");

            log.debug("userId: {}", userId);
            log.debug("roomId: {}", roomId);
            log.debug("type: {}", type);
        }

        connectedSessions.add(String.valueOf(event.getMessage().getHeaders().get("simpSessionId")));

        activeSessions.incrementAndGet();
        log.debug(" handleWebSocketConnectListener activeSessions  :"+ activeSessions.get());
        log.debug("=======================================================================");
        broadcastActiveSessions();
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {

        log.debug("handleWebSocketDisconnectListener start");

        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());

        log.debug("=======================================================================");
        log.debug(" handleWebSocketDisconnectListener SessionConnectedEvent  :"+ event);
        activeSessions.decrementAndGet();
        log.debug(" handleWebSocketDisconnectListener activeSessions  :"+ activeSessions.get());
        String userId = String.valueOf(headerAccessor.getSessionAttributes().get("userId"));
        String roomId = String.valueOf(headerAccessor.getSessionAttributes().get("roomId"));
        String type   = String.valueOf(headerAccessor.getSessionAttributes().get("type"));
        String sessionId = event.getSessionId(); // 종료된 세션의 ID
        connectedSessions.remove(sessionId);
        log.debug(" handleWebSocketDisconnectListener sessionId  :"+sessionId);
        log.debug(" handleWebSocketDisconnectListener userId     :"+userId);
        log.debug(" handleWebSocketDisconnectListener roomId     :"+roomId);
        log.debug("=======================================================================");

        String tId = String.valueOf(System.currentTimeMillis());

        // 방에 인원 리스트에서 제거
        for(int i = 0; i<classUserRelation.size(); i++){
            if((userId).equals(classUserRelation.get(i).get("userId"))){
                classUserRelation.remove(i);
                break;
            }
        }

        // 상담대기 목록 리스트에서 제거
        for(int i = 0; i<classTalk.size(); i++){
            if((userId).equals(classTalk.get(i).get("userId"))){
                classTalk.remove(i);
                break;
            }
        }

        ChatMessage chatMessage = new ChatMessage();
        chatMessage.roomId = roomId;
        chatMessage.userId = userId;  // 삭제할 학생 식별자
        chatMessage.msgType = "LEAVE";
        chatMessage.chatType = "ALL";
        chatMessage.type = type;
        chatMessage.classUserRelationList = classUserRelation;

        template.convertAndSend("/topic/rooms/"+roomId, chatMessage);
        
        // 로그아웃으로 넘김
        HashMap<String, Object> paramMap = new HashMap<String, Object>();
        try {
            paramMap.put("chatClassDetailId", roomId);
            paramMap.put("chatSessionId", sessionId);

            if(("M").equals(type)){
                paramMap.put("sbManagerId", userId);
                paramMap.put("modId", userId);
                webClassManagerRelationService.updateClassManagerRelation(paramMap);
            }else if(("U").equals(type)){
                paramMap.put("sbUserId", userId);
                paramMap.put("modId", userId);
                webClassUserRelationService.updateClassUserRelation(paramMap);

                paramMap = new HashMap<String, Object>();
                paramMap.put("roomId", chatMessage.roomId);
                paramMap.put("userId", chatMessage.userId);
                paramMap.put("type", type);
                paramMap.put("status", "Y");

                webClassTalkService.updateClassTalk(paramMap);
            }

            // 방 나가기 API
            // + 방 인원 조회
            // + 방 인원 없을 시, 방 삭제
            HashMap<String, Object> deleteMap = new HashMap<String, Object>();
            deleteMap.put("roomId", roomId);
            deleteMap.put("userId", userId);
            webRTCApiUtilService.deleteRoomUser(deleteMap);

        }catch (Exception e){
            e.printStackTrace();
        }

        // 로그 히스토리 저장 (나갈 때)
        try {
            HashMap<String, Object> insertMap = new HashMap<String, Object>();

            insertMap.put("url", "/chat/leaveRoom");
            insertMap.put("func", "handleWebSocketDisconnectListener");
            insertMap.put("funcName", "방 나가기");
            insertMap.put("service", "WebChatController");
            insertMap.put("serviceName", "채팅소켓");
            insertMap.put("requestValue", String.valueOf(paramMap));
            insertMap.put("responseValue", "");
            insertMap.put("tId", tId);
            insertMap.put("resultCode", "SUCCESS");
            insertMap.put("resultMsg", "");
            if(("M").equals(type)){
                insertMap.put("sbManagerId", paramMap.get("sbManagerId"));
            }else if(("U").equals(type)){
                insertMap.put("sbUserId", paramMap.get("sbUserId"));
            }

            logHistoryService.insertLogHistoryChat(insertMap);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 종료될 때 릴레이션 테이블에서 조회 후 없는 사용자 제거
//        disconnectSession();


        broadcastActiveSessions();
    }

    public void broadcastActiveSessions() {
        log.debug("=======================================================================");
//        log.debug("messagingTemplate   :" + messagingTemplate);
        log.debug("connectedSessions List    :" + getConnectedSessions());
        log.debug("=======================================================================");
//        messagingTemplate.convertAndSend("/topic/activeSessions", activeSessions.get());
    }

    public List<String> getConnectedSessions() {
        return connectedSessions;
    }

    public void disconnectSession() {
//        StompHeaderAccessor headerAccessor = StompHeaderAccessor.create(StompCommand.DISCONNECT);
//        headerAccessor.setSessionId(sessionId);
//        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.DISCONNECT);
//        accessor.setSessionId(sessionId);
        /*Message<byte[]> message = MessageBuilder.createMessage(new byte[0], headerAccessor.getMessageHeaders());
        SessionDisconnectEvent event = new SessionDisconnectEvent(this, message, sessionId, CloseStatus.NORMAL);
        eventPublisher.publishEvent(event);

        StompHeaderAccessor headerAccessor = StompHeaderAccessor.create(StompCommand.DISCONNECT);
        headerAccessor.setSessionId(sessionId);*/
    }
/***************************************************************************************************/
}
