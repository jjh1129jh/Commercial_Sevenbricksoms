package com.sevenbricksoms.dao.web.webclassmanagerrelation;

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
public class WebClassManagerRelationSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * 수업 교실, 선생님 릴레이션 정보 총 갯수 조회 (total count)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectTotalClassManagerRelationCount(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassManagerRelationSqlMapDAO selectTotalClassManagerRelationCount START");
		String sqlId = "WebClassManagerRelation.selectTotalClassManagerRelationCount";
		log.debug("WebClassManagerRelationSqlMapDAO selectTotalClassManagerRelationCount END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
	
	/**
	 * 수업 교실, 선생님 릴레이션 정보 리스트 조회 (List)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListClassManagerRelation(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassManagerRelationSqlMapDAO selectListClassManagerRelation START");
		String sqlId = "WebClassManagerRelation.selectListClassManagerRelation";
		log.debug("WebClassManagerRelationSqlMapDAO selectListClassManagerRelation END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수업 교실, 선생님 릴레이션 정보 조회
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectClassManagerRelation(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassManagerRelationSqlMapDAO selectClassManagerRelation START");
		String sqlId = "WebClassManagerRelation.selectClassManagerRelation";
		log.debug("WebClassManagerRelationSqlMapDAO selectClassManagerRelation END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 종료 확인 (END_YN)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectClassManagerRelationEndYnCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassManagerRelationSqlMapDAO selectClassManagerRelationEndYnCheck START");
		String sqlId = "WebClassManagerRelation.selectClassManagerRelationEndYnCheck";
		log.debug("WebClassManagerRelationSqlMapDAO selectClassManagerRelationEndYnCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 중복체크 (방 안에 선생님이 있는지)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectClassManagerRelationClassCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassManagerRelationSqlMapDAO selectClassManagerRelationClassCheck START");
		String sqlId = "WebClassManagerRelation.selectClassManagerRelationClassCheck";
		log.debug("WebClassManagerRelationSqlMapDAO selectClassManagerRelationClassCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수업 교실, 선생님 릴레이션 정보 등록
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertClassManagerRelation(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassManagerRelationSqlMapDAO insertClassManagerRelation START");
		String sqlId = "WebClassManagerRelation.insertClassManagerRelation";
		log.debug("WebClassManagerRelationSqlMapDAO insertClassManagerRelation END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 수업 교실, 선생님 릴레이션 정보 수정
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateClassManagerRelation(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassManagerRelationSqlMapDAO updateClassManagerRelation START");
		String sqlId = "WebClassManagerRelation.updateClassManagerRelation";
		log.debug("WebClassManagerRelationSqlMapDAO updateClassManagerRelation END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 수업 교실, 선생님 릴레이션 정보 수정
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateClassManagerRelationSessionId(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassManagerRelationSqlMapDAO updateClassManagerRelationSessionId START");
		String sqlId = "WebClassManagerRelation.updateClassManagerRelationSessionId";
		log.debug("WebClassManagerRelationSqlMapDAO updateClassManagerRelationSessionId END");
		return getSqlSession().update(sqlId, paramMap);
	}
}
