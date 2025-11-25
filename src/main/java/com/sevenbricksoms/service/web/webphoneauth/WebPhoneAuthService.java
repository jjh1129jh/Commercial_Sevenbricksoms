package com.sevenbricksoms.service.web.webphoneauth;

import java.util.HashMap;


public interface WebPhoneAuthService {

	public HashMap<String, Object> selectPhoneAuthCheck(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> insertPhoneAuth(HashMap<String, Object> paramMap) throws Exception;
}
