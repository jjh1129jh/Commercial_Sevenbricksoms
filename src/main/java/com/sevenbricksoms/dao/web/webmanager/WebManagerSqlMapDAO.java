package com.sevenbricksoms.dao.web.webmanager;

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
public class WebManagerSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 선생님 정보 조회
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectManager(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebManagerSqlMapDAO selectManager START");
		String sqlId = "WebManager.selectManager";
		log.debug("WebManagerSqlMapDAO selectManager END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
}
