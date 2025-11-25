package com.sevenbricksoms.dao.web.webmanagerclass;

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
public class WebManagerClassSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * 수업 교실 정보 총 갯수 조회 (total count)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectTotalManagerClassCount(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebManagerClassSqlMapDAO selectTotalManagerClassCount START");
		String sqlId = "WebManagerClass.selectTotalManagerClassCount";
		log.debug("WebManagerClassSqlMapDAO selectTotalManagerClassCount END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
	
	/**
	 * 수업 교실 정보 리스트 조회 (List)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListManagerClass(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebManagerClassSqlMapDAO selectListManagerClass START");
		String sqlId = "WebManagerClass.selectListManagerClass";
		log.debug("WebManagerClassSqlMapDAO selectListManagerClass END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
	
	/**
	 * 수업 교실 정보 조회
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectManagerClass(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebManagerClassSqlMapDAO selectManagerClass START");
		String sqlId = "WebManagerClass.selectManagerClass";
		log.debug("WebManagerClassSqlMapDAO selectManagerClass END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
}
