package com.sevenbricksoms.dao.web.webphoneauth;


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
public class WebPhoneAuthSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	

	/**
	 * 휴대폰 인증 수 조회(당일)
	 * 
	 * @param map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListPhoneAuthCountToday(HashMap<String, Object> map)
			throws DataAccessException {
		log.debug("WebPhoneAuthSqlMapDAO selectListPhoneAuthCountToday START");
		String sqlId = "WebPhoneAuth.selectListPhoneAuthCountToday";
		log.debug("WebPhoneAuthSqlMapDAO selectListPhoneAuthCountToday END");
		return getSqlSession().selectList(sqlId, map);
	}
	
	/**
	 * 휴대폰 인증 확인
	 * 
	 * @param map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectPhoneAuthCheck(HashMap<String, Object> map)
			throws DataAccessException {
		log.debug("WebPhoneAuthSqlMapDAO selectPhoneAuthCheck START");
		String sqlId = "WebPhoneAuth.selectPhoneAuthCheck";
		log.debug("WebPhoneAuthSqlMapDAO selectPhoneAuthCheck END");
		return getSqlSession().selectList(sqlId, map);
	}
	
	/**
	 * 인증번호 등록
	 * 
	 * @param map
	 * @return
	 * @throws DataAccessException 
	 */
	public int insertPhoneAuth(HashMap<String, Object> map)
			throws DataAccessException {
		log.debug("WebPhoneAuthSqlMapDAO insertPhoneAuth START");
		String sqlId = "WebPhoneAuth.insertPhoneAuth";
		log.debug("WebPhoneAuthSqlMapDAO insertPhoneAuth END");
		return getSqlSession().insert(sqlId, map);
	}
	
}
