package com.sevenbricksoms.dao.web.webmanagerattendancehist;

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
public class WebManagerAttendanceHistSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * 출퇴근 이력 정보 총 갯수 조회 (total count)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectTotalManagerAttendanceHistCount(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebManagerAttendanceHistSqlMapDAO selectTotalManagerAttendanceHistCount START");
		String sqlId = "WebManagerAttendanceHist.selectTotalManagerAttendanceHistCount";
		log.debug("WebManagerAttendanceHistSqlMapDAO selectTotalManagerAttendanceHistCount END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
	
	/**
	 * 출퇴근 이력 정보 리스트 조회 (List)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListManagerAttendanceHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebManagerAttendanceHistSqlMapDAO selectListManagerAttendanceHist START");
		String sqlId = "WebManagerAttendanceHist.selectListManagerAttendanceHist";
		log.debug("WebManagerAttendanceHistSqlMapDAO selectListManagerAttendanceHist END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 출퇴근 이력 정보 상세 조회
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectManagerAttendanceHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebManagerAttendanceHistSqlMapDAO selectManagerAttendanceHist START");
		String sqlId = "WebManagerAttendanceHist.selectManagerAttendanceHist";
		log.debug("WebManagerAttendanceHistSqlMapDAO selectManagerAttendanceHist END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 출퇴근 체크
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectManagerAttendanceHistEndYnCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebManagerAttendanceHistSqlMapDAO selectManagerAttendanceHistEndYnCheck START");
		String sqlId = "WebManagerAttendanceHist.selectManagerAttendanceHistEndYnCheck";
		log.debug("WebManagerAttendanceHistSqlMapDAO selectManagerAttendanceHistEndYnCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 출퇴근 이력 정보 상세 조회 (제일 최근)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectManagerAttendanceHistLast(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebManagerAttendanceHistSqlMapDAO selectManagerAttendanceHistLast START");
		String sqlId = "WebManagerAttendanceHist.selectManagerAttendanceHistLast";
		log.debug("WebManagerAttendanceHistSqlMapDAO selectManagerAttendanceHistLast END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 출퇴근 이력 정보 등록
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertManagerAttendanceHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebManagerAttendanceHistSqlMapDAO insertManagerAttendanceHist START");
		String sqlId = "WebManagerAttendanceHist.insertManagerAttendanceHist";
		log.debug("WebManagerAttendanceHistSqlMapDAO insertManagerAttendanceHist END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 출퇴근 이력 정보 수정
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateManagerAttendanceHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebManagerAttendanceHistSqlMapDAO updateManagerAttendanceHist START");
		String sqlId = "WebManagerAttendanceHist.updateManagerAttendanceHist";
		log.debug("WebManagerAttendanceHistSqlMapDAO updateManagerAttendanceHist END");
		return getSqlSession().update(sqlId, paramMap);
	}
}
