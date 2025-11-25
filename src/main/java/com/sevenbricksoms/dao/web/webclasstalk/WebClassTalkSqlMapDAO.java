package com.sevenbricksoms.dao.web.webclasstalk;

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
public class WebClassTalkSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * 상담 정보 총 갯수 조회 (total count)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectTotalClassTalkCount(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassTalkSqlMapDAO selectTotalClassTalkCount START");
		String sqlId = "WebClassTalk.selectTotalClassTalkCount";
		log.debug("WebClassTalkSqlMapDAO selectTotalClassTalkCount END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
	
	/**
	 * 상담 정보 리스트 조회 (List)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListClassTalk(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassTalkSqlMapDAO selectListClassTalk START");
		String sqlId = "WebClassTalk.selectListClassTalk";
		log.debug("WebClassTalkSqlMapDAO selectListClassTalk END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 상담 정보 리스트 조회 (List) - 대시보드
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListClassTalkDashboard(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassTalkSqlMapDAO selectListClassTalkDashboard START");
		String sqlId = "WebClassTalk.selectListClassTalkDashboard";
		log.debug("WebClassTalkSqlMapDAO selectListClassTalkDashboard END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 상담 정보 조회
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectClassTalk(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassTalkSqlMapDAO selectClassTalk START");
		String sqlId = "WebClassTalk.selectClassTalk";
		log.debug("WebClassTalkSqlMapDAO selectClassTalk END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 상담 정보 등록
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertClassTalk(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassTalkSqlMapDAO insertClassTalk START");
		String sqlId = "WebClassTalk.insertClassTalk";
		log.debug("WebClassTalkSqlMapDAO insertClassTalk END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 상담 정보 수정
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateClassTalk(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassTalkSqlMapDAO updateClassTalk START");
		String sqlId = "WebClassTalk.updateClassTalk";
		log.debug("WebClassTalkSqlMapDAO updateClassTalk END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 상담 정보 삭제
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int deleteClassTalk(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebClassTalkSqlMapDAO deleteClassTalk START");
		String sqlId = "WebClassTalk.deleteClassTalk";
		log.debug("WebClassTalkSqlMapDAO deleteClassTalk END");
		return getSqlSession().update(sqlId, paramMap);
	}
}
