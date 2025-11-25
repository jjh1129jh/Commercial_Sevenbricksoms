package com.sevenbricksoms.dao.web.webitem;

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
public class WebItemSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 아이템 정보 리스트 조회 (List)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListItem(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebItemSqlMapDAO selectListItem START");
		String sqlId = "WebItem.selectListItem";
		log.debug("WebItemSqlMapDAO selectListItem END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 아이템 정보 리스트 조회 (List) - 기본 아이템
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListItemDefault(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebItemSqlMapDAO selectListItemDefault START");
		String sqlId = "WebItem.selectListItemDefault";
		log.debug("WebItemSqlMapDAO selectListItemDefault END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 아이템 정보 조회
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectItem(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebItemSqlMapDAO selectItem START");
		String sqlId = "WebItem.selectItem";
		log.debug("WebItemSqlMapDAO selectItem END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

}
