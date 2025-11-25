package com.sevenbricksoms.controller.web.webpolicy;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webpolicy.WebPolicyService;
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
public class WebPolicyController extends ManagerDraftAction{

	@Autowired
	private WebPolicyService webPolicyService;

	@Autowired
	private LogHistoryService logHistoryService;

	/**
	 * 약관 리스트 조회 (option)
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpolicy/selectListPolicyOption.do")
	public ModelAndView selectListPolicyOption(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebPolicyController selectListPolicyOption START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webPolicyService.selectListPolicyOption(paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0057)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webpolicy/selectListPolicyOption.do");
					insertMap.put("func", "selectListPolicyOption");
					insertMap.put("funcName", "약관 리스트 조회 (option)");
					insertMap.put("service", "webPolicyService");
					insertMap.put("serviceName", "약관");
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
		log.debug("WebPolicyController selectListPolicyOption END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 개인정보처리방침 화면으로 이동.
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webpolicy/selectPolicyIntro.do")
	public String  selectPolicyIntro(HttpSession session,HttpServletRequest request) {
			
		log.debug("WebPolicyController  selectPolicyIntro START");

		log.debug("WebPolicyController  selectPolicyIntro END");
		return "/web/policy/policySelect";
	}

	/**
	 * 개인정보처리방침 화면으로 이동.
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpolicy/selectPolicyTypeIntro.do")
	public String  selectPolicyTypeIntro(HttpSession session,HttpServletRequest request) {

		log.debug("WebPolicyController  selectPolicyTypeIntro START");

		log.debug("WebPolicyController  selectPolicyTypeIntro END");
		return "/web/policy/policyTypeSelect";
	}

	/**
	 * 약관 정보 상세 조회 (회원가입)
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpolicy/selectPolicy.do")
	public ModelAndView selectPolicy(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebPolicyController selectPolicy START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webPolicyService.selectPolicy(paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0058)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webpolicy/selectPolicy.do");
					insertMap.put("func", "selectPolicy");
					insertMap.put("funcName", "약관 정보 상세 조회 (회원가입)");
					insertMap.put("service", "webPolicyService");
					insertMap.put("serviceName", "약관");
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
		log.debug("WebPolicyController selectPolicy END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 약관 정보 상세 조회2 (결제)
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpolicy/selectPolicy2.do")
	public ModelAndView selectPolicy2(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebPolicyController selectPolicy2 START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webPolicyService.selectPolicy2(paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0059)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webpolicy/selectPolicy2.do");
					insertMap.put("func", "selectPolicy2");
					insertMap.put("funcName", "약관 정보 상세 조회2 (결제)");
					insertMap.put("service", "webPolicyService");
					insertMap.put("serviceName", "약관");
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
		log.debug("WebPolicyController selectPolicy2 END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 약관 정보 상세 조회3 (설정에서 새탭)
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpolicy/selectPolicy3.do")
	public ModelAndView selectPolicy3(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebPolicyController selectPolicy3 START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webPolicyService.selectPolicy3(paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0060)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webpolicy/selectPolicy3.do");
					insertMap.put("func", "selectPolicy3");
					insertMap.put("funcName", "약관 정보 상세 조회3 (설정에서 새탭)");
					insertMap.put("service", "webPolicyService");
					insertMap.put("serviceName", "약관");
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
		log.debug("WebPolicyController selectPolicy3 END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

}