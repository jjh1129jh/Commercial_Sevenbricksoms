package com.sevenbricksoms.controller.web.webuserfreetrial;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webpolicy.WebPolicyService;
import com.sevenbricksoms.service.web.webuserfreetrial.WebUserFreeTrialService;
import com.sevenbricksoms.util.HttpUtil;
import com.sevenbricksoms.util.RequestLogUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;

@Slf4j
@Controller
public class WebUserFreeTrialController extends ManagerDraftAction {

    @Autowired
    private WebUserFreeTrialService webUserFreeTrialService;

    @Autowired
    private WebPolicyService webPolicyService;

    @Autowired
    private LogHistoryService logHistoryService;


    /**
     * 무료체험 화면으로 이동
     *
     * @return
     */
    @RequestMapping(value="/webfreetrial/selectFreeTrialIntro.do")
    public String selectFreeTrialIntro(Model modal) throws Exception {
        HashMap<String,Object> paramMap = new HashMap<>();
        paramMap.put("searchType", "samhago");
        modal.addAttribute("policyList", webPolicyService.selectPolicy(paramMap));
        return "/web/webfreetrial/freeTrialSelect";
    }

    @RequestMapping(value="/webfreetrial/insertFreeTrial.do")
    public ModelAndView insertFreeTrial(HttpServletRequest request) {

        log.debug("WebUserFreeTrialController insertFreeTrial START");

        HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
        HashMap<String, Object> map = new HashMap<String, Object>();

        StringBuffer errorMsg = new StringBuffer();

        try{
            map = webUserFreeTrialService.insertFreeTrial(paramMap);
        }catch(Exception e){
            e.printStackTrace();
            errorMsg.append(e);
        }finally {
            if(Constants.OK == map.get("msgCode")) {

            }else{
                map.put("msgCode", Constants.FAIL);
                map.put("success", false);
                if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
                    map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0099)");
                }
            }

            try {
                HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
                HashMap<String, Object> insertMap = new HashMap<String, Object>();

                insertMap.put("url", "/webuser/insertFreeTrial.do");
                insertMap.put("func", "insertFreeTrial");
                insertMap.put("funcName", "무료체험 신청");
                insertMap.put("service", "webUserService");
                insertMap.put("serviceName", "무료체험");
                insertMap.put("requestValue", String.valueOf(paramMap));
                insertMap.put("responseValue", String.valueOf(map));
                insertMap.put("tId", map.get("tId"));
                if(("false").equals(String.valueOf(map.get("success")))){
                    insertMap.put("resultCode", "ERROR");
                }else{
                    insertMap.put("resultCode", "SUCCESS");
                }
                insertMap.put("resultMsg", String.valueOf(errorMsg));
                insertMap.put("sbManagerId", paramMap.get("sbManagerId"));
                insertMap.put("sbUserId", paramMap.get("sbUserId"));

                logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        log.debug("WebUserFreeTrialController insertFreeTrial END");
        return HttpUtil.makeHashToJsonModelAndView(map);
    }

}
