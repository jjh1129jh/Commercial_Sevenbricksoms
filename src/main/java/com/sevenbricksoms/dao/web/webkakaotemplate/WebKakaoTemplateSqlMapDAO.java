package com.sevenbricksoms.dao.web.webkakaotemplate;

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
public class WebKakaoTemplateSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}
	
	/**
	 * 카카오 템플릿 정보 조회
	 * 
	 * @param Map
	 * @return
	 * @throws DataAccessException 
	 */
	public List<Map<String, Object>> selectKakaoTemplate(HashMap<String, Object> paramMap)
			throws DataAccessException {
		logger.debug("WebKakaoTemplateSqlMapDAO selectKakaoTemplate START");
		String sqlId = "WebKakaoTemplate.selectKakaoTemplate";
		logger.debug("WebKakaoTemplateSqlMapDAO selectKakaoTemplate END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
}
