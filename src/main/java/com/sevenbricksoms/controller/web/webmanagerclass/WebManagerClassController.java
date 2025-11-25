package com.sevenbricksoms.controller.web.webmanagerclass;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webmanagerclass.WebManagerClassService;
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
public class WebManagerClassController extends ManagerDraftAction {

	@Autowired
	private WebManagerClassService webManagerClassService;

	@Autowired
	private LogHistoryService logHistoryService;

	/**
	 * 수업 교실 리스트 화면 이동
	 * 페이지 처리 없음 
	 * request: 
	 * response : msgCode, msgDesc
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webmanagerclass/selectListManagerClassIntro.do")
	public String selectListManagerClassIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {
			
		log.debug("WebManagerClassController selectListManagerClassIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "M");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return "/web/login/tokenLogout";
			}else{
				model.addAttribute("endYn", userMap.get("endYn"));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebManagerClassController selectListManagerClassIntro END");

		return "/web/managerclass/managerclassSelectList";
	}

	/**
	 * 수업 교실 리스트 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webmanagerclass/selectListManagerClass.do")
	public ModelAndView selectListClass(HttpSession session, HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebManagerClassController selectListManagerClass START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "M");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("sbManagerId", String.valueOf(userMap.get("sbManagerId")));
				paramMap.put("sbCompanyId", String.valueOf(userMap.get("sbCompanyId")));
				map = webManagerClassService.selectListManagerClass(paramMap);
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

					insertMap.put("url", "/webclass/selectListManagerClass.do");
					insertMap.put("func", "selectListManagerClass");
					insertMap.put("funcName", "수업 교실 리스트 조회");
					insertMap.put("service", "webManagerClassService");
					insertMap.put("serviceName", "수업 교실");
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
		log.debug("WebManagerClassController selectListManagerClass END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 수업 교실 상세 화면 이동
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webmanagerclass/selectManagerClassIntro.do")
	public String selectManagerClassIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebManagerClassController selectManagerClassIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "M");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return "/web/login/tokenLogout";
			}else{
				model.addAttribute("sbManagerId", userMap.get("sbManagerId"));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebManagerClassController selectManagerClassIntro END");

		return "/web/managerclass/managerclassSelect";
	}

	/**
	 * 수업 교실 상세 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webmanagerclass/selectManagerClass.do")
	public ModelAndView selectManagerClass(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebManagerClassController selectManagerClass START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "M");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("sbManagerId", String.valueOf(userMap.get("sbManagerId")));
				map = webManagerClassService.selectManagerClass(paramMap);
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0035)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webclass/selectManagerClass.do");
					insertMap.put("func", "selectManagerClass");
					insertMap.put("funcName", "수업 교실 상세 조회");
					insertMap.put("service", "webManagerClassService");
					insertMap.put("serviceName", "수업 교실");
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
		log.debug("WebManagerClassController selectManagerClass END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}
}