package com.sevenbricksoms.controller.web.webcategoryitem;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webcategoryitem.WebCategoryItemService;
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
public class WebCategoryItemController extends ManagerDraftAction{

	@Autowired 
	private WebCategoryItemService webCategoryItemService;

	@Autowired
	private LogHistoryService logHistoryService;

	/**
	 * 분류 아이템 정보 리스트 조회 (option)
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webcategoryitem/selectListCategoryItemOption.do")
	public ModelAndView selectListCategoryItemOption(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
			
		log.debug("WebCategoryItemController selectListCategoryItemOption START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webCategoryItemService.selectListCategoryItemOption(paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0003)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webcategoryitem/selectListCategoryItemOption.do");
					insertMap.put("func", "selectListCategoryItemOption");
					insertMap.put("funcName", "분류 아이템 정보 리스트 조회 (option)");
					insertMap.put("service", "webCategoryItemService");
					insertMap.put("serviceName", "분류 아이템");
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
		log.debug("WebCategoryItemController selectListCategoryItemOption END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 분류 아이템 정보 리스트 조회 (option - LEVEL)
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webcategoryitem/selectListCategoryItemLevelOption.do")
	public ModelAndView selectListCategoryItemLevelOption(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebCategoryItemController selectListCategoryItemLevelOption START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webCategoryItemService.selectListCategoryItemLevelOption(paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);
				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0004)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webcategoryitem/selectListCategoryItemLevelOption.do");
					insertMap.put("func", "selectListCategoryItemLevelOption");
					insertMap.put("funcName", "분류 아이템 정보 리스트 조회 (option - LEVEL)");
					insertMap.put("service", "webCategoryItemService");
					insertMap.put("serviceName", "분류 아이템");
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
		log.debug("WebCategoryItemController selectListCategoryItemLevelOption END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}
}
