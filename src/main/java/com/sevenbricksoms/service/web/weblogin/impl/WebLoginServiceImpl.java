package com.sevenbricksoms.service.web.weblogin.impl;

import com.popbill.api.KakaoService;
import com.popbill.api.PopbillException;
import com.popbill.api.kakao.KakaoButton;
import com.popbill.api.kakao.KakaoReceiver;
import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.controller.web.webchatcontroller.WebChatController;
import com.sevenbricksoms.dao.web.webclassmanagerrelation.WebClassManagerRelationSqlMapDAO;
import com.sevenbricksoms.dao.web.webclassuserrelation.WebClassUserRelationSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakao.WebKakaoSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakaotemplate.WebKakaoTemplateSqlMapDAO;
import com.sevenbricksoms.dao.web.weblogin.WebLoginSqlMapDAO;
import com.sevenbricksoms.dao.web.webtokenhist.WebTokenHistSqlMapDAO;
import com.sevenbricksoms.dao.web.webuser.WebUserSqlMapDAO;
import com.sevenbricksoms.service.web.weblogin.WebLoginService;
import com.sevenbricksoms.util.SecurityUtil;
import com.sevenbricksoms.util.TemporaryPasswordUtil;
import com.sevenbricksoms.util.ValidationCheckUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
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

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service("WebLoginService")
public class WebLoginServiceImpl implements WebLoginService {

	@Value("${JWT_SECRET_KEY}")
	String JWT_SECRET_KEY;

	@Autowired
	private WebLoginSqlMapDAO webLoginSqlMapDAO;

	@Autowired
	private WebTokenHistSqlMapDAO webTokenHistSqlMapDAO;

	@Autowired
	private WebUserSqlMapDAO webUserSqlMapDAO;

    @Autowired
    private SimpMessagingTemplate template;

	@Autowired
	private WebClassUserRelationSqlMapDAO webClassUserRelationSqlMapDAO;

	@Autowired
	private WebClassManagerRelationSqlMapDAO webClassManagerRelationSqlMapDAO;

	private final ApplicationEventPublisher eventPublisher;

