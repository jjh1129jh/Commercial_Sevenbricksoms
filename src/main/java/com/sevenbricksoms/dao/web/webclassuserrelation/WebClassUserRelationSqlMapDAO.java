package com.sevenbricksoms.dao.web.webclassuserrelation;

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
public class WebClassUserRelationSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * 수업 교실, 학생 릴레이션 정보 총 갯수 조회 (total count)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectTotalClassUserRelationCount(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassUserRelationSqlMapDAO selectTotalClassUserRelationCount START");
		String sqlId = "WebClassUserRelation.selectTotalClassUserRelationCount";
		log.debug("WebClassUserRelationSqlMapDAO selectTotalClassUserRelationCount END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
	
	/**
	 * 수업 교실, 학생 릴레이션 정보 리스트 조회 (List)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListClassUserRelation(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassUserRelationSqlMapDAO selectListClassUserRelation START");
		String sqlId = "WebClassUserRelation.selectListClassUserRelation";
		log.debug("WebClassUserRelationSqlMapDAO selectListClassUserRelation END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 학생 입퇴실 내역 리스트 조회
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListClassUserRelationUserHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassUserRelationSqlMapDAO selectListClassUserRelationUserHist START");
		String sqlId = "WebClassUserRelation.selectListClassUserRelationUserHist";
		log.debug("WebClassUserRelationSqlMapDAO selectListClassUserRelationUserHist END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 리스트 조회 (List) - 어제 학습 내용 메시지 전송 대상자 조회
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListClassUserRelationBatch(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassUserRelationSqlMapDAO selectListClassUserRelationBatch START");
		String sqlId = "WebClassUserRelation.selectListClassUserRelationBatch";
		log.debug("WebClassUserRelationSqlMapDAO selectListClassUserRelationBatch END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 조회
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectClassUserRelation(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassUserRelationSqlMapDAO selectClassUserRelation START");
		String sqlId = "WebClassUserRelation.selectClassUserRelation";
		log.debug("WebClassUserRelationSqlMapDAO selectClassUserRelation END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 종료 확인 (END_YN)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectClassUserRelationEndYnCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassUserRelationSqlMapDAO selectClassUserRelationEndYnCheck START");
		String sqlId = "WebClassUserRelation.selectClassUserRelationEndYnCheck";
		log.debug("WebClassUserRelationSqlMapDAO selectClassUserRelationEndYnCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 중복체크
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectClassUserRelationCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassUserRelationSqlMapDAO selectClassUserRelationCheck START");
		String sqlId = "WebClassUserRelation.selectClassUserRelationCheck";
		log.debug("WebClassUserRelationSqlMapDAO selectClassUserRelationCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 오늘 방에 들어왔는지 체크
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectClassUserRelationCheckToday(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassUserRelationSqlMapDAO selectClassUserRelationCheckToday START");
		String sqlId = "WebClassUserRelation.selectClassUserRelationCheckToday";
		log.debug("WebClassUserRelationSqlMapDAO selectClassUserRelationCheckToday END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 등록
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertClassUserRelation(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassUserRelationSqlMapDAO insertClassUserRelation START");
		String sqlId = "WebClassUserRelation.insertClassUserRelation";
		log.debug("WebClassUserRelationSqlMapDAO insertClassUserRelation END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 수정
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateClassUserRelation(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassUserRelationSqlMapDAO updateClassUserRelation START");
		String sqlId = "WebClassUserRelation.updateClassUserRelation";
		log.debug("WebClassUserRelationSqlMapDAO updateClassUserRelation END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 sessionId 수정
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateClassUserRelationSessionId(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassUserRelationSqlMapDAO updateClassUserRelationSessionId START");
		String sqlId = "WebClassUserRelation.updateClassUserRelationSessionId";
		log.debug("WebClassUserRelationSqlMapDAO updateClassUserRelationSessionId END");
		return getSqlSession().update(sqlId, paramMap);
	}
}
