package com.sevenbricksoms.dao.web.webhomeitem;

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
public class WebHomeItemSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 홈 아이템 정보 조회
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectHomeItem(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebHomeItemSqlMapDAO selectHomeItem START");
		String sqlId = "WebHomeItem.selectHomeItem";
		log.debug("WebHomeItemSqlMapDAO selectHomeItem END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 홈 아이템 정보 등록
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int insertHomeItem(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebHomeItemSqlMapDAO insertHomeItem START");
		String sqlId = "WebHomeItem.insertHomeItem";
		log.debug("WebHomeItemSqlMapDAO insertHomeItem END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 홈 아이템 정보 수정
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateHomeItem(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebHomeItemSqlMapDAO updateHomeItem START");
		String sqlId = "WebHomeItem.updateHomeItem";
		log.debug("WebHomeItemSqlMapDAO updateHomeItem END");
		return getSqlSession().update(sqlId, paramMap);
	}

	/**
	 * 체험 학생 사용 여부 수정
	 *
	 * @param Map
	 * @return
	 * @throws DataAccessException
	 */
	public int updateHomeItemUseYnUserTypeD(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebHomeItemSqlMapDAO updateHomeItemUseYnUserTypeD START");
		String sqlId = "WebHomeItem.updateHomeItemUseYnUserTypeD";
		log.debug("WebHomeItemSqlMapDAO updateHomeItemUseYnUserTypeD END");
		return getSqlSession().update(sqlId, paramMap);
	}

}
