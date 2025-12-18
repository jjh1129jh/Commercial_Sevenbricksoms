package com.sevenbricksoms.dao.web.webuserplan;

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
public class WebUserPlanSqlMapDAO extends SqlSessionDaoSupport {

    @Autowired
    private SqlSessionTemplate sqlSessionTemplate;

    @PostConstruct
    void init() {
        setSqlSessionTemplate(sqlSessionTemplate);
    }

    /**
     * 플래너 - 플랜 리스트 조회 (List)
     *
     * @param paramMap
     * @return
     * @throws DataAccessException
     */
    public List<Map<String, Object>> selectPlanList(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO selectPlanList START");
        String sqlId = "WebUserPlan.selectPlanList";
        log.debug("WebUserPlanSqlMapDAO selectPlanList END");
        return getSqlSession().selectList(sqlId, paramMap);
    }

    public int selectMaxOrder(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO selectMaxOrder START");
        String sqlId = "WebUserPlan.selectMaxOrder";
        log.debug("WebUserPlanSqlMapDAO selectMaxOrder END");
        return getSqlSession().selectOne(sqlId, paramMap);
    }

    /**
     * 플래너 - 플랜 등록
     *
     * @param paramMap
     * @throws DataAccessException
     */
    public void insertPlan(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO insertPlan START");
        String sqlId = "WebUserPlan.insertPlan";
        log.debug("WebUserPlanSqlMapDAO insertPlan END");
        getSqlSession().insert(sqlId, paramMap);
    }

    /**
     * 플래너 - 플랜 업데이트
     *
     * @param paramMap
     * @throws DataAccessException
     */
    public void updatePlan(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO updatePlan START");
        String sqlId = "WebUserPlan.updatePlan";
        log.debug("WebUserPlanSqlMapDAO updatePlan END");
        getSqlSession().update(sqlId, paramMap);
    }

    /**
     * 플래너 - 순서 업데이트
     *
     * @param paramMap
     * @throws DataAccessException
     */
    public void updateOrder(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO updateOrder START");
        String sqlId = "WebUserPlan.updateOrder";
        log.debug("WebUserPlanSqlMapDAO updateOrder END");
        getSqlSession().update(sqlId, paramMap);
    }
}
