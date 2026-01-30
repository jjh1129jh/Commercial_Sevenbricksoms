package com.sevenbricksoms.controller.web.webuserplan;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webuserplan.WebUserPlanService;
import com.sevenbricksoms.util.HttpUtil;
import com.sevenbricksoms.util.RequestLogUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;

@Slf4j
@Controller
public class WebUserPlanController extends ManagerDraftAction {

    @Autowired
    private WebUserPlanService webUserPlanService;

    @Autowired
    private LogHistoryService logHistoryService;

    /**
     * 플래너 - 플랜 리스트 조회
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserplan/selectPlanList.do")
    public ModelAndView selectPlanList(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserPlanController selectPlanList START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");
            if (paramMap.get("sbUserId") == null) {
                if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                    return null;
                } else {
                    paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                }
            }
            map = webUserPlanService.selectPlanList(paramMap);
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK != map.get("msgCode")) {
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
                }

                try {
                    HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
                    HashMap<String, Object> insertMap = new HashMap<String, Object>();

                    insertMap.put("url", "/webuserplan/selectPlanList.do");
                    insertMap.put("func", "selectPlanList");
                    insertMap.put("funcName", "플랜 리스트 조회");
                    insertMap.put("service", "webUserPlanService");
                    insertMap.put("serviceName", "학생 플랜");
                    insertMap.put("requestValue", String.valueOf(paramMap));
                    insertMap.put("responseValue", String.valueOf(map));
                    insertMap.put("tId", map.get("tId"));
                    if(("false").equals(String.valueOf(map.get("success")))){
                        insertMap.put("resultCode", "ERROR");
                    }else{
                        insertMap.put("resultCode", "SUCCESS");
                    }
                    insertMap.put("resultMsg", String.valueOf(errorMsg));
                    insertMap.put("sbUserId", paramMap.get("sbUserId"));

                    logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        log.debug("WebUserPlanController selectPlanList END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 플랜 등록
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserplan/insertPlan.do")
    public ModelAndView insertPlan(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserPlanController insertPlan START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");
            if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                return null;
            }else{
                paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("regId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
                map = webUserPlanService.insertPlan(paramMap);
            }
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK != map.get("msgCode")) {
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
                }

                try {
                    HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
                    HashMap<String, Object> insertMap = new HashMap<String, Object>();

                    insertMap.put("url", "/webuserplan/insertPlan.do");
                    insertMap.put("func", "insertPlan");
                    insertMap.put("funcName", "플랜 등록");
                    insertMap.put("service", "webUserPlanService");
                    insertMap.put("serviceName", "학생 플랜");
                    insertMap.put("requestValue", String.valueOf(paramMap));
                    insertMap.put("responseValue", String.valueOf(map));
                    insertMap.put("tId", map.get("tId"));
                    if(("false").equals(String.valueOf(map.get("success")))){
                        insertMap.put("resultCode", "ERROR");
                    }else{
                        insertMap.put("resultCode", "SUCCESS");
                    }
                    insertMap.put("resultMsg", String.valueOf(errorMsg));
                    insertMap.put("sbUserId", paramMap.get("sbUserId"));

                    logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        log.debug("WebUserPlanController insertPlan END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 플랜 업데이트
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserplan/updatePlan.do")
    public ModelAndView updatePlan(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserPlanController updatePlan START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");
            if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                return null;
            }else{
                paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("cudFlag", "U");
                map = webUserPlanService.updatePlan(paramMap);
            }
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK != map.get("msgCode")) {
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
                }

                try {
                    HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
                    HashMap<String, Object> insertMap = new HashMap<String, Object>();

                    insertMap.put("url", "/webuserplan/updatePlan.do");
                    insertMap.put("func", "updatePlan");
                    insertMap.put("funcName", "플랜 업데이트");
                    insertMap.put("service", "webUserPlanService");
                    insertMap.put("serviceName", "학생 플랜");
                    insertMap.put("requestValue", String.valueOf(paramMap));
                    insertMap.put("responseValue", String.valueOf(map));
                    insertMap.put("tId", map.get("tId"));
                    if(("false").equals(String.valueOf(map.get("success")))){
                        insertMap.put("resultCode", "ERROR");
                    }else{
                        insertMap.put("resultCode", "SUCCESS");
                    }
                    insertMap.put("resultMsg", String.valueOf(errorMsg));
                    insertMap.put("sbUserId", paramMap.get("sbUserId"));

                    logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        log.debug("WebUserPlanController updatePlan END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 플랜 삭제
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserplan/deletePlan.do")
    public ModelAndView deletePlan(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserPlanController deletePlan START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");
            if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                return null;
            }else{
                paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("useYn", "N");
                paramMap.put("cudFlag", "D");
                map = webUserPlanService.updatePlan(paramMap);
            }
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK != map.get("msgCode")) {
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
                }

                try {
                    HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
                    HashMap<String, Object> insertMap = new HashMap<String, Object>();

                    insertMap.put("url", "/webuserplan/deletePlan.do");
                    insertMap.put("func", "deletePlan");
                    insertMap.put("funcName", "플랜 삭제");
                    insertMap.put("service", "webUserPlanService");
                    insertMap.put("serviceName", "학생 플랜");
                    insertMap.put("requestValue", String.valueOf(paramMap));
                    insertMap.put("responseValue", String.valueOf(map));
                    insertMap.put("tId", map.get("tId"));
                    if(("false").equals(String.valueOf(map.get("success")))){
                        insertMap.put("resultCode", "ERROR");
                    }else{
                        insertMap.put("resultCode", "SUCCESS");
                    }
                    insertMap.put("resultMsg", String.valueOf(errorMsg));
                    insertMap.put("sbUserId", paramMap.get("sbUserId"));

                    logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        log.debug("WebUserPlanController deletePlan END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 순서 재정렬
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserplan/sortOrder.do")
    public ModelAndView sortOrder(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserPlanController sortOrder START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");
            if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                return null;
            }else{
                paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("cudFlag", "U");
                map = webUserPlanService.sortOrder(paramMap);
            }
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK != map.get("msgCode")) {
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
                }
            }
        }

        log.debug("WebUserPlanController sortOrder END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 플랜 리포트 조회
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserplan/selectDailyReport.do")
    public ModelAndView selectDailyReport(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserPlanController selectDailyReport START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");
            if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                return null;
            }else{
                paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                map = webUserPlanService.selectDailyReport(paramMap);
            }
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK != map.get("msgCode")) {
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
                }

                try {
                    HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
                    HashMap<String, Object> insertMap = new HashMap<String, Object>();

                    insertMap.put("url", "/webuserplan/selectDailyReport.do");
                    insertMap.put("func", "selectDailyReport");
                    insertMap.put("funcName", "플랜 리포트 조회");
                    insertMap.put("service", "webUserPlanService");
                    insertMap.put("serviceName", "학생 플랜");
                    insertMap.put("requestValue", String.valueOf(paramMap));
                    insertMap.put("responseValue", String.valueOf(map));
                    insertMap.put("tId", map.get("tId"));
                    if(("false").equals(String.valueOf(map.get("success")))){
                        insertMap.put("resultCode", "ERROR");
                    }else{
                        insertMap.put("resultCode", "SUCCESS");
                    }
                    insertMap.put("resultMsg", String.valueOf(errorMsg));
                    insertMap.put("sbUserId", paramMap.get("sbUserId"));

                    logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        log.debug("WebUserPlanController selectDailyReport END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 리포트 업데이트
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserplan/updateDailyReport.do")
    public ModelAndView updateDailyReport(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserPlanController updateDailyReport START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");
            if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                return null;
            }else{
                paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("regId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
                map = webUserPlanService.updateDailyReport(paramMap);
            }
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK != map.get("msgCode")) {
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
                }

                try {
                    HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
                    HashMap<String, Object> insertMap = new HashMap<String, Object>();

                    insertMap.put("url", "/webuserplan/updateDailyReport.do");
                    insertMap.put("func", "updateDailyReport");
                    insertMap.put("funcName", "플랜 리포트 업데이트");
                    insertMap.put("service", "webUserPlanService");
                    insertMap.put("serviceName", "학생 플랜");
                    insertMap.put("requestValue", String.valueOf(paramMap));
                    insertMap.put("responseValue", String.valueOf(map));
                    insertMap.put("tId", map.get("tId"));
                    if(("false").equals(String.valueOf(map.get("success")))){
                        insertMap.put("resultCode", "ERROR");
                    }else{
                        insertMap.put("resultCode", "SUCCESS");
                    }
                    insertMap.put("resultMsg", String.valueOf(errorMsg));
                    insertMap.put("sbUserId", paramMap.get("sbUserId"));

                    logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        log.debug("WebUserPlanController updateDailyReport END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 복습 플랜 등록
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserplan/insertReviewPlan.do")
    public ModelAndView insertReviewPlan(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserPlanController insertReviewPlan START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");
            if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                return null;
            }else{
                paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("regId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
                map = webUserPlanService.insertReviewPlan(paramMap);
            }
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK != map.get("msgCode")) {
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
                }

                try {
                    HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
                    HashMap<String, Object> insertMap = new HashMap<String, Object>();

                    insertMap.put("url", "/webuserplan/insertReviewPlan.do");
                    insertMap.put("func", "insertReviewPlan");
                    insertMap.put("funcName", "플랜 복습 등록");
                    insertMap.put("service", "webUserPlanService");
                    insertMap.put("serviceName", "학생 플랜");
                    insertMap.put("requestValue", String.valueOf(paramMap));
                    insertMap.put("responseValue", String.valueOf(map));
                    insertMap.put("tId", map.get("tId"));
                    if(("false").equals(String.valueOf(map.get("success")))){
                        insertMap.put("resultCode", "ERROR");
                    }else{
                        insertMap.put("resultCode", "SUCCESS");
                    }
                    insertMap.put("resultMsg", String.valueOf(errorMsg));
                    insertMap.put("sbUserId", paramMap.get("sbUserId"));

                    logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        log.debug("WebUserPlanController insertReviewPlan END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 플랜 통계
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserplan/selectPlanStats.do")
    public ModelAndView selectPlanStats(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserPlanController selectPlanStats START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();
        HashMap<String, Object> userMap = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            userMap = webCheckTokenLogin(session, request, "U");

            if (!("Y").equals(String.valueOf(userMap.get("checkYn")))) {
                return null;
            } else {
                paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                map = webUserPlanService.selectPlanStats(paramMap);
            }
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK != map.get("msgCode")) {
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
                }

                try {
                    HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
                    HashMap<String, Object> insertMap = new HashMap<String, Object>();

                    insertMap.put("url", "/webuserplan/selectPlanStats.do");
                    insertMap.put("func", "selectPlanStats");
                    insertMap.put("funcName", "플랜 통계");
                    insertMap.put("service", "webUserPlanService");
                    insertMap.put("serviceName", "학생 플랜");
                    insertMap.put("requestValue", String.valueOf(paramMap));
                    insertMap.put("responseValue", String.valueOf(map));
                    insertMap.put("tId", map.get("tId"));
                    if(("false").equals(String.valueOf(map.get("success")))){
                        insertMap.put("resultCode", "ERROR");
                    }else{
                        insertMap.put("resultCode", "SUCCESS");
                    }
                    insertMap.put("resultMsg", String.valueOf(errorMsg));
                    insertMap.put("sbUserId", paramMap.get("sbUserId"));

                    logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        log.debug("WebUserPlanController selectPlanStats END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 반복 플랜 리스트 조회
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserplan/selectRepeatPlanList.do")
    public ModelAndView selectRepeatPlanList(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserPlanController selectRepeatPlanList START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            if (paramMap.get("sbUserId") == null) {
                HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");

                if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                    return null;
                } else {
                    paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                }
            }
            map = webUserPlanService.selectRepeatPlanList(paramMap);
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK != map.get("msgCode")) {
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
                }

                try {
                    HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
                    HashMap<String, Object> insertMap = new HashMap<String, Object>();

                    insertMap.put("url", "/webuserplan/selectRepeatPlanList.do");
                    insertMap.put("func", "selectRepeatPlanList");
                    insertMap.put("funcName", "반복 플랜 리스트 조회");
                    insertMap.put("service", "webUserPlanService");
                    insertMap.put("serviceName", "학생 플랜");
                    insertMap.put("requestValue", String.valueOf(paramMap));
                    insertMap.put("responseValue", String.valueOf(map));
                    insertMap.put("tId", map.get("tId"));
                    if(("false").equals(String.valueOf(map.get("success")))){
                        insertMap.put("resultCode", "ERROR");
                    }else{
                        insertMap.put("resultCode", "SUCCESS");
                    }
                    insertMap.put("resultMsg", String.valueOf(errorMsg));
                    insertMap.put("sbUserId", paramMap.get("sbUserId"));

                    logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        log.debug("WebUserPlanController selectRepeatPlanList END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 반복 플랜 등록
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserplan/insertRepeatPlan.do")
    public ModelAndView insertRepeatPlan(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserPlanController insertRepeatPlan START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");
            if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                return null;
            }else{
                paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("regId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
                map = webUserPlanService.insertRepeatPlan(paramMap);
            }
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK != map.get("msgCode")) {
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
                }

                try {
                    HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
                    HashMap<String, Object> insertMap = new HashMap<String, Object>();

                    insertMap.put("url", "/webuserplan/insertRepeatPlan.do");
                    insertMap.put("func", "insertRepeatPlan");
                    insertMap.put("funcName", "반복 플랜 등록");
                    insertMap.put("service", "webUserPlanService");
                    insertMap.put("serviceName", "학생 플랜");
                    insertMap.put("requestValue", String.valueOf(paramMap));
                    insertMap.put("responseValue", String.valueOf(map));
                    insertMap.put("tId", map.get("tId"));
                    if(("false").equals(String.valueOf(map.get("success")))){
                        insertMap.put("resultCode", "ERROR");
                    }else{
                        insertMap.put("resultCode", "SUCCESS");
                    }
                    insertMap.put("resultMsg", String.valueOf(errorMsg));
                    insertMap.put("sbUserId", paramMap.get("sbUserId"));

                    logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        log.debug("WebUserPlanController insertRepeatPlan END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 반복 플랜 업데이트
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserplan/updateRepeatPlan.do")
    public ModelAndView updateRepeatPlan(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserPlanController updateRepeatPlan START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");
            if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                return null;
            }else{
                paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("regId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
                paramMap.put("cudFlag", "U");
                map = webUserPlanService.updateRepeatPlan(paramMap);
            }
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK != map.get("msgCode")) {
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
                }

                try {
                    HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
                    HashMap<String, Object> insertMap = new HashMap<String, Object>();

                    insertMap.put("url", "/webuserplan/updateRepeatPlan.do");
                    insertMap.put("func", "updateRepeatPlan");
                    insertMap.put("funcName", "반복 플랜 업데이트");
                    insertMap.put("service", "webUserPlanService");
                    insertMap.put("serviceName", "학생 플랜");
                    insertMap.put("requestValue", String.valueOf(paramMap));
                    insertMap.put("responseValue", String.valueOf(map));
                    insertMap.put("tId", map.get("tId"));
                    if(("false").equals(String.valueOf(map.get("success")))){
                        insertMap.put("resultCode", "ERROR");
                    }else{
                        insertMap.put("resultCode", "SUCCESS");
                    }
                    insertMap.put("resultMsg", String.valueOf(errorMsg));
                    insertMap.put("sbUserId", paramMap.get("sbUserId"));

                    logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        log.debug("WebUserPlanController updateRepeatPlan END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

}
