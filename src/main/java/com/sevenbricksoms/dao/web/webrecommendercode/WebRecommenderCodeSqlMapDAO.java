package com.sevenbricksoms.dao.web.webrecommendercode;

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
public class WebRecommenderCodeSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 추천인 코드 확인
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectRecommenderCodeCheck(HashMap<String, Object> paramMap)
			throws DataAccessException {
		log.debug("WebRecommenderCodeSqlMapDAO selectRecommenderCodeCheck START");
		String sqlId = "WebRecommenderCode.selectRecommenderCodeCheck";
		log.debug("WebRecommenderCodeSqlMapDAO selectRecommenderCodeCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

}
