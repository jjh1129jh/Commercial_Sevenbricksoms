package com.sevenbricksoms.dao.web.webuser;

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
public class WebUserSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 사용자 정보 조회
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectUser(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebUserSqlMapDAO selectUser START");
		String sqlId = "WebUser.selectUser";
		log.debug("WebUserSqlMapDAO selectUser END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 사용자 메모 조회
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public List<Map<String, Object>> selectUserMemo(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebUserSqlMapDAO selectUserMemo START");
		String sqlId = "WebUser.selectUserMemo";
		log.debug("WebUserSqlMapDAO selectUserMemo END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 사용자 서비스 이용 가능 체크
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectUserServiceCheck(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO selectUserServiceCheck START");
		String sqlId = "WebUser.selectUserServiceCheck";
		log.debug("WebUserSqlMapDAO selectUserServiceCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 사용자 정보 조회 - 레벨
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectUserLevel(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO selectUserLevel START");
		String sqlId = "WebUser.selectUserLevel";
		log.debug("WebUserSqlMapDAO selectUserLevel END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 사용자 서비스 시작, 종료일자 조회
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectUserServiceDate(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO selectUserServiceDate START");
		String sqlId = "WebUser.selectUserServiceDate";
		log.debug("WebUserSqlMapDAO selectUserServiceDate END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 로그인아이디 중복 조회
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectLoginIdCheck(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO selectLoginIdCheck START");
		String sqlId = "WebUser.selectLoginIdCheck";
		log.debug("WebUserSqlMapDAO selectLoginIdCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 학부모 연락처 변경 체크
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectParentPhoneNumberCheck(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO selectParentPhoneNumberCheck START");
		String sqlId = "WebUser.selectParentPhoneNumberCheck";
		log.debug("WebUserSqlMapDAO selectParentPhoneNumberCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 현재 비밀번호와 새 비밀번호 체크
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectUserPasswordUpdateCheck(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO selectUserPasswordUpdateCheck START");
		String sqlId = "WebUser.selectUserPasswordUpdateCheck";
		log.debug("WebUserSqlMapDAO selectUserPasswordUpdateCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 사용자 정보 등록
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int insertUser(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO insertUser START");
		String sqlId = "WebUser.insertUser";
		log.debug("WebUserSqlMapDAO insertUser END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 사용자 정보 수정
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int updateUser(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO updateUser START");
		String sqlId = "WebUser.updateUser";
		log.debug("WebUserSqlMapDAO updateUser END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 사용자 메모 수정
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int updateUserMemo(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO updateUserMemo START");
		String sqlId = "WebUser.updateUserMemo";
		log.debug("WebUserSqlMapDAO updateUserMemo END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 사용자 레벨 수정
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int updateUserLevel(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO updateUserLevel START");
		String sqlId = "WebUser.updateUserLevel";
		log.debug("WebUserSqlMapDAO updateUserLevel END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 사용자 이름, 학년 수정
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int updateUserNameGrade(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO updateUserNameGrade START");
		String sqlId = "WebUser.updateUserNameGrade";
		log.debug("WebUserSqlMapDAO updateUserNameGrade END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 사용자 비밀번호 수정
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int updatePassword(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO updatePassword START");
		String sqlId = "WebUser.updatePassword";
		log.debug("WebUserSqlMapDAO updatePassword END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 사용자 임시 비밀번호 발급
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int updateUserTempPassword(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO updateUserTempPassword START");
		String sqlId = "WebUser.updateUserTempPassword";
		log.debug("WebUserSqlMapDAO updateUserTempPassword END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 사용자 비밀번호 알림일자 수정
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int updatePasswordChangeDate(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO updatePasswordChangeDate START");
		String sqlId = "WebUser.updatePasswordChangeDate";
		log.debug("WebUserSqlMapDAO updatePasswordChangeDate END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 사용자 서비스 시작, 종료일자 수정
	 *
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int updateUserServiceDate(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebUserSqlMapDAO updateUserServiceDate START");
		String sqlId = "WebUser.updateUserServiceDate";
		log.debug("WebUserSqlMapDAO updateUserServiceDate END");
		return getSqlSession().update(sqlId, paramMap);
	}

}
