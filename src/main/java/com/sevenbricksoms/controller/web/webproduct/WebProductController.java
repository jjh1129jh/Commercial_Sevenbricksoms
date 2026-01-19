package com.sevenbricksoms.controller.web.webproduct;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webproduct.WebProductService;
import com.sevenbricksoms.service.web.webuserfreetrial.WebUserFreeTrialService;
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
public class WebProductController extends ManagerDraftAction{

	@Autowired 
	private WebProductService webProductService;

    @Autowired
    private WebUserFreeTrialService webUserFreeTrialService;

	@Autowired
	private LogHistoryService logHistoryService;

	/**
	 * 이용권 정보 리스트 조회
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webproduct/selectListProduct.do")
	public ModelAndView selectListProduct(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
			
		log.debug("WebProductController selectListProduct START");

        HashMap<String, Object> userMap = new HashMap<String, Object>();
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
            // TODO : 인스타그램 공구용
            String promotionYn = "N";
            /*userMap = webCheckTokenLogin(session, request, "U");

            if (userMap != null && userMap.get("sbUserId") != null) {
                paramMap.put("sbUserId", userMap.get("sbUserId"));

                if (webUserFreeTrialService.promotionCheck(paramMap)) {
                    promotionYn = "Y";
                }
            }*/

            paramMap.put("promotionYn", promotionYn);

			map = webProductService.selectListProduct(paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0061)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webproduct/selectListProduct.do");
					insertMap.put("func", "selectListProduct");
					insertMap.put("funcName", "이용권 정보 리스트 조회");
					insertMap.put("service", "webProductService");
					insertMap.put("serviceName", "이용권");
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
		log.debug("WebProductController selectListProduct END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 이용권 정보 리스트 조회 (쿠폰)
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webproduct/selectListProductCoupon.do")
	public ModelAndView selectListProductCoupon(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebProductController selectListProductCoupon START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webProductService.selectListProductCoupon(paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0061)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webproduct/selectListProductCoupon.do");
					insertMap.put("func", "selectListProductCoupon");
					insertMap.put("funcName", "이용권 정보 리스트 조회 (쿠폰)");
					insertMap.put("service", "webProductService");
					insertMap.put("serviceName", "이용권");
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
		log.debug("WebProductController selectListProductCoupon END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

}
