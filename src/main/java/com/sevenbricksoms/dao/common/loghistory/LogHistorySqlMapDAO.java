package com.sevenbricksoms.dao.common.loghistory;

import jakarta.annotation.PostConstruct;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.HashMap;

@Repository
public class LogHistorySqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * 오류 로그 정보 등록
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertLogHistory(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("LogHistorySqlMapDAO insertLogHistory START");
		String sqlId = "LogHistory.insertLogHistory";
		logger.debug("LogHistorySqlMapDAO insertLogHistory END");
		return getSqlSession().insert(sqlId, paramMap);
	}
	
}
