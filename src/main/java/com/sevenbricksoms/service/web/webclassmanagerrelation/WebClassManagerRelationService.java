package com.sevenbricksoms.service.web.webclassmanagerrelation;

import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.util.HashMap;


public interface WebClassManagerRelationService {

	public HashMap<String, Object> selectListClassManagerRelation(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectClassManagerRelation(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectClassManagerRelationEndYnCheck(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> insertClassManagerRelation(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateClassManagerRelation(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateClassManagerRelationLogout(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateClassManagerRelationSessionId(HashMap<String, Object> paramMap) throws Exception;

}
