package com.sevenbricksoms.service.web.webclassuserrelation;

import java.util.HashMap;


public interface WebClassUserRelationService {

	public HashMap<String, Object> selectListClassUserRelationTotalCount(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectListClassUserRelation(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectListClassUserRelationUserHist(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectClassUserRelation(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectClassUserRelationEndYnCheck(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> insertClassUserRelation(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateClassUserRelation(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateClassUserRelationSessionId(HashMap<String, Object> paramMap) throws Exception;

}
