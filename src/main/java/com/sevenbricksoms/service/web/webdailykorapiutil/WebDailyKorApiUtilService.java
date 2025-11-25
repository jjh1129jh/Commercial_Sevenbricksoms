package com.sevenbricksoms.service.web.webdailykorapiutil;

import java.util.HashMap;


public interface WebDailyKorApiUtilService {

	public HashMap<String, Object> userLearningProgress(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> userToken(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> userRegister(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> userServicePeriod(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> userRestartService(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> userStopService(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> userUpdateGradeTerm(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> userRefund(HashMap<String, Object> paramMap) throws Exception;

}
