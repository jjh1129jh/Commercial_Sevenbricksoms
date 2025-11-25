package com.sevenbricksoms.dao.web.webtokenhist;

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
public class WebTokenHistSqlMapDAO extends SqlSessionDaoSupport{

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
	public List<Map<String, Object>> selectTokenHistCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTokenHistSqlMapDAO selectTokenHistCheck START");
		String sqlId = "WebTokenHist.selectTokenHistCheck";
		log.debug("WebTokenHistSqlMapDAO selectTokenHistCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 토큰 체크 (user)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectTokenHistCheckUser(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTokenHistSqlMapDAO selectTokenHistCheckUser START");
		String sqlId = "WebTokenHist.selectTokenHistCheckUser";
		log.debug("WebTokenHistSqlMapDAO selectTokenHistCheckUser END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 토큰 체크 (manager)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectTokenHistCheckManager(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTokenHistSqlMapDAO selectTokenHistCheckManager START");
		String sqlId = "WebTokenHist.selectTokenHistCheckManager";
		log.debug("WebTokenHistSqlMapDAO selectTokenHistCheckManager END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 토큰 이력 등록2 (OMS)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertTokenHist2(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTokenHistSqlMapDAO insertTokenHist2 START");
		String sqlId = "WebTokenHist.insertTokenHist2";
		log.debug("WebTokenHistSqlMapDAO insertTokenHist2 END");
		return getSqlSession().insert(sqlId, paramMap);
	}
}
