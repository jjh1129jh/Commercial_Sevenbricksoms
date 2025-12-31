package com.sevenbricksoms.controller.web.webclassuserrelation;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webclassuserrelation.WebClassUserRelationService;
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
public class WebClassUserRelationController extends ManagerDraftAction{

	@Autowired
	private WebClassUserRelationService webClassUserRelationService;

	@Autowired
	private LogHistoryService logHistoryService;

	/**
	 * 수업 교실, 학생 릴레이션 정보 총 갯수 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webclassuserrelation/selectListClassUserRelationTotalCount.do")
	public ModelAndView selectListClassUserRelationTotalCount(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebClassUserRelationController selectListClassUserRelationTotalCount START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "M");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return null;
			}else{
				map = webClassUserRelationService.selectListClassUserRelationTotalCount(paramMap);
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

					insertMap.put("url", "/webclassuserrelation/selectListClassUserRelationTotalCount.do");
					insertMap.put("func", "selectListClassUserRelationTotalCount");
					insertMap.put("funcName", "수업 교실, 학생 릴레이션 총 갯수 조회");
					insertMap.put("service", "webUserClassService");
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
					insertMap.put("sbUserId", paramMap.get("sbUserId"));

//					logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		log.debug("WebClassUserRelationController selectListClassUserRelationTotalCount END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 리스트 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webclassuserrelation/selectListClassUserRelation.do")
	public ModelAndView selectListClassUserRelation(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebClassUserRelationController selectListClassUserRelation START");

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
				map = webClassUserRelationService.selectListClassUserRelation(paramMap);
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

					insertMap.put("url", "/webclassuserrelation/selectListClassUserRelation.do");
					insertMap.put("func", "selectListClassUserRelation");
					insertMap.put("funcName", "수업 교실, 학생 릴레이션 리스트 조회");
					insertMap.put("service", "webUserClassService");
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
					insertMap.put("sbUserId", paramMap.get("sbUserId"));

//					logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		log.debug("WebClassUserRelationController selectListClassUserRelation END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 학생 입퇴실 내역 리스트 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webclassuserrelation/selectListClassUserRelationUserHist.do")
	public ModelAndView selectListClassUserRelationUserHist(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebClassUserRelationController selectListClassUserRelationUserHist START");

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
				map = webClassUserRelationService.selectListClassUserRelationUserHist(paramMap);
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

					insertMap.put("url", "/webclassuserrelation/selectListClassUserRelationUserHist.do");
					insertMap.put("func", "selectListClassUserRelationUserHist");
					insertMap.put("funcName", "수업 교실, 학생 릴레이션 리스트 조회");
					insertMap.put("service", "webUserClassService");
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
					insertMap.put("sbUserId", paramMap.get("sbUserId"));

					logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		log.debug("WebClassUserRelationController selectListClassUserRelation END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 상세 조회
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webclassuserrelation/selectClassUserRelation.do")
	public ModelAndView selectClassUserRelation(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
			
		log.debug("WebClassUserRelationController selectClassUserRelation START");
		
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
				map = webClassUserRelationService.selectClassUserRelation(paramMap);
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

					insertMap.put("url", "/webclassuserrelation/selectClassUserRelation.do");
					insertMap.put("func", "selectClassUserRelation");
					insertMap.put("funcName", "수업 교실, 학생 릴레이션 상세 조회");
					insertMap.put("service", "webUserClassService");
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
					insertMap.put("sbUserId", paramMap.get("sbUserId"));

//					logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		log.debug("WebClassUserRelationController selectClassUserRelation END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 종료 확인 (END_YN)
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webclassuserrelation/selectClassUserRelationEndYnCheck.do")
	public ModelAndView selectClassUserRelationEndYnCheck(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebClassUserRelationController selectClassUserRelationEndYnCheck START");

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
				map = webClassUserRelationService.selectClassUserRelationEndYnCheck(paramMap);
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
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webclassuserrelation/selectClassUserRelationEndYnCheck.do");
				insertMap.put("func", "selectClassUserRelationEndYnCheck");
				insertMap.put("funcName", "종료 확인 (END_YN)");
				insertMap.put("service", "webUserClassService");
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
				insertMap.put("sbUserId", paramMap.get("sbUserId"));

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		log.debug("WebClassUserRelationController selectClassUserRelationEndYnCheck END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**	
	 * 수업 교실, 학생 릴레이션 정보 등록
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webclassuserrelation/insertClassUserRelation.do")
	public ModelAndView insertClassUserRelation(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
				
		log.debug("WebClassUserRelationController insertClassUserRelation START");
		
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
				paramMap.put("parentName", String.valueOf(userMap.get("parentName")));
				paramMap.put("regId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
				map = webClassUserRelationService.insertClassUserRelation(paramMap);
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

				insertMap.put("url", "/webclassuserrelation/insertClassUserRelation.do");
				insertMap.put("func", "insertClassUserRelation");
				insertMap.put("funcName", "수업 교실, 학생 릴레이션 등록");
				insertMap.put("service", "webClassUserRelationService");
				insertMap.put("serviceName", "수업 교실, 학생 릴레이션");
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
		log.debug("WebClassUserRelationController insertClassUserRelation END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 수정
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webclassuserrelation/updateClassUserRelation.do")
	public ModelAndView updateClassUserRelation(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
				
		log.debug("WebClassUserRelationController updateClassUserRelation START");
		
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
				map = webClassUserRelationService.updateClassUserRelation(paramMap);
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

				insertMap.put("url", "/webclassuserrelation/updateClassUserRelation.do");
				insertMap.put("func", "updateClassUserRelation");
				insertMap.put("funcName", "수업 교실, 학생 릴레이션 수정");
				insertMap.put("service", "webClassUserRelationService");
				insertMap.put("serviceName", "수업 교실, 학생 릴레이션");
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
		log.debug("WebClassUserRelationController updateClassUserRelation END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}
}
