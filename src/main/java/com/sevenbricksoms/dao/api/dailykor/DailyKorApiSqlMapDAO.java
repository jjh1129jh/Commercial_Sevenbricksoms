package com.sevenbricksoms.dao.api.dailykor;

import jakarta.annotation.PostConstruct;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class DailyKorApiSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * 학습이력 조회
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListChatClassUserRelationDailyKor(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("DailyKorApiSqlMapDAO selectListChatClassUserRelationDailyKor START");
		String sqlId = "DailyKorApi.selectListChatClassUserRelationDailyKor";
		logger.debug("DailyKorApiSqlMapDAO selectListChatClassUserRelationDailyKor END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * API KEY 체크
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectApiKeyDailyKorCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("DailyKorApiSqlMapDAO selectApiKeyDailyKorCheck START");
		String sqlId = "DailyKorApi.selectApiKeyDailyKorCheck";
		logger.debug("DailyKorApiSqlMapDAO selectApiKeyDailyKorCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 사용자 체크
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectUserDailyKorCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("DailyKorApiSqlMapDAO selectUserDailyKorCheck START");
		String sqlId = "DailyKorApi.selectUserDailyKorCheck";
		logger.debug("DailyKorApiSqlMapDAO selectUserDailyKorCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 사용자 등록
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertUserDailyKor(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("DailyKorApiSqlMapDAO insertUserDailyKor START");
		String sqlId = "DailyKorApi.insertUserDailyKor";
		logger.debug("DailyKorApiSqlMapDAO insertUserDailyKor END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 토큰 이력 등록
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertTokenHist(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("DailyKorApiSqlMapDAO insertTokenHist START");
		String sqlId = "DailyKorApi.insertTokenHist";
		logger.debug("DailyKorApiSqlMapDAO insertTokenHist END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 사용자 서비스 중지
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateUserServiceDateN(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("DailyKorApiSqlMapDAO updateUserServiceDateN START");
		String sqlId = "DailyKorApi.updateUserServiceDateN";
		logger.debug("DailyKorApiSqlMapDAO updateUserServiceDateN END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 사용자 서비스 재시작
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateUserServiceDateY(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("DailyKorApiSqlMapDAO updateUserServiceDateY START");
		String sqlId = "DailyKorApi.updateUserServiceDateY";
		logger.debug("DailyKorApiSqlMapDAO updateUserServiceDateY END");
		return getSqlSession().insert(sqlId, paramMap);
	}

}
