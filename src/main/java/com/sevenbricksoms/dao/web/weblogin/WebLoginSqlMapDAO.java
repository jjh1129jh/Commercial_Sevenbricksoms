package com.sevenbricksoms.dao.web.weblogin;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Repository
public class WebLoginSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * 사용자 로그인 (one)
	 * 
	 * 
	 * @param map
	 * @return
	 * @throws Exception 
	 */
	public List<Map<String, Object>> userLogin(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebLoginSqlMapDAO userLogin START");
		String sqlId = "WebLogin.userLogin";
		log.debug("WebLoginSqlMapDAO userLogin END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 사용자 로그인 (one)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> managerLogin(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebLoginSqlMapDAO managerLogin START");
		String sqlId = "WebLogin.managerLogin";
		log.debug("WebLoginSqlMapDAO managerLogin END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 아이디 찾기
	 *
	 * @param Map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectLoginId(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebLoginSqlMapDAO selectLoginId START");
		String sqlId = "WebLogin.selectLoginId";
		log.debug("WebLoginSqlMapDAO selectLoginId END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 비밀번호 찾기
	 *
	 * @param Map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectPassword(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebLoginSqlMapDAO selectPassword START");
		String sqlId = "WebLogin.selectPassword";
		log.debug("WebLoginSqlMapDAO selectPassword END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 최근 로그인 날짜 갱신
	 *
	 * @param Map
	 * @return
	 * @throws Exception
	 */
	public int updateLastLoginDateUser(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebLoginSqlMapDAO updateLastLoginDateUser START");
		String sqlId = "WebLogin.updateLastLoginDateUser";
		log.debug("WebLoginSqlMapDAO updateLastLoginDateUser END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 최근 로그인 날짜 갱신
	 *
	 * @param Map
	 * @return
	 * @throws Exception
	 */
	public int updateLastLoginDateManager(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebLoginSqlMapDAO updateLastLoginDateManager START");
		String sqlId = "WebLogin.updateLastLoginDateManager";
		log.debug("WebLoginSqlMapDAO updateLastLoginDateManager END");
		return getSqlSession().update(sqlId, paramMap);
	}

}