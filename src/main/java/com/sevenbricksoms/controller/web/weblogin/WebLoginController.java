package com.sevenbricksoms.controller.web.weblogin;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.loginlog.LoginLogService;
import com.sevenbricksoms.service.web.weblogin.WebLoginService;
import com.sevenbricksoms.util.HttpUtil;
import com.sevenbricksoms.util.RequestLogUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;


@Slf4j
@Controller
public class WebLoginController extends ManagerDraftAction{

	@Autowired
	private WebLoginService webLoginService;

	@Autowired
	private LogHistoryService logHistoryService;

	@Autowired
	private LoginLogService loginLogService;

	@Value("${defaultSessionTime}")
	int defaultSessionTime;

	/**
	 * 로그인 화면 이동 (학생)
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/")
	public String loginIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebLoginController loginIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
//			userMap = webCheckTokenLogin(session, request, "U");
//			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
//
//			}else{
//				return "/web/userclass/userclassSelect";
//			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebLoginController loginIntro END");
		return "/index";
	}

	/**
	 * 로그인 화면 이동 (학생)
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/weblogin/loginIntro.do")
	public String loginIntro2(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebLoginController loginIntro2 START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
//			userMap = webCheckTokenLogin(session, request, "U");
//			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
//
//			}else{
//				return "/web/userclass/userclassSelect";
//			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebLoginController loginIntro2 END");
		return "/index";
	}

	/**
	 * <b>OMS 로그인</b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@SuppressWarnings("unchecked")
	@RequestMapping(value="/weblogin/userTokenLogin.do")
	public ModelAndView userTokenLogin(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) throws Exception {

		log.debug("WebLoginController userTokenLogin START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webLoginService.userTokenLogin(paramMap);
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

				// 로그인 로그 저장
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);

				visitLogParamMap.put("sbUserId", map.get("sbUserId"));
				visitLogParamMap.put("sbCompanyId", map.get("sbCompanyId"));
				visitLogParamMap.put("regId", map.get("sbUserId"));
				visitLogParamMap.put("modId", map.get("sbUserId"));
				loginLogService.insertLoginLog(visitLogParamMap);
			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0217)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/weblogin/userTokenLogin.do");
				insertMap.put("func", "userTokenLogin");
				insertMap.put("funcName", "OMS 학생 로그인");
				insertMap.put("service", "webLoginService");
				insertMap.put("serviceName", "로그인");
				insertMap.put("requestValue", String.valueOf(paramMap));
				insertMap.put("responseValue", String.valueOf(map));
				insertMap.put("tId", map.get("tId"));
				if(("false").equals(String.valueOf(map.get("success")))){
					insertMap.put("resultCode", "ERROR");
				}else{
					insertMap.put("resultCode", "SUCCESS");
				}
				insertMap.put("resultMsg", String.valueOf(errorMsg));
				insertMap.put("sbUserId", map.get("sbUserId"));

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		log.debug("WebLoginController userTokenLogin END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * <b>OMS 로그인</b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@SuppressWarnings("unchecked")
	@RequestMapping(value="/weblogin/managerTokenLogin.do")
	public ModelAndView managerTokenLogin(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) throws Exception {

		log.debug("WebLoginController managerTokenLogin START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webLoginService.managerTokenLogin(paramMap);
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

				// 로그인 로그 저장
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);

				visitLogParamMap.put("sbManagerId", map.get("sbManagerId"));
				visitLogParamMap.put("sbCompanyId", map.get("sbCompanyId"));
				visitLogParamMap.put("regId", map.get("sbManagerId"));
				visitLogParamMap.put("modId", map.get("sbManagerId"));
				loginLogService.insertLoginLog(visitLogParamMap);
			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0217)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/weblogin/managerTokenLogin.do");
				insertMap.put("func", "managerTokenLogin");
				insertMap.put("funcName", "OMS 선생님 로그인");
				insertMap.put("service", "webLoginService");
				insertMap.put("serviceName", "로그인");
				insertMap.put("requestValue", String.valueOf(paramMap));
				insertMap.put("responseValue", String.valueOf(map));
				insertMap.put("tId", map.get("tId"));
				if(("false").equals(String.valueOf(map.get("success")))){
					insertMap.put("resultCode", "ERROR");
				}else{
					insertMap.put("resultCode", "SUCCESS");
				}
				insertMap.put("resultMsg", String.valueOf(errorMsg));
				insertMap.put("sbManagerId", map.get("sbManagerId"));

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		log.debug("WebLoginController managerTokenLogin END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 로그인 화면 이동 (학생)
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/weblogin/userLoginIntro.do")
	public String userLoginIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebLoginController userLoginIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
//			userMap = webCheckTokenLogin(session, request, "U");
//			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
//
//			}else{
//				return "/web/userclass/userclassSelect";
//			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebLoginController userLoginIntro END");
		return "/web/login/userlogin";
	}

	/**
	 * 로그인 화면 이동 (학생)
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/weblogin/userLoginApiIntro.do")
	public String userLoginApiIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebLoginController userLoginApiIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
//			userMap = webCheckTokenLogin(session, request, "U");
//			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
//
//			}else{
//				return "/web/userclass/userclassSelect";
//			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebLoginController userLoginApiIntro END");
		return "/web/login/userloginapi";
	}

	/**
	 * 로그인 화면 이동 (선생님)
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/weblogin/managerLoginIntro.do")
	public String managerLoginIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebLoginController managerLoginIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
//			userMap = webCheckTokenLogin(session, request, "M");
//			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
//
//			}else{
//				return "/web/managerclass/managerclassSelectList";
//			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebLoginController managerLoginIntro END");
		return "/web/login/managerlogin";
	}

	/**
	 * 아이디 찾기 화면 이동
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/weblogin/selectLoginIdIntro.do")
	public String selectLoginIdIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebLoginController selectLoginIdIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
			}else{
				return "/web/home/home";
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebLoginController selectLoginIdIntro END");
		return "/web/login/loginIdSelect";
	}

	/**
	 * 아이디 찾기
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/weblogin/selectLoginId.do")
	public ModelAndView selectLoginId(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebLoginController selectLoginId START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webLoginService.selectLoginId(paramMap);
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0032)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/weblogin/selectLoginId.do");
					insertMap.put("func", "selectLoginId");
					insertMap.put("funcName", "아이디 찾기");
					insertMap.put("service", "webLoginService");
					insertMap.put("serviceName", "로그인");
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
		log.debug("WebLoginController selectLoginId END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 비밀번호 찾기 화면 이동
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/weblogin/selectPasswordIntro.do")
	public String selectPasswordIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebLoginController selectPasswordIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
			}else{
				return "/web/home/home";
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebLoginController selectPasswordIntro END");
		return "/web/login/passwordSelect";
	}

	/**
	 * 비밀번호 찾기
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/weblogin/selectPassword.do")
	public ModelAndView selectPassword(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebLoginController selectPassword START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webLoginService.selectPassword(paramMap);
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0033)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/weblogin/selectPassword.do");
					insertMap.put("func", "selectPassword");
					insertMap.put("funcName", "비밀번호 찾기");
					insertMap.put("service", "webLoginService");
					insertMap.put("serviceName", "로그인");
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
		log.debug("WebLoginController selectPassword END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 로그아웃
	 * 페이지 처리 없음 
	 * request: 
	 * response : msgCode, msgDesc
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/weblogin/logout.do")
	public String logout(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
		log.debug("WebLoginController logout START");
		
		try{
			log.debug("Session Clear1");
			session.invalidate();
			log.debug("Session Clear2");
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebLoginController logout END");
		return "/web/login/login";
	}

	/**
	 * 로그아웃
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/weblogin/tokenLogout.do")
	public String tokenLogout(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
		log.debug("WebLoginController tokenLogout START");

		try{
			log.debug("Session Clear1");
			session.invalidate();
			log.debug("Session Clear2");
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebLoginController tokenLogout END");
		return "/web/login/tokenLogout";
	}

	/**
	 * <b>로그인 중인 사용자 정보 조회</b>
	 * 페이지 처리 없음 
	 * request: 
	 * response : msgCode, msgDesc		
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	@RequestMapping(value="/weblogin/selectSessionUserJson.do")
	public ModelAndView selectSessionUserJson(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {
			
		log.debug("WebLoginController selectSessionUserJson START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckLogin(session, request);
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				map.put("loginStatus", "N");
			}else{
				map.put("loginStatus", "Y");

				int sessionTime = defaultSessionTime;
				map.put("sessionTime", sessionTime);
				
				if(sessionTime >= 0) {
					sessionTime =  sessionTime * 60;
				}else{
					
				}
				
				log.debug("sessionTime : " + sessionTime);
				session.setAttribute("loginTime", System.currentTimeMillis());
				session.setMaxInactiveInterval(sessionTime);
			}
			
		}catch (Exception e) {
			e.printStackTrace();
			return HttpUtil.makeHashToJsonModelAndView(map);
		}
		log.debug("WebLoginController selectSessionUserJson END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}
	
	
	/**
	 * <b>로그인 중인 사용자 정보 조회</b>
	 * 페이지 처리 없음 
	 * request: 
	 * response : msgCode, msgDesc		
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	@RequestMapping(value="/weblogin/selectSessionTimeJson.do")
	public ModelAndView selectSessionTimeJson(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {
			
		log.debug("WebLoginController selectSessionTimeJson START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckLogin(session, request);
			map.put("tokenYn", userMap.get("tokenYn"));
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				model.addAttribute("loginStatus","N");
				map.put("logout", true);
			}else{
				if(("N").equals(String.valueOf(userMap.get("tokenYn")))){
					model.addAttribute("loginStatus","Y");


					log.debug("=============== Session ID                 :"+session.getId());
					log.debug("=============== Session OLD 세션 생성시간    :"+session.getCreationTime());
					log.debug("=============== Session  loginTime         :"+session.getAttribute("loginTime"));

					long loginTime = Long.parseLong(String.valueOf(session.getAttribute("loginTime")));
					long systemTime     = System.currentTimeMillis();
					log.debug("=============== Session 유지시간            :"+session.getMaxInactiveInterval());
					log.debug("=============== Login Time 시간            :"+loginTime/1000);
					log.debug("=============== System 시간                :"+systemTime/1000);
					long result = systemTime - loginTime;
					int sessionTime = Integer.parseInt(String.valueOf(session.getMaxInactiveInterval()));
					log.debug("=============== Session 경과 시간 (초)      :"+result / 1000);
					log.debug("=============== Session 남은 시간 (초)      :"+String.valueOf(sessionTime -Integer.parseInt(String.valueOf(result/1000))));

					map.put("logout",false);
					map.put("result",result / 1000);
					map.put("sessionTime",session.getMaxInactiveInterval());
				}
			}
			
		}catch (Exception e) {
			e.printStackTrace();
			return HttpUtil.makeHashToJsonModelAndView(map);
		}
		log.debug("WebLoginController selectSessionTimeJson END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

}