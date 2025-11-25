package com.sevenbricksoms.service.web.webrtcapiutil;

import java.util.HashMap;


public interface WebRTCApiUtilService {

	public HashMap<String, Object> selectListRoom(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectListBroadcastsUser(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectListRoomBroadcastsUser(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> deleteRoomUser(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> deleteBroadcastsUser(HashMap<String, Object> paramMap) throws Exception;

}
