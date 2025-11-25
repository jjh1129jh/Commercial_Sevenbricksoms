package com.sevenbricksoms.dao.web.webimppghist;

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
public class WebImpPgHistSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * 아임포트 히스토리 정보 조회
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectImpPgHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebImpPgHistSqlMapDAO selectImpPgHist START");
		String sqlId = "WebImpPgHist.selectImpPgHist";
		log.debug("WebImpPgHistSqlMapDAO selectImpPgHist END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 아임포트 히스토리 정보 등록
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertImpPgHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebImpPgHistSqlMapDAO insertImpPgHist START");
		String sqlId = "WebImpPgHist.insertImpPgHist";
		log.debug("WebImpPgHistSqlMapDAO insertImpPgHist END");
		return getSqlSession().insert(sqlId, paramMap);
	}
	
	/**
	 * 아임포트 히스토리 정보 수정
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateImpPgHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebImpPgHistSqlMapDAO updateImpPgHist START");
		String sqlId = "WebImpPgHist.updateImpPgHist";
		log.debug("WebImpPgHistSqlMapDAO updateImpPgHist END");
		return getSqlSession().update(sqlId, paramMap);
	}
}
