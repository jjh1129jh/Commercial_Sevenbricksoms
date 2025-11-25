package com.sevenbricksoms.dao.web.webmerchantuid;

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
public class WebMerchantUidSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 아이템 정보 조회
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectMerchantUid(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebMerchantUidSqlMapDAO selectMerchantUid START");
		String sqlId = "WebMerchantUid.selectMerchantUid";
		log.debug("WebMerchantUidSqlMapDAO selectMerchantUid END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

}
