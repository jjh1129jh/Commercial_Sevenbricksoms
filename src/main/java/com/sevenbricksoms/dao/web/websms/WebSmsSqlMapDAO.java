package com.sevenbricksoms.dao.web.websms;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.HashMap;

@Slf4j
@Repository
public class WebSmsSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * 문자 전송 이력 등록
	 * 
	 * 
	 * @param map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertSms(HashMap<String, Object> paramMap) throws DataAccessException {
		log.debug("SmsSqlMapDAO insertSms START");
		String sqlId = "WebSms.insertSms";
		log.debug("SmsSqlMapDAO insertSms END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 문자 전송 상태 변경
	 * 
	 * 
	 * @param map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateSmsState(HashMap<String, Object> paramMap) throws DataAccessException {
		log.debug("SmsSqlMapDAO updateSmsState START");
		String sqlId = "WebSms.updateSmsState";
		log.debug("SmsSqlMapDAO updateSmsState END");
		return getSqlSession().update(sqlId, paramMap);
	}
	/**
	 * 문자 전송 팝빌 상태 변경
	 * 
	 * 
	 * @param map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateSmsPopbillState(HashMap<String, Object> paramMap) throws DataAccessException {
		log.debug("SmsSqlMapDAO updateSmsPopbillState START");
		String sqlId = "WebSms.updateSmsPopbillState";
		log.debug("SmsSqlMapDAO updateSmsPopbillState END");
		return getSqlSession().update(sqlId, paramMap);
	}
	
}
