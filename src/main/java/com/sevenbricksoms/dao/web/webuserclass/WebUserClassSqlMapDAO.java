package com.sevenbricksoms.dao.web.webuserclass;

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
public class WebUserClassSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 수업 교실 정보 리스트 조회 (List)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListUserClass(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebUserClassSqlMapDAO selectListUserClass START");
		String sqlId = "WebUserClass.selectListUserClass";
		log.debug("WebUserClassSqlMapDAO selectListUserClass END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 선생님이 있는 수업 교실 정보 리스트 조회 (List)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListUserClassManager(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebUserClassSqlMapDAO selectListUserClassManager START");
		String sqlId = "WebUserClass.selectListUserClassManager";
		log.debug("WebUserClassSqlMapDAO selectListUserClassManager END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수업 교실 정보 조회
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectUserClass(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebUserClassSqlMapDAO selectUserClass START");
		String sqlId = "WebUserClass.selectUserClass";
		log.debug("WebUserClassSqlMapDAO selectUserClass END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
}
