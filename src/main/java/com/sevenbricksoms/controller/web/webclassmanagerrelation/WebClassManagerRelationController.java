package com.sevenbricksoms.controller.web.webclassmanagerrelation;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.web.webclassmanagerrelation.WebClassManagerRelationService;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.util.HttpUtil;
import com.sevenbricksoms.util.RequestLogUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;


@Slf4j
@Controller
public class WebClassManagerRelationController extends ManagerDraftAction{

	@Autowired
	private WebClassManagerRelationService webClassManagerRelationService;

	@Autowired
	private LogHistoryService logHistoryService;
	
	/**
	 * 수업 교실, 선생님 릴레이션 정보 리스트 조회
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webclassmanagerrelation/selectListClassManagerRelation.do")
	public ModelAndView selectListClassManagerRelation(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
			
		log.debug("WebClassManagerRelationController selectListClassManagerRelation START");
		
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
				map = webClassManagerRelationService.selectListClassManagerRelation(paramMap);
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

					insertMap.put("url", "/webclassmanagerrelation/selectListClassManagerRelation.do");
					insertMap.put("func", "selectListClassManagerRelation");
					insertMap.put("funcName", "수업 교실, 선생님 릴레이션 리스트 조회");
					insertMap.put("service", "webManagerClassService");
					insertMap.put("serviceName", "수업 교실, 선생님 릴레이션 ");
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
		log.debug("WebClassManagerRelationController selectListClassManagerRelation END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 수업 교실, 선생님 릴레이션 정보 상세 조회
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webclassmanagerrelation/selectClassManagerRelation.do")
	public ModelAndView selectClassManagerRelation(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
			
		log.debug("WebClassManagerRelationController selectClassManagerRelation START");
		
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
				map = webClassManagerRelationService.selectClassManagerRelation(paramMap);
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

					insertMap.put("url", "/webclassmanagerrelation/selectClassManagerRelation.do");
					insertMap.put("func", "selectClassManagerRelation");
					insertMap.put("funcName", "수업 교실, 선생님 릴레이션 상세 조회");
					insertMap.put("service", "webManagerClassService");
					insertMap.put("serviceName", "수업 교실, 선생님 릴레이션 ");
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
		log.debug("WebClassManagerRelationController selectClassManagerRelation END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 종료 확인 (END_YN)
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webclassmanagerrelation/selectClassManagerRelationEndYnCheck.do")
	public ModelAndView selectClassManagerRelationEndYnCheck(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebClassManagerRelationController selectClassManagerRelationEndYnCheck START");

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
				map = webClassManagerRelationService.selectClassManagerRelationEndYnCheck(paramMap);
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

					insertMap.put("url", "/webclassmanagerrelation/selectClassManagerRelationEndYnCheck.do");
					insertMap.put("func", "selectClassManagerRelationEndYnCheck");
					insertMap.put("funcName", "종료 확인 (END_YN)");
					insertMap.put("service", "webManagerClassService");
					insertMap.put("serviceName", "수업 교실, 학생 릴레이션 ");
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
		log.debug("WebClassManagerRelationController selectClassManagerRelationEndYnCheck END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**	
	 * 수업 교실, 선생님 릴레이션 정보 등록
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webclassmanagerrelation/insertClassManagerRelation.do")
	public ModelAndView insertClassManagerRelation(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
				
		log.debug("WebClassManagerRelationController insertClassManagerRelation START");
		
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
				paramMap.put("regId", String.valueOf(userMap.get("sbManagerId")));
				paramMap.put("modId", String.valueOf(userMap.get("sbManagerId")));
				map = webClassManagerRelationService.insertClassManagerRelation(paramMap);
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

				insertMap.put("url", "/webclassmanagerrelation/insertClassManagerRelation.do");
				insertMap.put("func", "insertClassManagerRelation");
				insertMap.put("funcName", "수업 교실, 선생님 릴레이션 등록");
				insertMap.put("service", "webClassManagerRelationService");
				insertMap.put("serviceName", "수업 교실, 선생님 릴레이션");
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
		log.debug("WebClassManagerRelationController insertClassManagerRelation END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 수업 교실, 선생님 릴레이션 정보 수정
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webclassmanagerrelation/updateClassManagerRelation.do")
	public ModelAndView updateClassManagerRelation(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
				
		log.debug("WebClassManagerRelationController updateClassManagerRelation START");
		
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
				paramMap.put("regId", String.valueOf(userMap.get("sbManagerId")));
				paramMap.put("modId", String.valueOf(userMap.get("sbManagerId")));
				map = webClassManagerRelationService.updateClassManagerRelation(paramMap);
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

				insertMap.put("url", "/webclassmanagerrelation/updateClassManagerRelation.do");
				insertMap.put("func", "updateClassManagerRelation");
				insertMap.put("funcName", "수업 교실, 선생님 릴레이션 수정");
				insertMap.put("service", "webClassManagerRelationService");
				insertMap.put("serviceName", "수업 교실, 선생님 릴레이션");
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
		log.debug("WebClassManagerRelationController updateClassManagerRelation END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 입실중인 선생님 로그아웃
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webclassmanagerrelation/updateClassManagerRelationLogout.do")
	public ModelAndView updateClassManagerRelationLogout(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebClassManagerRelationController updateClassManagerRelationLogout START");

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
				paramMap.put("regId", String.valueOf(userMap.get("sbManagerId")));
				paramMap.put("modId", String.valueOf(userMap.get("sbManagerId")));
				map = webClassManagerRelationService.updateClassManagerRelationLogout(paramMap);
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

				insertMap.put("url", "/webclassmanagerrelation/updateClassManagerRelationLogout.do");
				insertMap.put("func", "updateClassManagerRelationLogout");
				insertMap.put("funcName", "입실중인 선생님 로그아웃");
				insertMap.put("service", "webClassManagerRelationService");
				insertMap.put("serviceName", "수업 교실, 선생님 릴레이션");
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
		log.debug("WebClassManagerRelationController updateClassManagerRelationLogout END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}
}
