package com.sevenbricksoms.controller.web.webmanagerattendancehist;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webmanagerattendancehist.WebManagerAttendanceHistService;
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
public class WebManagerAttendanceHistController extends ManagerDraftAction {

	@Autowired
	private WebManagerAttendanceHistService webManagerAttendanceHistService;

	@Autowired
	private LogHistoryService logHistoryService;

	/**
	 * 선생님 출퇴근 기록 화면 이동
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webmanagerattendacehist/selectListManagerAttendanceHistIntro.do")
	public String selectListManagerAttendanceHistIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebManagerAttendanceHistController selectListManagerAttendanceHistIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "M");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return "/web/login/tokenLogout";
			}else{
				model.addAttribute("managerName", userMap.get("managerName"));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebManagerAttendanceHistController selectListManagerAttendanceHistIntro END");

		return "/web/managerattendancehist/managerattendancehistSelectList";
	}

	/**
	 * 출퇴근 이력 정보 리스트 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webmanagerattendancehist/selectListManagerAttendanceHist.do")
	public ModelAndView selectListManagerAttendanceHist(HttpSession session, HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebManagerAttendanceHistController selectListManagerAttendanceHist START");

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
				map = webManagerAttendanceHistService.selectListManagerAttendanceHist(paramMap);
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

					insertMap.put("url", "/webmanagerattendancehist/selectListManagerAttendanceHist.do");
					insertMap.put("func", "selectListManagerAttendanceHist");
					insertMap.put("funcName", "출퇴근 이력 리스트 조회");
					insertMap.put("service", "webManagerClassService");
					insertMap.put("serviceName", "출퇴근 이력 ");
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
		log.debug("WebManagerAttendanceHistController selectListManagerAttendanceHist END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 출퇴근 체크
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webmanagerattendancehist/selectManagerAttendanceHistEndYnCheck.do")
	public ModelAndView selectManagerAttendanceHistEndYnCheck(HttpSession session, HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebManagerAttendanceHistController selectManagerAttendanceHistEndYnCheck START");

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
				map = webManagerAttendanceHistService.selectManagerAttendanceHistEndYnCheck(paramMap);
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

					insertMap.put("url", "/webmanagerattendancehist/selectManagerAttendanceHistEndYnCheck.do");
					insertMap.put("func", "selectManagerAttendanceHistEndYnCheck");
					insertMap.put("funcName", "출퇴근 이력 리스트 조회");
					insertMap.put("service", "webManagerClassService");
					insertMap.put("serviceName", "출퇴근 이력 ");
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
		log.debug("WebManagerAttendanceHistController selectManagerAttendanceHistEndYnCheck END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 출퇴근 이력 정보 등록
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webmanagerattendancehist/insertManagerAttendanceHist.do")
	public ModelAndView insertManagerAttendanceHist(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebManagerAttendanceHistController insertManagerAttendanceHist START");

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
				paramMap.put("regId", String.valueOf(userMap.get("sbManagerId")));
				paramMap.put("modId", String.valueOf(userMap.get("sbManagerId")));
				map = webManagerAttendanceHistService.insertManagerAttendanceHist(paramMap);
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

				insertMap.put("url", "/webmanagerattendancehist/insertManagerAttendanceHist.do");
				insertMap.put("func", "insertManagerAttendanceHist");
				insertMap.put("funcName", "출퇴근 이력 등록");
				insertMap.put("service", "webManagerAttendanceHistService");
				insertMap.put("serviceName", "출퇴근 이력");
				insertMap.put("requestValue", String.valueOf(paramMap));
				insertMap.put("responseValue", String.valueOf(map));
				insertMap.put("tId", map.get("tId"));
				if((String.valueOf(errorMsg)).equals("") || (String.valueOf(errorMsg) == null) || String.valueOf(errorMsg).length() == 0){
					insertMap.put("resultCode", "SUCCESS");
				}else{
					insertMap.put("resultCode", "ERROR");
				}
				insertMap.put("resultMsg", String.valueOf(errorMsg));
				insertMap.put("sbManagerId", paramMap.get("sbManagerId"));

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		log.debug("WebManagerAttendanceHistController insertManagerAttendanceHist END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 출퇴근 이력 정보 수정
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webmanagerattendancehist/updateManagerAttendanceHist.do")
	public ModelAndView updateManagerAttendanceHist(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebManagerAttendanceHistController updateManagerAttendanceHist START");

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
				paramMap.put("regId", String.valueOf(userMap.get("sbManagerId")));
				paramMap.put("modId", String.valueOf(userMap.get("sbManagerId")));
				map = webManagerAttendanceHistService.updateManagerAttendanceHist(paramMap);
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

				insertMap.put("url", "/webmanagerattendancehist/updateManagerAttendanceHist.do");
				insertMap.put("func", "updateManagerAttendanceHist");
				insertMap.put("funcName", "출퇴근 이력 수정");
				insertMap.put("service", "webManagerAttendanceHistService");
				insertMap.put("serviceName", "출퇴근 이력");
				insertMap.put("requestValue", String.valueOf(paramMap));
				insertMap.put("responseValue", String.valueOf(map));
				insertMap.put("tId", map.get("tId"));
				if((String.valueOf(errorMsg)).equals("") || (String.valueOf(errorMsg) == null) || String.valueOf(errorMsg).length() == 0){
					insertMap.put("resultCode", "SUCCESS");
				}else{
					insertMap.put("resultCode", "ERROR");
				}
				insertMap.put("resultMsg", String.valueOf(errorMsg));
				insertMap.put("sbManagerId", paramMap.get("sbManagerId"));

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		log.debug("WebManagerAttendanceHistController updateManagerAttendanceHist END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}
}