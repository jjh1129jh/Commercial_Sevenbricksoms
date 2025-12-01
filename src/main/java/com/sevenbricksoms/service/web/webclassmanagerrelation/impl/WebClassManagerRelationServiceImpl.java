package com.sevenbricksoms.service.web.webclassmanagerrelation.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.controller.web.webchatcontroller.WebChatController;
import com.sevenbricksoms.dao.web.webclassmanagerrelation.WebClassManagerRelationSqlMapDAO;
import com.sevenbricksoms.dao.web.webmanager.WebManagerSqlMapDAO;
import com.sevenbricksoms.service.web.webclassmanagerrelation.WebClassManagerRelationService;
import com.sevenbricksoms.util.ValidationCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@Service("WebClassManagerRelationService")
public class WebClassManagerRelationServiceImpl implements WebClassManagerRelationService{

	@Autowired
	private WebClassManagerRelationSqlMapDAO webClassManagerRelationSqlMapDAO;

	@Autowired
	private WebManagerSqlMapDAO webManagerSqlMapDAO;

    @Autowired
    private SimpMessagingTemplate template;

	private final ApplicationEventPublisher eventPublisher;

    public WebClassManagerRelationServiceImpl(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

	/**
	 * 수업 교실, 선생님 릴레이션 정보 리스트 조회 (List)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectListClassManagerRelation(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassManagerRelationServiceImpl selectListClassManagerRelation START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("managerType       : "+paramMap.get("managerType"));
		log.debug("sbManagerId       : "+paramMap.get("sbManagerId"));
		
		log.debug("selectParam       : "+paramMap.get("selectParam"));
		log.debug("keywordParam      : "+paramMap.get("keywordParam"));
		log.debug("sort              : "+paramMap.get("sort"));
		log.debug("dir               : "+paramMap.get("dir"));
		log.debug("start             : "+paramMap.get("start"));
		log.debug("limit             : "+paramMap.get("limit"));

		log.debug("searchStartDate   : "+paramMap.get("searchStartDate"));
		log.debug("searchEndDate     : "+paramMap.get("searchEndDate"));

		try{
			// 정렬 
			if(null==paramMap.get("dir")||("").equals(paramMap.get("dir"))){
				
			}else{
				String dir = String.valueOf(paramMap.get("dir"));
				if(("A").equals(dir)){
					paramMap.put("dir", "DESC");
				}else if(("B").equals(dir)){
					paramMap.put("dir", "ASC");
				}else {
					paramMap.put("dir", "DESC");
				}
			}
			
			List<Map<String, Object>> totalCountListMap = webClassManagerRelationSqlMapDAO.selectTotalClassManagerRelationCount(paramMap);
			List<Map<String, Object>> listMap = webClassManagerRelationSqlMapDAO.selectListClassManagerRelation(paramMap);

			map.put("msgCode", Constants.OK);
			map.put("success","true");
			map.put("totalCount",totalCountListMap.get(0).get("totalCount"));
			map.put("rows",listMap);
			
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassManagerRelationServiceImpl selectListClassManagerRelation END");
		return map;
	}

	/**
	 * 수업 교실, 선생님 릴레이션 정보 상세 조회 (one)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectClassManagerRelation(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassManagerRelationServiceImpl selectClassManagerRelation START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("managerType     : "+paramMap.get("managerType"));
		log.debug("sbManagerId     : "+paramMap.get("sbManagerId"));
		
		log.debug("chatClassManagerRelationId      : "+paramMap.get("chatClassManagerRelationId"));
		
		try{
			boolean check  = true;
			
			if(true == check){
				List<Map<String, Object>> listMap = webClassManagerRelationSqlMapDAO.selectClassManagerRelation(paramMap);
				int listMapSize = listMap.size();

				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("rows",listMap);
				
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassManagerRelationServiceImpl selectClassManagerRelation END");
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
	public HashMap<String, Object> selectClassManagerRelationEndYnCheck(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassManagerRelationServiceImpl selectClassManagerRelationEndYnCheck START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("managerType     : "+paramMap.get("managerType"));
		log.debug("sbManagerId     : "+paramMap.get("sbManagerId"));

		try{
			boolean check  = true;

			if(true == check){
				List<Map<String, Object>> listMap = webClassManagerRelationSqlMapDAO.selectClassManagerRelationEndYnCheck(paramMap);

				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("endYn",listMap.get(0).get("endYn"));
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebClassManagerRelationServiceImpl selectClassManagerRelationEndYnCheck END");
		return map;
	}

	/**
	 * 수업 교실, 선생님 릴레이션 정보 등록
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertClassManagerRelation(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebClassManagerRelationServiceImpl insertClassManagerRelation START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbManagerId      : "+paramMap.get("sbManagerId"));
		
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

			// 동일 사용자 로그아웃 (선생님은 같은 방에 다른 선생님이 있는 경우 다른 선생님 로그아웃)
			List<Map<String, Object>> checkListMap = webClassManagerRelationSqlMapDAO.selectClassManagerRelationClassCheck(paramMap);
			int checkListMapSize = checkListMap.size();

			if(0<checkListMapSize){
				String sbManagerId = String.valueOf(checkListMap.get(0).get("sbManagerId"));
				String chatSessionId = String.valueOf(checkListMap.get(0).get("chatSessionId"));
				String chatClassManagerRelationId = String.valueOf(checkListMap.get(0).get("chatClassManagerRelationId"));

				StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.DISCONNECT);
				accessor.setSessionId(chatSessionId);

				// 속성
				HashMap<String, Object> attributeMap = new HashMap<>();
				attributeMap.put("userId", sbManagerId);
				attributeMap.put("roomId", chatClassDetailId);
				attributeMap.put("type", "M");
				accessor.setSessionAttributes(attributeMap);

				Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
				SessionDisconnectEvent event = new SessionDisconnectEvent(this, message, chatSessionId, CloseStatus.NORMAL);

				eventPublisher.publishEvent(event);


				map.put("disconnectChatSessionId", chatSessionId);
				map.put("disconnectChatClassManagerRelationId", chatClassManagerRelationId);

				log.debug("disconnect chatSessionId : "+chatSessionId);
				log.debug("disconnect chatClassManagerRelationId : "+chatClassManagerRelationId);

				WebChatController.ChatMessage chatMessage2 = new WebChatController.ChatMessage();
				chatMessage2.roomId = chatClassDetailId;
				chatMessage2.chatSessionId = chatSessionId;
				chatMessage2.disconnectSessionId = chatSessionId;
				chatMessage2.disconnectRelationId = chatClassManagerRelationId;
				chatMessage2.msgType = "DISCONNECT";
				chatMessage2.chatType = "ONE";

				template.convertAndSend("/topic/rooms/"+chatClassDetailId, chatMessage2);
			}

			if(true == check){
				String chatClassManagerRelationId = ("CMR").concat(String.valueOf(System.currentTimeMillis()));
				paramMap.put("tId",tId);
				paramMap.put("tDate",tDate);
				paramMap.put("chatClassManagerRelationId",chatClassManagerRelationId);
				paramMap.put("sbManagerId", paramMap.get("sbManagerId"));
				webClassManagerRelationSqlMapDAO.insertClassManagerRelation(paramMap);
				log.debug("chatClassManagerRelationId :"+paramMap.get("id"));
				paramMap.put("chatClassManagerRelationId", paramMap.get("id"));
				map.put("chatClassManagerRelationId", paramMap.get("chatClassManagerRelationId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "등록되었습니다.");
				map.put("tId", paramMap.get("tId"));



				HashMap<String, Object> selectMap = new HashMap<String, Object>();
				selectMap.put("sbManagerId", paramMap.get("sbManagerId"));

				List<Map<String, Object>> managerListMap = webManagerSqlMapDAO.selectManager(selectMap);
				int managerListMapSize = managerListMap.size();

				if(0<managerListMapSize){
					map.put("sbManagerId", managerListMap.get(0).get("sbManagerId"));
					map.put("managerName", managerListMap.get(0).get("name"));
					map.put("type", managerListMap.get(0).get("type"));
					map.put("enterDate", managerListMap.get(0).get("writeDate"));
				}
			}

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassManagerRelationServiceImpl insertClassManagerRelation END");
		return map;
	}

	/**
	 * 수업 교실, 선생님 릴레이션 정보 수정
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateClassManagerRelation(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebClassManagerRelationServiceImpl updateClassManagerRelation START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("sbManagerId         : "+paramMap.get("sbManagerId"));
		log.debug("chatClassDetailId   : "+paramMap.get("chatClassDetailId"));
		log.debug("chatSessionId       : "+paramMap.get("chatSessionId"));

		try{
			boolean check  = true;

			String chatClassDetailId  = String.valueOf(paramMap.get("chatClassDetailId"));
			String sbManagerId        = String.valueOf(paramMap.get("sbManagerId"));
			String chatSessionId        = String.valueOf(paramMap.get("chatSessionId"));

			if(true != ValidationCheckUtil.emptyCheck(chatClassDetailId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","수업 교실 상세 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(sbManagerId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","선생님 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(chatSessionId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","채팅 소켓 세션 식별자 정보가 없습니다.");
			}

			if(true == check){
				webClassManagerRelationSqlMapDAO.updateClassManagerRelation(paramMap);
				map.put("chatClassManagerRelationId", paramMap.get("chatClassManagerRelationId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassManagerRelationServiceImpl updateClassManagerRelation END");
		return map;
	}

	/**
	 * 입실중인 선생님 로그아웃
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateClassManagerRelationLogout(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebClassManagerRelationServiceImpl updateClassManagerRelationLogout START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		try{
			boolean check  = true;

			// 동일 사용자 로그아웃 (선생님은 같은 방에 다른 선생님이 있는 경우 다른 선생님 로그아웃)
			List<Map<String, Object>> checkListMap = webClassManagerRelationSqlMapDAO.selectClassManagerRelationClassCheck(paramMap);
			int checkListMapSize = checkListMap.size();

			if(0<checkListMapSize){
				String sbManagerId = String.valueOf(checkListMap.get(0).get("sbManagerId"));
				String chatClassDetailId = String.valueOf(checkListMap.get(0).get("chatClassDetailId"));
				String chatSessionId = String.valueOf(checkListMap.get(0).get("chatSessionId"));
				String chatClassManagerRelationId = String.valueOf(checkListMap.get(0).get("chatClassManagerRelationId"));

				StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.DISCONNECT);
				accessor.setSessionId(chatSessionId);

				// 속성
				HashMap<String, Object> attributeMap = new HashMap<>();
				attributeMap.put("userId", sbManagerId);
				attributeMap.put("roomId", chatClassDetailId);
				attributeMap.put("type", "M");
				accessor.setSessionAttributes(attributeMap);

				Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
				SessionDisconnectEvent event = new SessionDisconnectEvent(this, message, chatSessionId, CloseStatus.NORMAL);

				eventPublisher.publishEvent(event);


				map.put("disconnectChatSessionId", chatSessionId);
				map.put("disconnectChatClassManagerRelationId", chatClassManagerRelationId);

				log.debug("disconnect chatSessionId : "+chatSessionId);
				log.debug("disconnect chatClassManagerRelationId : "+chatClassManagerRelationId);

				WebChatController.ChatMessage chatMessage2 = new WebChatController.ChatMessage();
				chatMessage2.roomId = chatClassDetailId;
				chatMessage2.chatSessionId = chatSessionId;
				chatMessage2.disconnectSessionId = chatSessionId;
				chatMessage2.disconnectRelationId = chatClassManagerRelationId;
				chatMessage2.msgType = "DISCONNECT";
				chatMessage2.chatType = "ONE";

				template.convertAndSend("/topic/rooms/"+chatClassDetailId, chatMessage2);
			}

            map.put("msgCode", Constants.OK);

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebClassManagerRelationServiceImpl updateClassManagerRelationLogout END");
		return map;
	}

	/**
	 * 수업 교실, 선생님 릴레이션 정보 sessionId 수정
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateClassManagerRelationSessionId(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebClassManagerRelationServiceImpl updateClassManagerRelationSessionId START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbManagerId                 : "+paramMap.get("sbManagerId"));
		log.debug("chatSessionId               : "+paramMap.get("chatSessionId"));
		log.debug("chatClassManagerRelationId  : "+paramMap.get("chatClassManagerRelationId"));
		log.debug("wsUrl                       : "+paramMap.get("wsUrl"));

		try{
			boolean check  = true;

			String sbManagerId                 = String.valueOf(paramMap.get("sbManagerId"));
			String chatSessionId               = String.valueOf(paramMap.get("chatSessionId"));
			String chatClassManagerRelationId  = String.valueOf(paramMap.get("chatClassManagerRelationId"));
			String wsUrl                       = String.valueOf(paramMap.get("wsUrl"));

			if(true != ValidationCheckUtil.emptyCheck(sbManagerId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","선생님 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(chatSessionId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","채팅 소켓 세션 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(chatClassManagerRelationId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","수업 교실, 선생님 릴레이션 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(wsUrl)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","웹 소켓 url 정보가 없습니다.");
			}

			if(true == check){
				paramMap.put("modId", paramMap.get("sbManagerId"));
				webClassManagerRelationSqlMapDAO.updateClassManagerRelationSessionId(paramMap);
				map.put("chatClassManagerRelationId", paramMap.get("chatClassManagerRelationId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebClassManagerRelationServiceImpl updateClassManagerRelationSessionId END");
		return map;
	}
}
