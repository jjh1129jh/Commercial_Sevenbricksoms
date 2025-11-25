package com.sevenbricksoms.dao.web.webclasstalkcontent;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Repository
public class WebClassTalkContentSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 리스트 조회 (List)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListClassTalkContent(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassTalkContentSqlMapDAO selectListClassTalkContent START");
		String sqlId = "WebClassTalkContent.selectListClassTalkContent";
		log.debug("WebClassTalkContentSqlMapDAO selectListClassTalkContent END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 등록
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertClassTalkContent(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassTalkContentSqlMapDAO insertClassTalkContent START");
		String sqlId = "WebClassTalkContent.insertClassTalkContent";
		log.debug("WebClassTalkContentSqlMapDAO insertClassTalkContent END");
		return getSqlSession().insert(sqlId, paramMap);
	}
}
