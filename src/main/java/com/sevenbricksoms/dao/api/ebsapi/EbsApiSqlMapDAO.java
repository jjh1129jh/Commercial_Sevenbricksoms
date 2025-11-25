package com.sevenbricksoms.dao.api.ebsapi;

import jakarta.annotation.PostConstruct;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class EbsApiSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 토큰 체크
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectTokenCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("EbsApiSqlMapDAO selectTokenCheck START");
		String sqlId = "EbsApi.selectTokenCheck";
		logger.debug("EbsApiSqlMapDAO selectTokenCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
}
