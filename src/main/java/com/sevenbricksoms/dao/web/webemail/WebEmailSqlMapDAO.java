package com.sevenbricksoms.dao.web.webemail;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.HashMap;

@Slf4j
@Repository
public class WebEmailSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * EMAIL 등록
	 * 
	 * @param Map
	 * @return
	 * @throws Exception
	 */
	public int insertEmail(HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebEmailSqlMapDAO insertEmail START");
		String sqlId = "WebEmail.insertEmail";
		log.debug("WebEmailSqlMapDAO insertEmail END");
		return getSqlSession().insert(sqlId, paramMap);
	}
}
