package com.sevenbricksoms.service.common.loghistory;

import java.util.HashMap;


public interface LogHistoryService {

	public HashMap<String, Object> insertLogHistory(HashMap<String, Object> paramMap, HashMap<String, Object> visitLogParamMap) throws Exception;
	public HashMap<String, Object> insertLogHistory2(HashMap<String, Object> paramMap, HashMap<String, Object> visitLogParamMap) throws Exception;
	public HashMap<String, Object> insertLogHistoryChat(HashMap<String, Object> paramMap) throws Exception;

}
