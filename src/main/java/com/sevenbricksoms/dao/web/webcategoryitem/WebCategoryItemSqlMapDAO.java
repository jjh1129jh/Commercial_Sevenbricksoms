package com.sevenbricksoms.dao.web.webcategoryitem;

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
public class WebCategoryItemSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 분류 아이템 정보 리스트 조회 (option)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListCategoryItemOption(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebCategoryItemSqlMapDAO selectListCategoryItemOption START");
		String sqlId = "WebCategoryItem.selectListCategoryItemOption";
		log.debug("WebCategoryItemSqlMapDAO selectListCategoryItemOption END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 분류 아이템 정보 리스트 조회 (배치 - 과목별 레벨)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListCategoryItemLevelBatch(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebCategoryItemSqlMapDAO selectListCategoryItemLevelBatch START");
		String sqlId = "WebCategoryItem.selectListCategoryItemLevelBatch";
		log.debug("WebCategoryItemSqlMapDAO selectListCategoryItemLevelBatch END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 분류 아이템 정보 상세 조회
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectCategoryItem(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebCategoryItemSqlMapDAO selectCategoryItem START");
		String sqlId = "WebCategoryItem.selectCategoryItem";
		log.debug("WebCategoryItemSqlMapDAO selectCategoryItem END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 분류 아이템 코드 조회 (회원가입시 학년 - 레벨)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectCategoryItemCode(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebCategoryItemSqlMapDAO selectCategoryItemCode START");
		String sqlId = "WebCategoryItem.selectCategoryItemCode";
		log.debug("WebCategoryItemSqlMapDAO selectCategoryItemCode END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
}
