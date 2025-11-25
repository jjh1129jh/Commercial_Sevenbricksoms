package com.sevenbricksoms.dao.web.webtodo;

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
public class WebTodoSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * 오늘할일 정보 총 갯수 조회 (total count)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectTotalTodoCount(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTodoSqlMapDAO selectTotalTodoCount START");
		String sqlId = "WebTodo.selectTotalTodoCount";
		log.debug("WebTodoSqlMapDAO selectTotalTodoCount END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
	
	/**
	 * 오늘할일 정보 리스트 조회 (List)
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectListTodo(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTodoSqlMapDAO selectListTodo START");
		String sqlId = "WebTodo.selectListTodo";
		log.debug("WebTodoSqlMapDAO selectListTodo END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 선생님이 학생 오늘할일 리스트 조회 (List)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListTodoUser(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTodoSqlMapDAO selectListTodoUser START");
		String sqlId = "WebTodo.selectListTodoUser";
		log.debug("WebTodoSqlMapDAO selectListTodoUser END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 오늘할일 정보 리스트 조회 (List) - 어제 학습 내용 조회
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectListTodoBatch(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTodoSqlMapDAO selectListTodoBatch START");
		String sqlId = "WebTodo.selectListTodoBatch";
		log.debug("WebTodoSqlMapDAO selectListTodoBatch END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 오늘할일 정보 조회
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectTodo(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTodoSqlMapDAO selectTodo START");
		String sqlId = "WebTodo.selectTodo";
		log.debug("WebTodoSqlMapDAO selectTodo END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
	
	/**
	 * 오늘할일 정보 등록
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertTodo(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTodoSqlMapDAO insertTodo START");
		String sqlId = "WebTodo.insertTodo";
		log.debug("WebTodoSqlMapDAO insertTodo END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 오늘할일 정보 수정
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateTodo(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTodoSqlMapDAO updateTodo START");
		String sqlId = "WebTodo.updateTodo";
		log.debug("WebTodoSqlMapDAO updateTodo END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 오늘할일 정보 수정 (완료체크)
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateTodoCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTodoSqlMapDAO updateTodoCheck START");
		String sqlId = "WebTodo.updateTodoCheck";
		log.debug("WebTodoSqlMapDAO updateTodoCheck END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 오늘할일 정보 삭제
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int deleteTodo(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebTodoSqlMapDAO deleteTodo START");
		String sqlId = "WebTodo.deleteTodo";
		log.debug("WebTodoSqlMapDAO deleteTodo END");
		return getSqlSession().update(sqlId, paramMap);
	}
}
