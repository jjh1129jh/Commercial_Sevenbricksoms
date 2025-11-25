package com.sevenbricksoms.controller.web.webuser;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webuser.WebUserService;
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
public class WebUserController extends ManagerDraftAction{

	@Autowired 
	private WebUserService webUserService;

	@Autowired
	private LogHistoryService logHistoryService;

	/**
	 * <b>사용자정보 조회 화면</b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webuser/selectUserIntro.do")
	public String selectUserIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebUserController selectUserIntro START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				if(("N").equals(String.valueOf(userMap.get("tokenYn")))){
					return "/web/login/logout";
				}else{
					return "/web/login/tokenLogout";
				}
			}else{
			}
		}catch(Exception e){
			e.printStackTrace();
			return "/web/login/logout";
		}

		log.debug("WebUserController selectUserIntro END");

		return "/web/user/userSelect";
	}

	/**
	 * 로그인 아이디 중복체크 (아이디 중복확인)
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webuser/selectLoginIdCheck.do")
	public ModelAndView selectLoginIdCheck(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebUserController selectLoginIdCheck START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			paramMap.put("sbUserId", String.valueOf(session.getAttribute("sbUserId")));
			map = webUserService.selectLoginIdCheck(paramMap);
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0094)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webuser/selectLoginIdCheck.do");
					insertMap.put("func", "selectLoginIdCheck");
					insertMap.put("funcName", "로그인 아이디 중복체크 (아이디 중복확인)");
					insertMap.put("service", "webUserService");
					insertMap.put("serviceName", "사용자");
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
		log.debug("WebUserController selectLoginIdCheck END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 사용자 서비스 이용 가능 체크
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webuser/selectUserServiceCheck.do")
	public ModelAndView selectUserServiceCheck(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebUserController selectUserServiceCheck START");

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
				paramMap.put("sbCompanyId", String.valueOf(userMap.get("sbCompanyId")));
				paramMap.put("userType", String.valueOf(userMap.get("userType")));
				map = webUserService.selectUserServiceCheck(paramMap);
			}
		}catch(Exception e){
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0097)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webuser/selectUserServiceCheck.do");
					insertMap.put("func", "selectUserServiceCheck");
					insertMap.put("funcName", "사용자 서비스 이용 가능 체크");
					insertMap.put("service", "webUserService");
					insertMap.put("serviceName", "사용자");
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
		log.debug("WebUserController selectUserServiceCheck END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 사용자 상세 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webuser/selectUser.do")
	public ModelAndView selectUser(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebUserController selectUser START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("regId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
				map = webUserService.selectUser(paramMap);

				model.addAttribute("firstLoginYn", userMap.get("firstLoginYn"));
			}
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {
				session.setAttribute("firstLoginYn", "N");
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0098)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webuser/selectUser.do");
					insertMap.put("func", "selectUser");
					insertMap.put("funcName", "사용자 상세 조회");
					insertMap.put("service", "webUserService");
					insertMap.put("serviceName", "사용자");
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
		log.debug("WebUserController selectUser END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 사용자 메모 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webuser/selectUserMemo.do")
	public ModelAndView selectUserMemo(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebUserController selectUserMemo START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "M");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("regId", String.valueOf(userMap.get("sbManagerId")));
				paramMap.put("modId", String.valueOf(userMap.get("sbManagerId")));
				paramMap.put("sbManagerId", String.valueOf(userMap.get("sbManagerId")));
				map = webUserService.selectUserMemo(paramMap);
			}
		}catch(Exception e){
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0098)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webuser/selectUserMemo.do");
					insertMap.put("func", "selectUserMemo");
					insertMap.put("funcName", "사용자 메모 조회");
					insertMap.put("service", "webUserService");
					insertMap.put("serviceName", "사용자");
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

					logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		log.debug("WebUserController selectUserMemo END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 사용자가입 화면 이동
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webuser/insertUserIntro.do")
	public String insertUserIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebUserController insertUserIntro START");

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
		log.debug("WebUserController insertUserIntro END");
		return "/web/user/userInsert";
	}

	/**
	 * <b>사용자 정보 등록</b>
	 * 페이지 처리 없음 
	 * request: 
	 * response : msgCode, msgDesc		
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webuser/insertUser.do")
	public ModelAndView insertUser(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {
			
		log.debug("WebUserController insertUser START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webUserService.insertUser(paramMap);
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

				insertMap.put("url", "/webuser/insertUser.do");
				insertMap.put("func", "insertUser");
				insertMap.put("funcName", "사용자 정보 등록");
				insertMap.put("service", "webUserService");
				insertMap.put("serviceName", "사용자");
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
		log.debug("WebUserController insertUser END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * <b>사용자정보 수정 화면</b>
	 * 페이지 처리 없음 
	 * request: 
	 * response : msgCode, msgDesc		
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webuser/updateUserIntro.do")
	public String updateUserIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {
			
		log.debug("WebUserController updateUserIntro START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				if(("N").equals(String.valueOf(userMap.get("tokenYn")))){
					return "/web/login/logout";
				}else{
					return "/web/login/tokenLogout";
				}
			}else{
			}
		}catch(Exception e){
			e.printStackTrace();
			return "/web/login/logout";
		}
		log.debug("WebUserController updateUserIntro END");
		return "/web/user/userUpdate";
	}

	/**
	 * <b>사용자 정보 수정</b>
	 * 페이지 처리 없음 
	 * request: 
	 * response : msgCode, msgDesc		
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webuser/updateUser.do")
	public ModelAndView updateUser(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {
			
		log.debug("WebUserController updateUser START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
				map = webUserService.updateUser(paramMap);
			}
		}catch(Exception e){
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0100)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webuser/updateUser.do");
				insertMap.put("func", "updateUser");
				insertMap.put("funcName", "사용자 정보 수정");
				insertMap.put("service", "webUserService");
				insertMap.put("serviceName", "사용자");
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
		log.debug("WebUserController updateUser END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * <b>사용자 메모 수정</b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webuser/updateUserMemo.do")
	public ModelAndView updateUserMemo(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebUserController updateUserMemo START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "M");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("modId", String.valueOf(userMap.get("sbManagerId")));
				paramMap.put("sbManagerId", String.valueOf(userMap.get("sbManagerId")));
				map = webUserService.updateUserMemo(paramMap);
			}
		}catch(Exception e){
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0100)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webuser/updateUserMemo.do");
				insertMap.put("func", "updateUserMemo");
				insertMap.put("funcName", "사용자 메모 수정");
				insertMap.put("service", "webUserService");
				insertMap.put("serviceName", "사용자");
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
		log.debug("WebUserController updateUserMemo END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * <b>사용자 레벨 수정</b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webuser/updateUserLevel.do")
	public ModelAndView updateUserLevel(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebUserController updateUserLevel START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
				map = webUserService.updateUserLevel(paramMap);
			}
		}catch(Exception e){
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0101)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webuser/updateUserLevel.do");
				insertMap.put("func", "updateUserLevel");
				insertMap.put("funcName", "사용자 레벨 수정");
				insertMap.put("service", "webUserService");
				insertMap.put("serviceName", "사용자");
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
		log.debug("WebUserController updateUserLevel END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * <b>사용자 이름, 학년 수정</b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webuser/updateUserNameGrade.do")
	public ModelAndView updateUserNameGrade(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebUserController updateUserNameGrade START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
				map = webUserService.updateUserNameGrade(paramMap);
			}
		}catch(Exception e){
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0102)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webuser/updateUserNameGrade.do");
				insertMap.put("func", "updateUserNameGrade");
				insertMap.put("funcName", "사용자 이름, 학년 수정");
				insertMap.put("service", "webUserService");
				insertMap.put("serviceName", "사용자");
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
		log.debug("WebUserController updateUserNameGrade END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 비밀번호 변경 화면으로 이동.
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webuser/updatePasswordIntro.do")
	public String  updatePasswordIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebUserController  updatePasswordIntro START");
		
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				if(("N").equals(String.valueOf(userMap.get("tokenYn")))){
					return "/web/login/logout";
				}else{
					return "/web/login/tokenLogout";
				}
			}else{

			}
		}catch(Exception e){
			e.printStackTrace();
			return "/web/login/logout";
		}
		log.debug("WebUserController  updatePasswordIntro END");
		return "/web/user/passwordUpdate";
	}

	/**
	 * <b>사용자 비밀번호 수정 </b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webuser/updatePassword.do")
	public ModelAndView updatePassword(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebUserController updatePassword START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
				map = webUserService.updatePassword(paramMap);
			}
		}catch(Exception e){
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0103)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webuser/updatePassword.do");
				insertMap.put("func", "updatePassword");
				insertMap.put("funcName", "사용자 비밀번호 수정");
				insertMap.put("service", "webUserService");
				insertMap.put("serviceName", "사용자");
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
		log.debug("WebUserController updatePassword END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

}
