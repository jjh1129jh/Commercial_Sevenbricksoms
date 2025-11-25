package com.sevenbricksoms.dao.web.webkakao;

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
public class WebKakaoSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * KAKAO 리스트 조회 - Template
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListKakaoTemplate(HashMap<String, Object> paramMap) throws DataAccessException {
		logger.debug("WebKakaoSqlMapDAO selectListKakaoTemplate START");
		String sqlId = "WebKakao.selectListKakaoTemplate";
		logger.debug("WebKakaoSqlMapDAO selectListKakaoTemplate END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * KAKAO 리스트 조회 - State
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListKakaoState(HashMap<String, Object> paramMap) throws DataAccessException {
		logger.debug("WebKakaoSqlMapDAO selectListKakaoState START");
		String sqlId = "WebKakao.selectListKakaoState";
		logger.debug("WebKakaoSqlMapDAO selectListKakaoState END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * KAKAO 리스트 조회 - 팝빌 전송상태 (POPBILL_STATE)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListPopbillState(HashMap<String, Object> paramMap) throws DataAccessException {
		logger.debug("WebKakaoSqlMapDAO selectListPopbillState START");
		String sqlId = "WebKakao.selectListPopbillState";
		logger.debug("WebKakaoSqlMapDAO selectListPopbillState END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * KAKAO 상세 조회 - 보냈는지 체크
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectKakaoSendCheck(HashMap<String, Object> paramMap) throws DataAccessException {
		logger.debug("WebKakaoSqlMapDAO selectKakaoSendCheck START");
		String sqlId = "WebKakao.selectKakaoSendCheck";
		logger.debug("WebKakaoSqlMapDAO selectKakaoSendCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * KAKAO 정보 등록
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertKakao(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("WebKakaoSqlMapDAO insertKakao START");
		String sqlId = "WebKakao.insertKakao";
		logger.debug("WebKakaoSqlMapDAO insertKakao END");
		return getSqlSession().insert(sqlId, paramMap);
	}
	
	/**
	 * KAKAO 수정 - State
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateKakaoState(HashMap<String, Object> paramMap) throws DataAccessException {
		logger.debug("WebKakaoSqlMapDAO updateKakaoState START");
		String sqlId = "WebKakao.updateKakaoState";
		logger.debug("WebKakaoSqlMapDAO updateKakaoState END");
		return getSqlSession().update(sqlId, paramMap);
	}
	
	/**
	 * KAKAO 수정 - 팝빌 전송상태, 팝빌 전송결과
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public int updateKakaoPopbillState(HashMap<String, Object> paramMap) throws DataAccessException {
		logger.debug("WebKakaoSqlMapDAO updateKakaoPopbillState START");
		String sqlId = "WebKakao.updateKakaoPopbillState";
		logger.debug("WebKakaoSqlMapDAO updateKakaoPopbillState END");
		return getSqlSession().update(sqlId, paramMap);
	}
	
}