    public WebLoginServiceImpl(ApplicationEventPublisher eventPublisher) {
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
	 * OMS 로그인
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> userTokenLogin(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebLoginServiceImpl userTokenLogin START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("loginId       :"+paramMap.get("loginId"));
		log.debug("password      :"+paramMap.get("password"));
		log.debug("cookieValue   :"+paramMap.get("cookieValue"));

		try{
			boolean check  = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String loginId     = String.valueOf(paramMap.get("loginId"));
			String password    = String.valueOf(paramMap.get("password"));
			String cookieValue = String.valueOf(paramMap.get("cookieValue"));

			if(true != ValidationCheckUtil.emptyCheck(loginId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc", "아이디 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(password)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc", "비밀번호 정보가 없습니다.");
			}

			if(true == check){
				try {
					paramMap.put("password", SecurityUtil.encryptSHA256((String) paramMap.get("password")));
				} catch (Exception e) {
					throw new Exception(e.getMessage());
				}

				List<Map<String, Object>> listMap = webLoginSqlMapDAO.userLogin(paramMap);
				int listMapSize = listMap.size();
				if(null==listMap || 0==listMapSize){
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc", "로그인 계정정보 올바르지 않습니다.");
				}else if(1<listMapSize){
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc", "중복된 사용자가 있습니다. 관리자에게 문의하시기 바랍니다.");
				}else{
					String omsYn = String.valueOf(listMap.get(0).get("omsYn"));

					if(("Y").equals(omsYn)){
						String sbUserId          = String.valueOf(listMap.get(0).get("sbUserId"));
						String sbCompanyId       = String.valueOf(listMap.get(0).get("sbCompanyId"));
						String loginId2          = String.valueOf(listMap.get(0).get("loginId"));
						String userName          = String.valueOf(listMap.get(0).get("userName"));
						String sbLinkServiceId       = String.valueOf(listMap.get(0).get("sbLinkServiceId"));
						int day = Integer.parseInt(String.valueOf(listMap.get(0).get("day")));

						map.put("msgCode", Constants.OK);
						map.put("sbUserId", sbUserId);
						map.put("sbCompanyId", sbCompanyId);
						map.put("loginId", loginId2);
						map.put("userName", userName);
						map.put("sbLinkServiceId", sbLinkServiceId);
						map.put("firstLoginYn", listMap.get(0).get("firstLoginYn"));
						map.put("userType", listMap.get(0).get("userType"));
						map.put("isNewUser", listMap.get(0).get("isNewUser")); // 신규 유저 (7일)

						paramMap.put("sbUserId", sbUserId);
						paramMap.put("modId", sbUserId);
						// 최근 로그인 날짜 저장
						webLoginSqlMapDAO.updateLastLoginDateUser(paramMap);


						// JWT 토큰 생성
						String token = createJwtToken(String.valueOf(listMap.get(0).get("sbUserId")));

						if(true == ValidationCheckUtil.emptyCheck(token)){

							String sbTokenHistId = ("TH").concat(String.valueOf(System.currentTimeMillis()));
							paramMap.put("sbTokenHistId", sbTokenHistId);
							paramMap.put("sbCompanyId", listMap.get(0).get("sbCompanyId"));
							paramMap.put("sbUserId", listMap.get(0).get("sbUserId"));
							paramMap.put("token", token);
							paramMap.put("regId", listMap.get(0).get("sbUserId"));
							paramMap.put("modId", listMap.get(0).get("sbUserId"));
							paramMap.put("tId", tId);
							paramMap.put("tDate", tDate);


							log.debug("sbTokenHistId : "+paramMap.get("sbTokenHistId"));
							log.debug("sbCompanyId   : "+paramMap.get("sbCompanyId"));
							log.debug("sbUserId      : "+paramMap.get("sbUserId"));
							log.debug("token         : "+paramMap.get("token"));
							log.debug("regId         : "+paramMap.get("regId"));
							log.debug("modId         : "+paramMap.get("modId"));
							log.debug("tId           : "+paramMap.get("tId"));
							log.debug("tDate         : "+paramMap.get("tDate"));


							// 토큰 이력 등록
							webTokenHistSqlMapDAO.insertTokenHist2(paramMap);

							map.put("msgCode", Constants.OK);
							map.put("token", token);
						}else{
							map.put("msgCode", Constants.OK);
							map.put("msgDesc", "토큰이 생성되지 않았습니다. 관리자에게 문의해주시기 바랍니다.");
						}
					}else{
						map.put("msgCode", Constants.FAIL);
						map.put("msgDesc", "화상 프로그램을 사용할 수 없는 사용자입니다.");
					}
				}
			}

			List<Map<String, Object>> checkListMap = webClassUserRelationSqlMapDAO.selectClassUserRelationCheck(paramMap);
			int checkListMapSize = checkListMap.size();

			if(0<checkListMapSize){
				String sbUserId = String.valueOf(checkListMap.get(0).get("sbUserId"));
				String chatClassDetailId = String.valueOf(checkListMap.get(0).get("chatClassDetailId"));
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
				log.debug("disconnect chatClassUserRelationId : "+chatSessionId);


				WebChatController.ChatMessage chatMessage2 = new WebChatController.ChatMessage();
				chatMessage2.roomId = chatClassDetailId;
				chatMessage2.chatSessionId = chatSessionId;
				chatMessage2.disconnectSessionId = chatSessionId;
				chatMessage2.disconnectRelationId = chatClassUserRelationId;
				chatMessage2.msgType = "DISCONNECT";
				chatMessage2.chatType = "ONE";

				template.convertAndSend("/topic/rooms/"+chatClassDetailId, chatMessage2);
			}

			// 쿠키 - BASE64
			if(true == check && true != ValidationCheckUtil.emptyCheck(cookieValue)){
				String sbUserId = String.valueOf(paramMap.get("sbUserId"));
				String currentTime = String.valueOf(System.currentTimeMillis());

				String deviceId = sbUserId.concat("_").concat(currentTime);

				paramMap.put("deviceId", deviceId);
				map.put("deviceId", deviceId);
			}

		}catch(Exception e){
			throw new Exception(e.getMessage());
		}

		log.debug("WebLoginServiceImpl tokenLogin2 END");
		return map;
	}

	/**
	 * OMS 로그인
	 *
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> managerTokenLogin(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebLoginServiceImpl managerTokenLogin START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("loginId    :"+paramMap.get("loginId"));
		log.debug("password   :"+paramMap.get("password"));

		try{
			boolean check  = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String loginId  = String.valueOf(paramMap.get("loginId"));
			String password = String.valueOf(paramMap.get("password"));

			if(true != ValidationCheckUtil.emptyCheck(loginId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc", "아이디 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(password)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc", "비밀번호 정보가 없습니다.");
			}

			if(true == check){
				try {
					paramMap.put("password", SecurityUtil.encryptSHA256((String) paramMap.get("password")));
				} catch (Exception e) {
					throw new Exception(e.getMessage());
				}

				List<Map<String, Object>> listMap = webLoginSqlMapDAO.managerLogin(paramMap);
				int listMapSize = listMap.size();
				if(null==listMap || 0==listMapSize){
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc", "로그인 계정정보 올바르지 않습니다.");
				}else if(1<listMapSize){
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc", "중복된 사용자가 있습니다. 관리자에게 문의하시기 바랍니다.");
				}else{
					String omsYn = String.valueOf(listMap.get(0).get("omsYn"));

					if(("Y").equals(omsYn)){
						String sbManagerId       = String.valueOf(listMap.get(0).get("sbManagerId"));
						String sbCompanyId       = String.valueOf(listMap.get(0).get("sbCompanyId"));
						String loginId2          = String.valueOf(listMap.get(0).get("loginId"));
						String managerName       = String.valueOf(listMap.get(0).get("name"));
						String sbLinkServiceId   = String.valueOf(listMap.get(0).get("sbLinkServiceId"));

						map.put("msgCode", Constants.OK);
						map.put("sbManagerId", sbManagerId);
						map.put("sbCompanyId", sbCompanyId);
						map.put("loginId", loginId2);
						map.put("managerName", managerName);
						map.put("sbLinkServiceId", sbLinkServiceId);

						paramMap.put("sbManagerId", sbManagerId);
						paramMap.put("modId", sbManagerId);
						// 최근 로그인 날짜 저장
						webLoginSqlMapDAO.updateLastLoginDateManager(paramMap);

						// JWT 토큰 생성
						String token = createJwtToken(String.valueOf(listMap.get(0).get("sbManagerId")));

						if(true == ValidationCheckUtil.emptyCheck(token)){

							String sbTokenHistId = ("TH").concat(String.valueOf(System.currentTimeMillis()));
							paramMap.put("sbTokenHistId", sbTokenHistId);
							paramMap.put("sbCompanyId", listMap.get(0).get("sbCompanyId"));
							paramMap.put("sbManagerId", listMap.get(0).get("sbManagerId"));
							paramMap.put("token", token);
							paramMap.put("regId", listMap.get(0).get("sbManagerId"));
							paramMap.put("modId", listMap.get(0).get("sbManagerId"));
							paramMap.put("tId", tId);
							paramMap.put("tDate", tDate);


							log.debug("sbTokenHistId : "+paramMap.get("sbTokenHistId"));
							log.debug("sbCompanyId   : "+paramMap.get("sbCompanyId"));
							log.debug("sbManagerId   : "+paramMap.get("sbManagerId"));
							log.debug("token         : "+paramMap.get("token"));
							log.debug("regId         : "+paramMap.get("regId"));
							log.debug("modId         : "+paramMap.get("modId"));
							log.debug("tId           : "+paramMap.get("tId"));
							log.debug("tDate         : "+paramMap.get("tDate"));


							// 토큰 이력 등록
							webTokenHistSqlMapDAO.insertTokenHist2(paramMap);

							map.put("msgCode", Constants.OK);
							map.put("token", token);
						}else{
							map.put("msgCode", Constants.OK);
							map.put("msgDesc", "토큰이 생성되지 않았습니다. 관리자에게 문의해주시기 바랍니다.");
						}
					}else{
						map.put("msgCode", Constants.FAIL);
						map.put("msgDesc", "화상 프로그램을 사용할 수 없는 사용자입니다.");
					}
				}
			}

			/*// 동일 사용자 로그아웃 (선생님은 같은 방에 다른 선생님이 있는 경우 다른 선생님 로그아웃)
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
			}*/

		}catch(Exception e){
			throw new Exception(e.getMessage());
		}

