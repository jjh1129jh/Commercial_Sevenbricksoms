package com.sevenbricksoms.service.web.webuser;

import java.util.HashMap;

public interface WebUserService {
	
	public HashMap<String, Object> selectLoginIdCheck(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectUserServiceCheck(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectUser(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectUserMemo(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> insertUser(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateUser(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateUserMemo(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateUserLevel(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateUserNameGrade(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updatePassword(HashMap<String, Object> paramMap) throws Exception;

}
