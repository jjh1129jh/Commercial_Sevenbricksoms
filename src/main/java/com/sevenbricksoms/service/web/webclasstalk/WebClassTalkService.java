package com.sevenbricksoms.service.web.webclasstalk;

import java.util.HashMap;


public interface WebClassTalkService {

	public HashMap<String, Object> selectListClassTalk(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectClassTalk(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> insertClassTalk(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateClassTalk(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> deleteClassTalk(HashMap<String, Object> paramMap) throws Exception;

}