		log.debug("WebLoginServiceImpl managerTokenLogin END");
		return map;
	}

	/**
	 * 아이디 찾기
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> selectLoginId(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebLoginServiceImpl selectLoginId START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("parentName        : "+paramMap.get("parentName"));
		log.debug("parentPhoneNumber : "+paramMap.get("parentPhoneNumber"));

		try{
			boolean check  = true;

			String parentName        = String.valueOf(paramMap.get("parentName"));
			String parentPhoneNumber = String.valueOf(paramMap.get("parentPhoneNumber"));

			if(true != ValidationCheckUtil.emptyCheck(parentName)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학부모 성함 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(parentPhoneNumber)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","휴대폰 번호 정보가 없습니다.");
			}

			if(true == check){

				List<Map<String, Object>> listMap = webLoginSqlMapDAO.selectLoginId(paramMap);

				if(listMap.size() > 0){

					List<Map<String, Object>> listMap2 = new ArrayList<Map<String, Object>>();

					for(int i=0; i<listMap.size(); i++){

						// 마스킹 처리
						int maskingLength = 2;
						String maskingStr = "*";
						StringBuilder masking = new StringBuilder();
						for(int j=0; j<maskingLength; j++){
							masking.append(maskingStr);
						}
						// * 반복 다른 방법 : repeat => 자바 11 이상
						// maskingStr.repeat(maskingLength);

						String loginId = String.valueOf(listMap.get(i).get("loginId"));
						String[] loginIdArr = loginId.split("@");
						String tempLoginId = loginIdArr[0];
						String maskingLoginId = tempLoginId.substring(0, tempLoginId.length()-maskingLength).concat(String.valueOf(masking)).concat("@").concat(loginIdArr[1]);

						HashMap<String, Object> tempMap = new HashMap<String, Object>();
						tempMap.put("loginId", maskingLoginId);
						tempMap.put("joinDate", listMap.get(i).get("joinDate"));

						listMap2.add(tempMap);
					}

					map.put("msgCode", Constants.OK);
					map.put("rows", listMap2);
				}else{
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","사용자 정보가 없습니다.");
				}
			}

		}catch(Exception e){
			throw new Exception(e.getMessage());
		}

		log.debug("WebLoginServiceImpl selectLoginId END");
		return map;
	}

	/**
	 * 비밀번호 찾기
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> selectPassword(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebLoginServiceImpl selectPassword START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("userName : "+paramMap.get("userName"));
		log.debug("loginId  : "+paramMap.get("loginId"));

		try{
			boolean check  = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String sbUserId = "";
			String tempPassword = "";
			String userName = String.valueOf(paramMap.get("userName"));
			String loginId  = String.valueOf(paramMap.get("loginId"));
			String receiverNumber = "";

			if(true != ValidationCheckUtil.emptyCheck(userName)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","이름 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(loginId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","아이디 정보가 없습니다.");
			}

			if(true == check){

				List<Map<String, Object>> listMap = webLoginSqlMapDAO.selectPassword(paramMap);

				if(listMap.size()>0){

					HashMap<String, Object> updateMap = new HashMap<String, Object>();
					sbUserId = String.valueOf(listMap.get(0).get("sbUserId"));
					loginId = String.valueOf(listMap.get(0).get("loginId"));
					receiverNumber = String.valueOf(listMap.get(0).get("parentPhoneNumber"));

					// 임시 비밀번호 생성
//					tempPassword = TemporaryPasswordUtil.executeGenerate();
					tempPassword = String.valueOf((int) (Math.random() * (999999 - 100000 + 1)) + 100000);  // 랜덤 숫자 6자리
					log.debug("tempPassword : "+tempPassword);
					paramMap.put("password", SecurityUtil.encryptSHA256(tempPassword));

					updateMap.put("sbUserId", sbUserId);
					updateMap.put("password",SecurityUtil.encryptSHA256(tempPassword));
					updateMap.put("loginId", paramMap.get("loginId"));
					updateMap.put("modId", "SYSTEM");

					webUserSqlMapDAO.updateUserTempPassword(updateMap);

					map.put("loginId", loginId);

                    String maskingReceiverNumber = receiverNumber;

                    // 마스킹 처리 로직 추가
                    if (maskingReceiverNumber != null && !maskingReceiverNumber.isEmpty()) {
                        // 하이픈 제거 후 숫자만 추출
                        String cleanNumber = maskingReceiverNumber.replaceAll("-", "");

                        if (cleanNumber.length() == 11) {
                            // 010-1234-5678 -> 010-****-5678
                            maskingReceiverNumber = cleanNumber.substring(0, 3) + "-****-" + cleanNumber.substring(7);
                        } else if (cleanNumber.length() == 10) {
                            // 010-123-4567 -> 010-***-4567
                            maskingReceiverNumber = cleanNumber.substring(0, 3) + "-***-" + cleanNumber.substring(6);
                        }
                    }
					map.put("receiverNumber", maskingReceiverNumber);

				}else{
					check = false;
					map.put("msgCode", Constants.FAIL);
					map.put("msgDesc","사용자 정보가 없습니다.");
				}
			}


			// 메시지 전송
			if(true == check){
				// 템플릿 조회
				String templateCode = "024100000011";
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
				kakaoInsertParamMap.put("kakaoType", "IN");
				kakaoInsertParamMap.put("chatKakaoId", ("K").concat(String.valueOf(System.currentTimeMillis())));

				// 알림톡 내용
				String content = kakaoContent;
				content = content.replace("#{비밀번호}", tempPassword);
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

				map.put("msgCode", Constants.OK);
				map.put("msgDesc","임시 비밀번호를 전송했습니다.");
			}

		}catch(Exception e){
			throw new Exception(e.getMessage());
		}

		log.debug("WebLoginServiceImpl selectPassword END");
		return map;
	}


	// JWT 토큰 생성
	public String createJwtToken(String audience){
		SecretKey secretKey = Keys.hmacShaKeyFor(JWT_SECRET_KEY.getBytes(StandardCharsets.UTF_8));

		String token = "";

		try {
			token = Jwts.builder()
//					.setIssuer("")            // 토큰 발급자
//					.setSubject("test")      // 토큰 제목
					.setAudience(audience)      // 토큰 대상자
					.setExpiration(new Date(System.currentTimeMillis() + 86400000)) // 토큰의 만료시간 (24 hour)
//	                .setExpiration(new Date(System.currentTimeMillis() + 3600000)) // 토큰의 만료시간 (1 hour)
					.setNotBefore(new Date()) // 토큰의 활성 날짜
					.setIssuedAt(new Date())  // 토큰이 발급된 시간
//					.setId("") // JWT 고유 식별자
					.signWith(secretKey, SignatureAlgorithm.HS256)
					.compact();
		}catch (Exception e){
			token = "";
		}

		log.debug("token : "+token);

		return token;
	}
}
