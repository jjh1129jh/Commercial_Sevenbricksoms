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
     * 플래너 - 플랜 등록(배치)
     *
     * @param planList
     * @throws DataAccessException
     */
    public void insertPlanBatch(List<Map<String, Object>> planList)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO insertPlanBatch START");
        String sqlId = "WebUserPlan.insertPlanBatch";
        log.debug("WebUserPlanSqlMapDAO insertPlanBatch END");
        getSqlSession().update(sqlId, planList);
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

    /**
     * 플래너 - 리포트 조회
     *
     * @param paramMap
     * @throws DataAccessException
     */
    public Map<String, Object> selectDailyReport(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO selectDailyReport START");
        String sqlId = "WebUserPlan.selectDailyReport";
        log.debug("WebUserPlanSqlMapDAO selectDailyReport END");
        return getSqlSession().selectOne(sqlId, paramMap);
    }

    /**
     * 플래너 - 리포트 등록
     *
     * @param paramMap
     * @throws DataAccessException
     */
    public void insertDailyReport(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO insertDailyReport START");
        String sqlId = "WebUserPlan.insertDailyReport";
        log.debug("WebUserPlanSqlMapDAO insertDailyReport END");
        getSqlSession().insert(sqlId, paramMap);
    }

    /**
     * 플래너 - 리포트 한줄평 템플릿 조회
     *
     * @param paramMap
     * @throws DataAccessException
     */
    public Map<String, Object> selectDailyReportTemplate(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO selectDailyReportTemplate START");
        String sqlId = "WebUserPlan.selectDailyReportTemplate";
        log.debug("WebUserPlanSqlMapDAO selectDailyReportTemplate END");
        return getSqlSession().selectOne(sqlId, paramMap);
    }

    /**
     * 플래너 - 리포트 업데이트
     *
     * @param paramMap
     * @throws DataAccessException
     */
    public void updateDailyReport(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO updateDailyReport START");
        String sqlId = "WebUserPlan.updateDailyReport";
        log.debug("WebUserPlanSqlMapDAO updateDailyReport END");
        getSqlSession().update(sqlId, paramMap);
    }

    /**
     * 플래너 - 복습 플랜 등록
     *
     * @param paramMap
     * @throws DataAccessException
     */
    public void insertReviewPlan(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO insertReviewPlan START");
        String sqlId = "WebUserPlan.insertReviewPlan";
        log.debug("WebUserPlanSqlMapDAO insertReviewPlan END");
        getSqlSession().insert(sqlId, paramMap);
    }

    /**
     * 플래너 - 복습 플랜 업데이트
     *
     * @param paramMap
     * @throws DataAccessException
     */
    public void updateReviewPlan(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO updateReviewPlan START");
        String sqlId = "WebUserPlan.updateReviewPlan";
        log.debug("WebUserPlanSqlMapDAO updateReviewPlan END");
        getSqlSession().update(sqlId, paramMap);
    }

    /**
     * 플래너 - 플랜 통계
     *
     * @param paramMap
     * @throws DataAccessException
     */
    public Map<String, Object> selectPlanStats(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO selectPlanStats START");
        String sqlId = "WebUserPlan.selectPlanStats";
        log.debug("WebUserPlanSqlMapDAO selectPlanStats END");
        return getSqlSession().selectOne(sqlId, paramMap);
    }

    /**
     * 플래너 - 반복 플랜 리스트 조회 (List)
     *
     * @param paramMap
     * @return
     * @throws DataAccessException
     */
    public List<Map<String, Object>> selectRepeatPlanList(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO selectRepeatPlanList START");
        String sqlId = "WebUserPlan.selectRepeatPlanList";
        log.debug("WebUserPlanSqlMapDAO selectRepeatPlanList END");
        return getSqlSession().selectList(sqlId, paramMap);
    }

    /**
     * 플래너 - 반복 플랜 등록
     *
     * @param paramMap
     * @throws DataAccessException
     */
    public void insertPlanRepeat(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO insertPlanRepeat START");
        String sqlId = "WebUserPlan.insertPlanRepeat";
        log.debug("WebUserPlanSqlMapDAO insertPlanRepeat END");
        getSqlSession().insert(sqlId, paramMap);
    }

    /**
     * 플래너 - 반복 플랜 업데이트
     *
     * @param paramMap
     * @throws DataAccessException
     */
    public void updatePlanRepeat(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserPlanSqlMapDAO updatePlanRepeat START");
        String sqlId = "WebUserPlan.updatePlanRepeat";
        log.debug("WebUserPlanSqlMapDAO updatePlanRepeat END");
        getSqlSession().update(sqlId, paramMap);
    }

}
