package com.sevenbricksoms.controller.web.webpaymenthist;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webpaymenthist.WebPaymentHistService;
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
public class WebPaymentHistController extends ManagerDraftAction{

	@Autowired
	private WebPaymentHistService webPaymentHistService;

	@Autowired
	private LogHistoryService logHistoryService;

	/**
	 * 결제이력 리스트 화면으로 이동.
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpaymenthist/selectListPaymentHistIntro.do")
	public String  selectListPaymentHistIntro(HttpSession session,HttpServletRequest request) {

		log.debug("WebPaymentHistController  selectListPaymentHistIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				if(("N").equals(String.valueOf(userMap.get("tokenYn")))){
					return "/web/login/logout";
				}else{
					return "/web/login/tokenLogout";
				}
			}
		}catch (Exception e) {
			e.printStackTrace();
			return "/web/login/logout";
		}
		log.debug("WebPaymentHistController  selectListPaymentHistIntro END");
		return "/web/paymenthist/paymentHistSelectList";
	}

	/**
	 * 결제이력 리스트 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpaymenthist/selectListPaymentHist.do")
	public ModelAndView selectListPaymentHist(HttpSession session, HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebPaymentHistController selectListPaymentHist START");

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
				map = webPaymentHistService.selectListPaymentHist(paramMap);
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0038)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webpaymenthist/selectListPaymentHist.do");
					insertMap.put("func", "selectListPaymentHist");
					insertMap.put("funcName", "결제이력 리스트 조회");
					insertMap.put("service", "webPaymentHistService");
					insertMap.put("serviceName", "결제이력");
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
		log.debug("WebPaymentHistController selectListPaymentHist END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 모바일 결제완료 화면으로 이동.
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpaymenthist/selectPaymentHistCompleteMobileIntro.do")
	public String  selectPaymentHistCompleteMobileIntro(HttpSession session,HttpServletRequest request) {

		log.debug("WebPaymentHistController  selectPaymentHistCompleteMobileIntro START");

		log.debug("WebPaymentHistController  selectPaymentHistCompleteMobileIntro END");
		return "/web/paymenthist/paymentHistCompleteMobileSelect";
	}

	/**
	 * 모바일 결제완료 API 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpaymenthist/selectPaymentHistCompleteMobile.do")
	public ModelAndView selectPaymentHistCompleteMobile(HttpSession session, HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebPaymentHistController selectPaymentHistCompleteMobile START");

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
				map = webPaymentHistService.selectPaymentHistCompleteMobile(paramMap);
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0038)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webpaymenthist/selectPaymentHistCompleteMobile.do");
				insertMap.put("func", "selectPaymentHistCompleteMobile");
				insertMap.put("funcName", "모바일 결제완료 API 조회");
				insertMap.put("service", "webPaymentHistService");
				insertMap.put("serviceName", "결제이력");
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
		log.debug("WebPaymentHistController selectPaymentHistCompleteMobile END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 결제이력 등록 화면으로 이동.
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpaymenthist/insertPaymentHistIntro.do")
	public String  insertPaymentHistIntro(HttpSession session,HttpServletRequest request) {

		log.debug("WebPaymentHistController  insertPaymentHistIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				if(("N").equals(String.valueOf(userMap.get("tokenYn")))){
					return "/web/login/logout";
				}else{
					return "/web/login/tokenLogout";
				}
			}
		}catch (Exception e) {
			e.printStackTrace();
			return "/web/login/logout";
		}
		log.debug("WebPaymentHistController  insertPaymentHistIntro END");
		return "/web/paymenthist/paymentHistInsert";
	}

	/**
	 * 결제이력 등록 화면으로 이동. (할인 결제 페이지)
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpaymenthist/insertPaymentHistCouponIntro.do")
	public String  insertPaymentHistCouponIntro(HttpSession session,HttpServletRequest request) {

		log.debug("WebPaymentHistController  insertPaymentHistCouponIntro START");

		log.debug("WebPaymentHistController  insertPaymentHistCouponIntro END");
		return "/web/paymenthist/paymentHistCouponInsert";
	}

	/**
	 * <b>결제이력 등록</b>
	 * 페이지 처리 없음 
	 * request: 
	 * response : msgCode, msgDesc		
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webpaymenthist/insertPaymentHist.do")
	public ModelAndView insertPaymentHist(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {
			
		log.debug("WebPaymentHistController insertPaymentHist START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();
	
		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);

				map.put("msgDesc","로그인 후 다시 시도해주시기 바랍니다.");
				map.put("loginUrl", "/weblogin/loginIntro.do");
			}else{
				paramMap.put("regId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("sbCompanyId", String.valueOf(userMap.get("sbCompanyId")));
				paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
				map = webPaymentHistService.insertPaymentHist(paramMap);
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0039)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webpaymenthist/insertPaymentHist.do");
				insertMap.put("func", "insertPaymentHist");
				insertMap.put("funcName", "결제이력 등록");
				insertMap.put("service", "webPaymentHistService");
				insertMap.put("serviceName", "결제이력");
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
		log.debug("WebPaymentHistController insertPaymentHist END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * <b>결제이력 등록 (쿠폰)</b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpaymenthist/insertPaymentHistCoupon.do")
	public ModelAndView insertPaymentHistCoupon(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebPaymentHistController insertPaymentHistCoupon START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				map.put("msgCode", Constants.FAIL_ACCOUNT_NULL);
				map.put("success", false);

				map.put("msgDesc","로그인 페이지로 이동합니다.");
				map.put("returnUrl", "/weblogin/loginIntro.do");
			}else{
				paramMap.put("regId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("modId", String.valueOf(userMap.get("sbUserId")));
				paramMap.put("sbCompanyId", String.valueOf(userMap.get("sbCompanyId")));
				paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
				map = webPaymentHistService.insertPaymentHist(paramMap);
			}
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				/*map.put("msgCode", Constants.FAIL);
				map.put("success", false);

				if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
					map.put("msgCode", Constants.FAIL_ACCOUNT_NULL);
					map.put("msgDesc","로그인 후 다시 시도해주시기 바랍니다.");
                    if(("N").equals(String.valueOf(userMap.get("tokenYn")))){
                        map.put("returnUrl", "/weblogin/logout.do");
                    }else{
						map.put("returnUrl", "/weblogin/tokenLogout.do");
                    }
                }*/

				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0040)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webpaymenthist/insertPaymentHistCoupon.do");
				insertMap.put("func", "insertPaymentHistCoupon");
				insertMap.put("funcName", "결제이력 등록 (쿠폰)");
				insertMap.put("service", "webPaymentHistService");
				insertMap.put("serviceName", "결제이력");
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
		log.debug("WebPaymentHistController insertPaymentHistCoupon END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * <b>결제이력 수정</b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webpaymenthist/updatePaymentHist.do")
	public ModelAndView updatePaymentHist(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebPaymentHistController updatePaymentHist START");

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
				map = webPaymentHistService.updatePaymentHist(paramMap);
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
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0041)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webpaymenthist/updatePaymentHist.do");
				insertMap.put("func", "updatePaymentHist");
				insertMap.put("funcName", "결제이력 수정");
				insertMap.put("service", "webPaymentHistService");
				insertMap.put("serviceName", "결제이력");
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
		log.debug("WebPaymentHistController updatePaymentHist END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

}