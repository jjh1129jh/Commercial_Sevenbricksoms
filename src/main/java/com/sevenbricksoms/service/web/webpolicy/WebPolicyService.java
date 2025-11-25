package com.sevenbricksoms.service.web.webpolicy;

import java.util.HashMap;


public interface WebPolicyService {

	public HashMap<String, Object> selectListPolicyOption(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectPolicy(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectPolicy2(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectPolicy3(HashMap<String, Object> paramMap) throws Exception;

}
