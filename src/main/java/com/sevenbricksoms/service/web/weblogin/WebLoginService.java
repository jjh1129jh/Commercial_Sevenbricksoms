package com.sevenbricksoms.service.web.weblogin;

import java.util.HashMap;

public interface WebLoginService {

	public HashMap<String, Object> userTokenLogin(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> managerTokenLogin(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectLoginId(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectPassword(HashMap<String, Object> paramMap) throws Exception;
}
