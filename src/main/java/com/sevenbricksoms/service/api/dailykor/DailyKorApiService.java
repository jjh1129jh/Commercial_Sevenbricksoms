package com.sevenbricksoms.service.api.dailykor;

import java.util.HashMap;

public interface DailyKorApiService {

	public HashMap<String, Object> selectListChatClassUserRelationDailyKor(HashMap<String, Object> paramMap, String authorization) throws Exception;
	public HashMap<String, Object> insertUserDailyKor(HashMap<String, Object> paramMap, String authorization) throws Exception;
	public HashMap<String, Object> insertTokenHist(HashMap<String, Object> paramMap, String authorization) throws Exception;
	public HashMap<String, Object> updateUserServiceDateN(HashMap<String, Object> paramMap, String authorization) throws Exception;
	public HashMap<String, Object> updateUserServiceDateY(HashMap<String, Object> paramMap, String authorization) throws Exception;
}
