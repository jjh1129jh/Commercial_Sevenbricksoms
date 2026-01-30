package com.sevenbricksoms.service.web.webuserplan;

import java.util.HashMap;

public interface WebUserPlanService {
    HashMap<String, Object> selectPlanList(HashMap<String, Object> paramMap) throws Exception;

    HashMap<String, Object> insertPlan(HashMap<String, Object> paramMap) throws Exception;

    HashMap<String, Object> updatePlan(HashMap<String, Object> paramMap) throws Exception;

    HashMap<String, Object> sortOrder(HashMap<String, Object> paramMap) throws Exception;

    HashMap<String, Object> selectDailyReport(HashMap<String, Object> paramMap) throws Exception;

    HashMap<String, Object> updateDailyReport(HashMap<String, Object> paramMap) throws Exception;

    HashMap<String, Object> insertReviewPlan(HashMap<String, Object> paramMap) throws Exception;

    HashMap<String, Object> selectPlanStats(HashMap<String, Object> paramMap) throws Exception;

    HashMap<String, Object> selectRepeatPlanList(HashMap<String, Object> paramMap) throws Exception;

    HashMap<String, Object> insertRepeatPlan(HashMap<String, Object> paramMap) throws Exception;

    HashMap<String, Object> updateRepeatPlan(HashMap<String, Object> paramMap) throws Exception;
}
