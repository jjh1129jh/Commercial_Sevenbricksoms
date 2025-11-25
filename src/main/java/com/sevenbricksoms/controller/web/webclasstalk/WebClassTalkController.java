package com.sevenbricksoms.controller.web.webclasstalk;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webclasstalk.WebClassTalkService;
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
public class WebClassTalkController extends ManagerDraftAction{

	@Autowired
	private WebClassTalkService webClassTalkService;

	@Autowired
	private LogHistoryService logHistoryService;
	
	/**
	 * 상담 정보 리스트 조회
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webclasstalk/selectListClassTalk.do")
	public ModelAndView selectListClassTalk(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
			
		log.debug("WebClassTalkController selectListClassTalk START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
				map = webClassTalkService.selectListClassTalk(paramMap);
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

					insertMap.put("url", "/webclasstalk/selectListClassTalk.do");
					insertMap.put("func", "selectListClassTalk");
					insertMap.put("funcName", "상담 리스트 조회");
					insertMap.put("service", "webUserClassService");
					insertMap.put("serviceName", "상담 ");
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

//					logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		log.debug("WebClassTalkController selectListClassTalk END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 상담 정보 상세 조회
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webclasstalk/selectClassTalk.do")
	public ModelAndView selectClassTalk(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
			
		log.debug("WebClassTalkController selectClassTalk START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		
		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
				map = webClassTalkService.selectClassTalk(paramMap);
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

					insertMap.put("url", "/webclasstalk/selectClassTalk.do");
					insertMap.put("func", "selectClassTalk");
					insertMap.put("funcName", "상담 상세 조회");
					insertMap.put("service", "webUserClassService");
					insertMap.put("serviceName", "상담 ");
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

//					logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		log.debug("WebClassTalkController selectClassTalk END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**	
	 * 상담 정보 등록 (학생)
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webclasstalk/insertClassTalkUser.do")
	public ModelAndView insertClassTalkUser(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
				
		log.debug("WebClassTalkController insertClassTalkUser START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("regId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
				map = webClassTalkService.insertClassTalk(paramMap);
			}
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. 관리자에게 문의하시기 바랍니다.");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webclasstalk/insertClassTalkUser.do");
				insertMap.put("func", "insertClassTalk");
				insertMap.put("funcName", "상담 등록");
				insertMap.put("service", "webClassTalkService");
				insertMap.put("serviceName", "상담");
				insertMap.put("requestValue", String.valueOf(paramMap));
				insertMap.put("responseValue", String.valueOf(map));
				insertMap.put("tId", map.get("tId"));
				if((String.valueOf(errorMsg)).equals("") || (String.valueOf(errorMsg) == null) || String.valueOf(errorMsg).length() == 0){
					insertMap.put("resultCode", "SUCCESS");
				}else{
					insertMap.put("resultCode", "ERROR");
				}
				insertMap.put("resultMsg", String.valueOf(errorMsg));
				insertMap.put("sbUserId", paramMap.get("sbUserId"));

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		log.debug("WebClassTalkController insertClassTalkUser END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 상담 정보 수정
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webclasstalk/updateClassTalk.do")
	public ModelAndView updateClassTalk(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
				
		log.debug("WebClassTalkController updateClassTalk START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		
		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("regId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
				map = webClassTalkService.updateClassTalk(paramMap);
			}
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. 관리자에게 문의하시기 바랍니다.");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webclasstalk/updateClassTalk.do");
				insertMap.put("func", "updateClassTalk");
				insertMap.put("funcName", "상담 수정");
				insertMap.put("service", "webClassTalkService");
				insertMap.put("serviceName", "상담");
				insertMap.put("requestValue", String.valueOf(paramMap));
				insertMap.put("responseValue", String.valueOf(map));
				insertMap.put("tId", map.get("tId"));
				if((String.valueOf(errorMsg)).equals("") || (String.valueOf(errorMsg) == null) || String.valueOf(errorMsg).length() == 0){
					insertMap.put("resultCode", "SUCCESS");
				}else{
					insertMap.put("resultCode", "ERROR");
				}
				insertMap.put("resultMsg", String.valueOf(errorMsg));
				insertMap.put("sbUserId", paramMap.get("sbUserId"));

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		log.debug("WebClassTalkController updateClassTalk END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}
}
