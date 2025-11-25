package com.sevenbricksoms.controller.web.webclasstalkcontent;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webclasstalkcontent.WebClassTalkContentService;
import com.sevenbricksoms.util.HttpUtil;
import com.sevenbricksoms.util.RequestLogUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;


@Slf4j
@Controller
public class WebClassTalkContentController extends ManagerDraftAction {

	@Autowired
	private WebClassTalkContentService webClassTalkContentService;

	@Autowired
	private LogHistoryService logHistoryService;

	/**
	 * 수업 교실 리스트 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webclasstalkcontent/selectListClassTalkContent.do")
	public ModelAndView selectListClassTalkContent(HttpSession session, HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebClassTalkContentController selectListClassTalkContent START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			String userType = String.valueOf(paramMap.get("userType"));
			userMap = webCheckTokenLogin(session, request, userType);
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				map = webClassTalkContentService.selectListClassTalkContent(paramMap);
			}
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);

				if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
					map.put("msgCode", Constants.FAIL_ACCOUNT_NULL);
					map.put("msgDesc","로그인 후 다시 시도해주시기 바랍니다.");
                    if(("N").equals(String.valueOf(userMap.get("tokenYn")))){
                        map.put("returnUrl", "/weblogin/logout.do");
                    }else{
						map.put("returnUrl", "/weblogin/tokenLogout.do");
                    }
                }

				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0034)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webclasstalkcontent/selectListClassTalkContent.do");
					insertMap.put("func", "selectListClassTalkContent");
					insertMap.put("funcName", "상담 내용 리스트 조회");
					insertMap.put("service", "webClassTalkContentService");
					insertMap.put("serviceName", "상담 내용");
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

//					logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		log.debug("WebClassTalkContentController selectListClassTalkContent END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}
}