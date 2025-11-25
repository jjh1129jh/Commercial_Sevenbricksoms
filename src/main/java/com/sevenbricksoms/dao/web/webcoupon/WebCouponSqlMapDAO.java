package com.sevenbricksoms.dao.web.webcoupon;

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
public class WebCouponSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 쿠폰 정보 상세 조회
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectCoupon(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebCouponSqlMapDAO selectCoupon START");
		String sqlId = "WebCoupon.selectCoupon";
		log.debug("WebCouponSqlMapDAO selectCoupon END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 쿠폰 확인
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectCouponCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebCouponSqlMapDAO selectCouponCheck START");
		String sqlId = "WebCoupon.selectCouponCheck";
		log.debug("WebCouponSqlMapDAO selectCouponCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

}
