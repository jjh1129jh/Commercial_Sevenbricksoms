package com.sevenbricksoms.service.web.webrtcapiutil.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.*;
import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webapilog.WebApiLogSqlMapDAO;
import com.sevenbricksoms.service.web.webrtcapiutil.WebRTCApiUtilService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@Service("webRTCApiUtilService")
public class WebRTCApiUtilServiceImpl implements WebRTCApiUtilService {

	@Value("${WEBRTC_API_URL}")
	String WEBRTC_API_URL;

	@Autowired
	private WebApiLogSqlMapDAO webApiLogSqlMapDAO;

	/**
	 * 방 리스트 조회
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> selectListRoom(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebRTCApiUtilServiceImpl selectListRoom START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("roomId      : "+paramMap.get("roomId"));
		log.debug("sbUserId    : "+paramMap.get("sbUserId"));
		log.debug("sbManagerId : "+paramMap.get("sbManagerId"));
//		log.debug("userId      : "+paramMap.get("userId"));

		try{
			boolean check  = true;

			String roomId     = String.valueOf(paramMap.get("roomId"));
			String userId     = String.valueOf(paramMap.get("userId"));

			// api log 등록
			if(true == check){
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("regId", "SYSTEM");
				insertMap.put("chatApiLogId", ("AL").concat(String.valueOf(System.currentTimeMillis())));
				insertMap.put("sbUserId", paramMap.get("sbUserId"));
				insertMap.put("sbManagerId", paramMap.get("sbManagerId"));
				insertMap.put("chatClassDetailId", paramMap.get("roomId"));
				insertMap.put("func", "selectListRoom");
				webApiLogSqlMapDAO.insertApiLog(insertMap);
			}

			if(true == check){
				// 방 리스트 조회
				HashMap<String, Object> selectListRoomMap = webRTCApiConnection(roomId, userId, "GET", "selectListRoom");
				List<Map<String, Object>> dataListMap2 = (List<Map<String, Object>>) selectListRoomMap.get("data");
				log.debug("dataListMap2   : "+dataListMap2);

				map.put("msgCode", Constants.OK);
				map.put("rows", dataListMap2);
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebRTCApiUtilServiceImpl selectListRoom END");
		return map;
	}

	/**
	 * 송출 사용자 리스트 조회
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> selectListBroadcastsUser(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebRTCApiUtilServiceImpl selectListBroadcastsUser START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("roomId      : "+paramMap.get("roomId"));
		log.debug("sbUserId    : "+paramMap.get("sbUserId"));
		log.debug("sbManagerId : "+paramMap.get("sbManagerId"));
//		log.debug("userId      : "+paramMap.get("userId"));

		try{
			boolean check  = true;

			String roomId     = String.valueOf(paramMap.get("roomId"));
			String userId     = String.valueOf(paramMap.get("userId"));

			// api log 등록
			if(true == check){
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("regId", "SYSTEM");
				insertMap.put("chatApiLogId", ("AL").concat(String.valueOf(System.currentTimeMillis())));
				insertMap.put("sbUserId", paramMap.get("sbUserId"));
				insertMap.put("sbManagerId", paramMap.get("sbManagerId"));
				insertMap.put("chatClassDetailId", paramMap.get("roomId"));
				insertMap.put("func", "selectListBroadcastsUser");
				webApiLogSqlMapDAO.insertApiLog(insertMap);
			}

			if(true == check){
				// 송출 사용자 리스트 조회
				HashMap<String, Object> selectListBroadcastsUserMap = webRTCApiConnection(roomId, userId, "GET", "selectListBroadcastsUser");
				List<Map<String, Object>> dataListMap2 = (List<Map<String, Object>>) selectListBroadcastsUserMap.get("data");
				log.debug("dataListMap2   : "+dataListMap2);

				map.put("msgCode", Constants.OK);
				map.put("rows", dataListMap2);
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebRTCApiUtilServiceImpl selectListBroadcastsUser END");
		return map;
	}

	/**
	 * 방 리스트 & 송출 사용자 리스트 조회
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> selectListRoomBroadcastsUser(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebRTCApiUtilServiceImpl selectListRoomBroadcastsUser START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("roomId      : "+paramMap.get("roomId"));
		log.debug("sbUserId    : "+paramMap.get("sbUserId"));
		log.debug("sbManagerId : "+paramMap.get("sbManagerId"));
//		log.debug("userId      : "+paramMap.get("userId"));

		try{
			boolean check  = true;

			String roomId     = String.valueOf(paramMap.get("roomId"));
			String userId     = String.valueOf(paramMap.get("userId"));

			// api log 등록
			if(true == check){
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("regId", "SYSTEM");
				insertMap.put("chatApiLogId", ("AL").concat(String.valueOf(System.currentTimeMillis())));
				insertMap.put("sbUserId", paramMap.get("sbUserId"));
				insertMap.put("sbManagerId", paramMap.get("sbManagerId"));
				insertMap.put("chatClassDetailId", paramMap.get("roomId"));
				insertMap.put("func", "selectListRoomBroadcastsUser");
				webApiLogSqlMapDAO.insertApiLog(insertMap);
			}

			if(true == check){
				// 방 리스트 조회
				HashMap<String, Object> selectListRoomMap = webRTCApiConnection(roomId, userId, "GET", "selectListRoom");
				List<Map<String, Object>> dataListMap2 = (List<Map<String, Object>>) selectListRoomMap.get("data");
				log.debug("dataListMap2   : "+dataListMap2);

				// 송출 사용자 리스트 조회
				HashMap<String, Object> selectListBroadcastsUserMap = webRTCApiConnection(roomId, userId, "GET", "selectListBroadcastsUser");
				List<Map<String, Object>> dataListMap3 = (List<Map<String, Object>>) selectListBroadcastsUserMap.get("data");
				log.debug("dataListMap3   : "+dataListMap3);

				map.put("msgCode", Constants.OK);
				map.put("rows", dataListMap2);
				map.put("rows2", dataListMap3);
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebRTCApiUtilServiceImpl selectListRoomBroadcastsUser END");
		return map;
	}

	/**
	 * 방 인원 삭제
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> deleteRoomUser(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebRTCApiUtilServiceImpl deleteRoomUser START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("roomId      : "+paramMap.get("roomId"));
		log.debug("userId      : "+paramMap.get("userId"));

		try{
			boolean check  = true;

			String roomId     = String.valueOf(paramMap.get("roomId"));
			String userId     = String.valueOf(paramMap.get("userId"));

			if(true == check){
				// 방 인원 삭제
				HashMap<String, Object> deleteRoomUserMap = webRTCApiConnection(roomId, userId, "PUT", "deleteRoomUser");
				// 방 인원 삭제 (화면 공유) : 한 번 더 호출해서 무조건 삭제 (msgCode, success 체크 필요 없음)
				HashMap<String, Object> deleteRoomUserMap2 = webRTCApiConnection(roomId, userId.concat("_screen"), "PUT", "deleteRoomUser");
				List<Map<String, Object>> dataListMap1 = (List<Map<String, Object>>) deleteRoomUserMap.get("data");
				log.debug("dataListMap1   : "+dataListMap1);


				// 방 리스트 조회
				HashMap<String, Object> selectListRoomMap = webRTCApiConnection(roomId, userId, "GET", "selectListRoom");
				List<Map<String, Object>> dataListMap2 = (List<Map<String, Object>>) selectListRoomMap.get("data");
				log.debug("dataListMap2   : "+dataListMap2);


				// 방 인원 조회
				if(0<dataListMap2.size()){
					List<String> roomStreamList = (List<String>) dataListMap2.get(0).get("roomStreamList");
					log.debug("roomStreamList : "+roomStreamList);
					int roomStreamListSize = roomStreamList.size();

					if(0==roomStreamListSize){
						// 방 인원이 없다면 방 삭제
						HashMap<String, Object> deleteRoomMap = webRTCApiConnection(roomId, userId, "DELETE", "deleteRoom");
						List<Map<String, Object>> dataListMap3 = (List<Map<String, Object>>) deleteRoomUserMap.get("data");
						log.debug("dataListMap3   : "+dataListMap3);
					}
				}

				map.put("msgCode", Constants.OK);
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebRTCApiUtilServiceImpl deleteRoomUser END");
		return map;
	}

	/**
	 * 송출 사용자 제거
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> deleteBroadcastsUser(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebRTCApiUtilServiceImpl deleteBroadcastsUser START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("roomId      : "+paramMap.get("roomId"));
		log.debug("userId      : "+paramMap.get("userId"));

		try{
			boolean check  = true;

			String roomId     = String.valueOf(paramMap.get("roomId"));
			String userId     = String.valueOf(paramMap.get("userId"));

			if(true == check){
				// 방 인원 삭제
				HashMap<String, Object> deleteBroadcastsUserMap = webRTCApiConnection(roomId, userId, "DELETE", "deleteBroadcastsUser");

				map.put("msgCode", Constants.OK);
				map.put("rows", deleteBroadcastsUserMap);
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebRTCApiUtilServiceImpl deleteBroadcastsUser END");
		return map;
	}



	public HashMap<String, Object> webRTCApiConnection(String roomId, String userId, String requestMethod, String funcName){

		log.debug("webRTCApiConnection START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		try {
			log.debug("roomId        : "+roomId);
			log.debug("userId        : "+userId);
			log.debug("requestMethod : "+requestMethod);
			log.debug("funcName      : "+funcName);

			String baseUrl = WEBRTC_API_URL;
				
			if(("selectListRoom").equals(funcName)){
				baseUrl = baseUrl.concat("conference/").concat("list/0/10");
			}else if(("selectListBroadcastsUser").equals(funcName)){
				baseUrl = baseUrl.concat("broadcasts/").concat("list/0/100");
			}else if(("deleteRoomUser").equals(funcName)){
				baseUrl = baseUrl.concat("conference/").concat(roomId).concat("/delete/").concat(userId);
			}else if(("deleteRoom").equals(funcName)){
				baseUrl = baseUrl.concat("conference/").concat(roomId);
			}else if(("deleteBroadcastsUser").equals(funcName)){
				baseUrl = baseUrl.concat("broadcasts/").concat(userId);
			}
			List<Map<String, Object>> listMap = new ArrayList<Map<String,Object>>();

			URL url = new URL(baseUrl);
			log.debug("URL : "+url);

			HttpsURLConnection conn = (HttpsURLConnection)url.openConnection();

			// header 설정
			conn.setRequestMethod(requestMethod);

			BufferedReader rd = null;
			StringBuffer docJson = new StringBuffer();

			int status = conn.getResponseCode();
			if(200 == status){
				rd = new BufferedReader(new InputStreamReader(conn.getInputStream(),"UTF-8"));

				String line;

				while((line=rd.readLine())!=null){
					docJson.append(line);
				}

				Gson gsonParser = new GsonBuilder().setPrettyPrinting().create();
				JsonObject itemData = gsonParser.fromJson(String.valueOf(docJson), JsonObject.class);

				ObjectMapper mapper = new ObjectMapper();
				mapper.enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);  // list deserialization 기능 활성화

				JsonElement data = itemData.get("data");

				if(("selectListRoom").equals(funcName)){
					// 방 리스트 조회
					// 방 정보 리스트 반환
					JsonArray dataArray = data.getAsJsonArray();
					for(int i=0; i<dataArray.size(); i++){
						String tempRoomId = dataArray.get(i).getAsJsonObject().get("roomId").getAsString();
						if(roomId.equals(tempRoomId)){
							// roomId가 같을 때 반환
							listMap = mapper.readValue(String.valueOf(dataArray.get(i)), new TypeReference<List<Map<String, Object>>>(){});
							break;
						}
					}

				}else if(("selectListBroadcastsUser").equals(funcName)){
					// 송출 사용자 리스트 조회
					// 송출 사용자 정보 리스트 반환
					JsonArray dataArray = data.getAsJsonArray();
					List<String> streamIdList = new ArrayList<>();
					Map<String, Object> tempMap = new HashMap<>();

					for(int i=0; i<dataArray.size(); i++){
						String streamId = dataArray.get(i).getAsJsonObject().get("streamId").getAsString();

						streamIdList.add(streamId);
					}

					tempMap.put("streamIdList", streamIdList);
					listMap.add(tempMap);

				}else if(("deleteRoomUser").equals(funcName)){
					// 방 인원 삭제
					JsonObject itemData2 = gsonParser.fromJson(String.valueOf(data), JsonObject.class);
					listMap = mapper.readValue(String.valueOf(itemData2), new TypeReference<List<Map<String, Object>>>(){});

				}else if(("deleteRoom").equals(funcName)){
					// 방 삭제
					JsonObject itemData2 = gsonParser.fromJson(String.valueOf(data), JsonObject.class);
					listMap = mapper.readValue(String.valueOf(itemData2), new TypeReference<List<Map<String, Object>>>(){});
				}else if(("deleteBroadcastsUser").equals(funcName)){
					// 방 삭제
					JsonObject itemData2 = gsonParser.fromJson(String.valueOf(data), JsonObject.class);
					listMap = mapper.readValue(String.valueOf(itemData2), new TypeReference<List<Map<String, Object>>>(){});
				}

				rd.close();

				map.put("msgCode", Constants.OK);
				map.put("data", listMap);
			}else{
				map.put("msgCode", Constants.FAIL);
			}

		}catch (Exception e){
			log.debug("Exception Message :   " + e.getMessage());
		}

		log.debug("webRTCApiConnection END");

		return map;
	}
}
