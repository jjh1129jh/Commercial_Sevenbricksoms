package com.sevenbricksoms.dao.web.webpolicyagreement;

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
public class WebPolicyAgreementSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 최신 약관 동의 체크
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectPolicyAgreementNewCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebPolicyAgreementSqlMapDAO selectPolicyAgreementNewCheck START");
		String sqlId = "WebPolicyAgreement.selectPolicyAgreementNewCheck";
		log.debug("WebPolicyAgreementSqlMapDAO selectPolicyAgreementNewCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 약관 저장
	 * 
	 * @param map
	 * @return
	 * @throws DataAccessException 
	 */
	public int insertPolicyAgreement(HashMap<String, Object> map)
			throws DataAccessException {
		log.debug("WebPolicyAgreementSqlMapDAO insertPolicyAgreement START");
		String sqlId = "WebPolicyAgreement.insertPolicyAgreement";
		log.debug("WebPolicyAgreementSqlMapDAO insertPolicyAgreement END");
		return getSqlSession().insert(sqlId, map);
	}
	
}
