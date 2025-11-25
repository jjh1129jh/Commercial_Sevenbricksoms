package com.sevenbricksoms.dao.web.webuserlinkservicerelation;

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
public class WebUserLinkServiceRelationSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 사용자 - 연동 서비스 리스트 조회
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListUserLinkServiceRelation(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebUserLinkServiceRelationSqlMapDAO selectListUserLinkServiceRelation START");
		String sqlId = "WebUserLinkServiceRelation.selectListUserLinkServiceRelation";
		log.debug("WebUserLinkServiceRelationSqlMapDAO selectListUserLinkServiceRelation END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
	
	/**
	 * 사용자 - 연동서비스 릴레이션 정보 등록
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertUserLinkServiceRelation(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("WebUserLinkServiceRelationSqlMapDAO insertUserLinkServiceRelation START");
		String sqlId = "WebUserLinkServiceRelation.insertUserLinkServiceRelation";
		logger.debug("WebUserLinkServiceRelationSqlMapDAO insertUserLinkServiceRelation END");
		return getSqlSession().insert(sqlId, paramMap);
	}
}
