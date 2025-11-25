package com.sevenbricksoms.dao.web.webpaymenthist;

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
public class WebPaymentHistSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 결제이력 정보 총 갯수 조회 (total count)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectTotalPaymentHistCount(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebPaymentHistSqlMapDAO selectTotalPaymentHistCount START");
		String sqlId = "WebPaymentHist.selectTotalPaymentHistCount";
		log.debug("WebPaymentHistSqlMapDAO selectTotalPaymentHistCount END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
	
	/**
	 * 결제이력 정보 리스트 조회 (List)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListPaymentHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebPaymentHistSqlMapDAO selectListPaymentHist START");
		String sqlId = "WebPaymentHist.selectListPaymentHist";
		log.debug("WebPaymentHistSqlMapDAO selectListPaymentHist END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 결제이력 조회
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectPaymentHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebPaymentHistSqlMapDAO selectPaymentHist START");
		String sqlId = "WebPaymentHist.selectPaymentHist";
		log.debug("WebPaymentHistSqlMapDAO selectPaymentHist END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 결제이력 정보 등록
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertPaymentHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebPaymentHistSqlMapDAO insertPaymentHist START");
		String sqlId = "WebPaymentHist.insertPaymentHist";
		log.debug("WebPaymentHistSqlMapDAO insertPaymentHist END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 결제이력 정보 수정
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updatePaymentHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebPaymentHistSqlMapDAO updatePaymentHist START");
		String sqlId = "WebPaymentHist.updatePaymentHist";
		log.debug("WebPaymentHistSqlMapDAO updatePaymentHist END");
		return getSqlSession().insert(sqlId, paramMap);
	}
}
