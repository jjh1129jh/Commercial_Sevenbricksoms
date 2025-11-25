package com.sevenbricksoms.dao.web.webpolicy;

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
public class WebPolicySqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 약관 리스트 조회 (option)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListPolicyOption(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebPolicySqlMapDAO selectListPolicyOption START");
		String sqlId = "WebPolicy.selectListPolicyOption";
		log.debug("WebPolicySqlMapDAO selectListPolicyOption END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 약관 정보 조회 (회원가입)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectPolicy(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebPolicySqlMapDAO selectPolicy START");
		String sqlId = "WebPolicy.selectPolicy";
		log.debug("WebPolicySqlMapDAO selectPolicy END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 약관 정보 조회2 (결제)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectPolicy2(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebPolicySqlMapDAO selectPolicy2 START");
		String sqlId = "WebPolicy.selectPolicy2";
		log.debug("WebPolicySqlMapDAO selectPolicy2 END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 약관 정보 조회3 (설정에서 새탭)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectPolicy3(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebPolicySqlMapDAO selectPolicy3 START");
		String sqlId = "WebPolicy.selectPolicy3";
		log.debug("WebPolicySqlMapDAO selectPolicy3 END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
}
