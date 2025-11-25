package com.sevenbricksoms.controller.web.webphoneauth;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webphoneauth.WebPhoneAuthService;
import com.sevenbricksoms.util.HttpUtil;
import com.sevenbricksoms.util.RequestLogUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;

@Slf4j
@Controller
public class WebPhoneAuthController {

	@Autowired 
	private WebPhoneAuthService webPhoneAuthService;

	@Autowired
	private LogHistoryService logHistoryService;

	/**
	 * <b>휴대폰 인증 확인</b>
	 * request: 
	 * response : msgCode, msgDesc		
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webphoneauth/selectPhoneAuthCheck.do")
	public ModelAndView selectPhoneAuthCheck(HttpServletRequest request, HttpServletResponse response) {
		log.debug("WebPhoneAuthController selectPhoneAuthCheck START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webPhoneAuthService.selectPhoneAuthCheck(paramMap);
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0042)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webphoneauth/selectPhoneAuthCheck.do");
					insertMap.put("func", "selectPhoneAuthCheck");
					insertMap.put("funcName", "휴대폰 인증 확인");
					insertMap.put("service", "webPhoneAuthService");
					insertMap.put("serviceName", "휴대폰 인증");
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
		log.debug("WebPhoneAuthController selectPhoneAuthCheck END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	
	/**
	 * <b>인증번호 등록 </b>
	 * request: 
	 * response : msgCode, msgDesc		
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webphoneauth/insertPhoneAuth.do")
	public ModelAndView insertPhoneAuth(HttpServletRequest request, HttpServletResponse response) {
		log.debug("WebPhoneAuthController insertPhoneAuth START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webPhoneAuthService.insertPhoneAuth(paramMap);
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0043)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webphoneauth/insertPhoneAuth.do");
				insertMap.put("func", "insertPhoneAuth");
				insertMap.put("funcName", "인증번호 등록");
				insertMap.put("service", "webPhoneAuthService");
				insertMap.put("serviceName", "인증번호");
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
		log.debug("WebPhoneAuthController insertPhoneAuth END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}
}
