package com.sevenbricksoms.dao.web.webuirelation;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.HashMap;

@Slf4j
@Repository
public class WebUIRelationSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 사용자 - 아이템 릴레이션 정보 등록
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertUIRelation(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebUIRelationSqlMapDAO insertUIRelation START");
		String sqlId = "WebUIRelation.insertUIRelation";
		log.debug("WebUIRelationSqlMapDAO insertUIRelation END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 사용자 - 아이템 릴레이션 정보 수정
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateUIRelation(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebUIRelationSqlMapDAO updateUIRelation START");
		String sqlId = "WebUIRelation.updateUIRelation";
		log.debug("WebUIRelationSqlMapDAO updateUIRelation END");
		return getSqlSession().update(sqlId, paramMap);
	}


	/**
	 * 체험 학생 사용 여부 수정
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateUIRelationUseYnUserTypeD(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebUIRelationSqlMapDAO updateUIRelationUseYnUserTypeD START");
		String sqlId = "WebUIRelation.updateUIRelationUseYnUserTypeD";
		log.debug("WebUIRelationSqlMapDAO updateUIRelationUseYnUserTypeD END");
		return getSqlSession().update(sqlId, paramMap);
	}

}
