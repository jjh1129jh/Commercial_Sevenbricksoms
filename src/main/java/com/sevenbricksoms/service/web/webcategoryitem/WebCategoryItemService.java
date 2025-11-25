package com.sevenbricksoms.service.web.webcategoryitem;

import java.util.HashMap;


public interface WebCategoryItemService {

	public HashMap<String, Object> selectListCategoryItemOption(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectListCategoryItemLevelOption(HashMap<String, Object> paramMap) throws Exception;
}
