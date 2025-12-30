package com.sevenbricksoms.dao.web.webuserfreetrial;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.HashMap;

@Slf4j
@Repository
public class WebUserFreeTrialSqlMapDAO extends SqlSessionDaoSupport {

    @Autowired
    private SqlSessionTemplate sqlSessionTemplate;

    @PostConstruct
    void init() {
        setSqlSessionTemplate(sqlSessionTemplate);
    }

    public void insertFreeTrial(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserFreeTrialSqlMapDAO insertFreeTrial START");
        String sqlId = "WebFreeTrial.insertFreeTrial";
        log.debug("WebUserFreeTrialSqlMapDAO insertFreeTrial END");
        getSqlSession().insert(sqlId, paramMap);
    }

    public boolean promotionCheck(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserFreeTrialSqlMapDAO promotionCheck START");
        String sqlId = "WebFreeTrial.promotionCheck";
        log.debug("WebUserFreeTrialSqlMapDAO promotionCheck END");
        return getSqlSession().selectOne(sqlId, paramMap);
    }
}
