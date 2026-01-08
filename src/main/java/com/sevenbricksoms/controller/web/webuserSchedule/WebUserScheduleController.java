package com.sevenbricksoms.controller.web.webuserSchedule;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webuserschedule.WebUserScheduleService;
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
public class WebUserScheduleController extends ManagerDraftAction {

    @Autowired
    private WebUserScheduleService webUserScheduleService;

    @Autowired
    private LogHistoryService logHistoryService;

    /**
     * 플래너 - 주간스케줄 리스트 조회
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserschedule/selectScheduleList.do")
    public ModelAndView selectScheduleList(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserScheduleController selectScheduleList START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");
            if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                return null;
            }else{
                paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                map = webUserScheduleService.selectScheduleList(paramMap);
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

                    insertMap.put("url", "/webuserschedule/selectScheduleList.do");
                    insertMap.put("func", "selectScheduleList");
                    insertMap.put("funcName", "주간스케줄 리스트 조회");
                    insertMap.put("service", "webuserscheduleService");
                    insertMap.put("serviceName", "학생 주간스케줄");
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

        log.debug("WebUserScheduleController selectScheduleList END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 주간스케줄 등록 및 업데이트
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserschedule/updateSchedule.do")
    public ModelAndView updateSchedule(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserScheduleController updateSchedule START");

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
                map = webUserScheduleService.updateSchedule(paramMap);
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

                    insertMap.put("url", "/webuserschedule/updateSchedule.do");
                    insertMap.put("func", "updateSchedule");
                    insertMap.put("funcName", "주간스케줄 등록 및 업데이트");
                    insertMap.put("service", "webUserScheduleService");
                    insertMap.put("serviceName", "학생 주간스케줄");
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

        log.debug("WebUserScheduleController updateSchedule END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 주간스케줄 등록 및 업데이트 (범위 지정)
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserschedule/updateScheduleRange.do")
    public ModelAndView updateScheduleRange(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserScheduleController updateScheduleRange START");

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
                map = webUserScheduleService.updateScheduleRange(paramMap);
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

                    insertMap.put("url", "/webuserschedule/updateScheduleRange.do");
                    insertMap.put("func", "updateScheduleRange");
                    insertMap.put("funcName", "주간스케줄 등록 및 업데이트(범위지정)");
                    insertMap.put("service", "webUserScheduleService");
                    insertMap.put("serviceName", "학생 주간스케줄");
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

        log.debug("WebUserScheduleController updateScheduleRange END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 주간스케줄 삭제
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserschedule/deleteSchedule.do")
    public ModelAndView deleteSchedule(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserScheduleController deleteSchedule START");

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
                map = webUserScheduleService.deleteSchedule(paramMap);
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

                    insertMap.put("url", "/webuserschedule/deleteSchedule.do");
                    insertMap.put("func", "deleteSchedule");
                    insertMap.put("funcName", "주간스케줄 삭제");
                    insertMap.put("service", "webUserScheduleService");
                    insertMap.put("serviceName", "학생 주간스케줄");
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

        log.debug("WebUserScheduleController deleteSchedule END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

    /**
     * 플래너 - 주간스케줄 등록 여부
     * @param session
     * @param request
     * @return
     */
    @RequestMapping(value = "/webuserschedule/selectExistingSchedule.do")
    public ModelAndView selectExistingSchedule(HttpSession session, HttpServletRequest request) {

        log.debug("WebUserScheduleController selectExistingSchedule START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> userMap = webCheckTokenLogin(session, request, "U");
            if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
                return null;
            }else{
                paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
                map = webUserScheduleService.selectExistingSchedule(paramMap);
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

                    insertMap.put("url", "/webuserschedule/selectExistingSchedule.do");
                    insertMap.put("func", "selectScheduleList");
                    insertMap.put("funcName", "주간스케줄 등록 여부");
                    insertMap.put("service", "webuserscheduleService");
                    insertMap.put("serviceName", "학생 주간스케줄");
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

        log.debug("WebUserScheduleController selectExistingSchedule END");

        return HttpUtil.makeHashToJsonModelAndView(map);
    }

}
