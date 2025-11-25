package com.sevenbricksoms.dao.web.webapilog;

import jakarta.annotation.PostConstruct;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.HashMap;

@Repository
public class WebApiLogSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * API 호출 로그 등록
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertApiLog(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("WebApiLogSqlMapDAO insertApiLog START");
		String sqlId = "WebApiLog.insertApiLog";
		logger.debug("WebApiLogSqlMapDAO insertApiLog END");
		return getSqlSession().insert(sqlId, paramMap);
	}
}
