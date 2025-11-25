package com.sevenbricksoms.dao.web.webproduct;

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
public class WebProductSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 이용권 정보 리스트 조회 (List)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListProduct(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebProductSqlMapDAO selectListProduct START");
		String sqlId = "WebProduct.selectListProduct";
		log.debug("WebProductSqlMapDAO selectListProduct END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 이용권 정보 리스트 조회 (List) (쿠폰)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListProductCoupon(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebProductSqlMapDAO selectListProductCoupon START");
		String sqlId = "WebProduct.selectListProductCoupon";
		log.debug("WebProductSqlMapDAO selectListProductCoupon END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 이용권 확인
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectProductCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebProductSqlMapDAO selectProductCheck START");
		String sqlId = "WebProduct.selectProductCheck";
		log.debug("WebProductSqlMapDAO selectProductCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

}
