package com.sevenbricksoms.service.web.webuserplan.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webuserplan.WebUserPlanSqlMapDAO;
import com.sevenbricksoms.service.web.webuserplan.WebUserPlanService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service("WebUserPlanService")
public class WebUserPlanServiceImpl implements WebUserPlanService {

    @Autowired
    private WebUserPlanSqlMapDAO webUserPlanSqlMapDAO;

    /**
     * 플래너 - 플랜 리스트 조회
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> selectPlanList(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl selectPlanList START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        log.debug("sbUserId    : "+paramMap.get("sbUserId"));
        log.debug("searchDate  : "+paramMap.get("searchDate"));

        try {
            boolean check = true;

            String sbUserId = String.valueOf(paramMap.get("sbUserId"));
            String searchDate = String.valueOf(paramMap.get("searchDate"));

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(searchDate)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","검색 일자 정보가 없습니다.");
            }

            if (check) {
                List<Map<String, Object>> planList = webUserPlanSqlMapDAO.selectPlanList(paramMap);

                map.put("msgCode", Constants.OK);
                map.put("rows", planList);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl selectPlanList END");
        return map;
    }

    /**
     * 플래너 - 플랜 등록
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> insertPlan(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl insertPlan START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        log.debug("sbUserId         : "+paramMap.get("sbUserId"));
        log.debug("planOriginCode   : "+paramMap.get("planOriginCode"));
        log.debug("planSubjectCode  : "+paramMap.get("planSubjectCode"));
        log.debug("expectedTime     : "+paramMap.get("expectedTime"));

        try {
            boolean check = true;

            String sbUserId = String.valueOf(paramMap.get("sbUserId"));
            String planOriginCode = String.valueOf(paramMap.get("planOriginCode"));
            String planSubjectCode = String.valueOf(paramMap.get("planSubjectCode"));
            String expectedTime = String.valueOf(paramMap.get("expectedTime"));

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(planOriginCode)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","출처 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(planSubjectCode)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","과목 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(expectedTime)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","예상 시간 정보가 없습니다.");
            }

            if (check) {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                String tId = String.valueOf(System.currentTimeMillis());
                String tDate = simpleDateFormat.format(Long.parseLong(tId));
                String chatPlanId = ("CP").concat(String.valueOf(System.currentTimeMillis()));

                paramMap.put("tId",tId);
                paramMap.put("tDate",tDate);
                paramMap.put("chatPlanId",chatPlanId);

                paramMap.put("orderNumber", webUserPlanSqlMapDAO.selectMaxOrder(paramMap));

                webUserPlanSqlMapDAO.insertPlan(paramMap);

                map.put("msgCode", Constants.OK);
                map.put("msgDesc", "등록 되었습니다.");
                map.put("tId", paramMap.get("tId"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl insertPlan END");
        return map;
    }

    /**
     * 플래너 - 플랜 업데이트
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> updatePlan(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl updatePlan START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        log.debug("sbUserId         : "+paramMap.get("sbUserId"));
        log.debug("chatPlanId       : "+paramMap.get("chatPlanId"));
        log.debug("planOriginCode   : "+paramMap.get("planOriginCode"));
        log.debug("planSubjectCode  : "+paramMap.get("planSubjectCode"));
        log.debug("chatPlanId       : "+paramMap.get("chatPlanId"));
        log.debug("contentName      : "+paramMap.get("contentName"));
        log.debug("studyRange       : "+paramMap.get("studyRange"));
        log.debug("expectedTime     : "+paramMap.get("expectedTime"));
        log.debug("completeYn       : "+paramMap.get("completeYn"));

        try {
            boolean check = true;

            String sbUserId = String.valueOf(paramMap.get("sbUserId"));
            String chatPlanId = String.valueOf(paramMap.get("chatPlanId"));
            String planOriginCode = String.valueOf(paramMap.get("planOriginCode"));
            String planSubjectCode = String.valueOf(paramMap.get("planSubjectCode"));

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(chatPlanId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","플랜 식별자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(planOriginCode)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","출처 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(planSubjectCode)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","과목 정보가 없습니다.");
            }


            if (check) {
                webUserPlanSqlMapDAO.updatePlan(paramMap);

                map.put("msgCode", Constants.OK);
                map.put("msgDesc", "적용 되었습니다.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl updatePlan END");
        return map;
    }

    /**
     * 플래너 - 플랜 업데이트
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> sortOrder(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserPlanServiceImpl sortOrder START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        log.debug("sbUserId      : "+paramMap.get("sbUserId"));
        log.debug("completeYn    : "+paramMap.get("completeYn"));

        try {
            boolean check = true;

            String sbUserId = String.valueOf(paramMap.get("sbUserId"));
            Object chatPlanIdObj = paramMap.get("chatPlanIdArr");
            String[] chatPlanIdArr = null;

            if (chatPlanIdObj instanceof String) {
                String chatPlanIdsStr = (String) chatPlanIdObj;

                if (!StringUtils.isEmpty(chatPlanIdsStr)) {
                    chatPlanIdArr = chatPlanIdsStr.replaceAll(" ", "").split(",");
                }
            }

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","사용자 정보가 없습니다.");
            }

            if (chatPlanIdArr == null || chatPlanIdArr.length == 0) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","플랜 식별자 정보가 없습니다.");
            }

            if (check) {

                for (int i = 0; i < chatPlanIdArr.length; i++) {
                    paramMap.put("chatPlanId", chatPlanIdArr[i]);
                    paramMap.put("orderNumber", i+1);
                    webUserPlanSqlMapDAO.updateOrder(paramMap);
                }

                map.put("msgCode", Constants.OK);
                map.put("msgDesc", "변경 되었습니다.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserPlanServiceImpl sortOrder END");
        return map;
    }

}
