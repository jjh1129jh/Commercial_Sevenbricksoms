package com.sevenbricksoms.service.web.webclasstalkcontent;

import java.util.HashMap;


public interface WebClassTalkContentService {

	public HashMap<String, Object> selectListClassTalkContent(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> insertClassTalkContent(HashMap<String, Object> paramMap) throws Exception;

}
