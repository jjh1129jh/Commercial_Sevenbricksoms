package com.sevenbricksoms.controller.web.webrtcapiutil;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webrtcapiutil.WebRTCApiUtilService;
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
public class WebRTCApiUtilController extends ManagerDraftAction{

	@Autowired
	private WebRTCApiUtilService webRTCApiUtilService;

	@Autowired
	private LogHistoryService logHistoryService;
	
	/**
	 * 방 리스트 조회
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webrtcapiutil/selectListRoom.do")
	public ModelAndView selectListRoom(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
			
		log.debug("WebRTCApiUtilController selectListRoom START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webRTCApiUtilService.selectListRoom(paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);

				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0034)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webrtcapiutil/selectListRoom.do");
					insertMap.put("func", "selectListRoom");
					insertMap.put("funcName", "webRTC 방 리스트 조회");
					insertMap.put("service", "webRTCApiUtilService");
					insertMap.put("serviceName", "webRTC");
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
		log.debug("WebRTCApiUtilController selectListRoom END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 송출 사용자 리스트 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webrtcapiutil/selectListBroadcastsUser.do")
	public ModelAndView selectListBroadcastsUser(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebRTCApiUtilController selectListBroadcastsUser START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webRTCApiUtilService.selectListBroadcastsUser(paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);

				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0034)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webrtcapiutil/selectListBroadcastsUser.do");
					insertMap.put("func", "selectListBroadcastsUser");
					insertMap.put("funcName", "webRTC 송출 사용자 리스트 조회");
					insertMap.put("service", "webRTCApiUtilService");
					insertMap.put("serviceName", "webRTC");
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
		log.debug("WebRTCApiUtilController selectListBroadcastsUser END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 방 리스트 & 송출 사용자 리스트 조회
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webrtcapiutil/selectListRoomBroadcastsUser.do")
	public ModelAndView selectListRoomBroadcastsUser(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebRTCApiUtilController selectListRoomBroadcastsUser START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webRTCApiUtilService.selectListRoomBroadcastsUser(paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);

				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0034)");
				}

				try {
					HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
					HashMap<String, Object> insertMap = new HashMap<String, Object>();

					insertMap.put("url", "/webrtcapiutil/selectListRoomBroadcastsUser.do");
					insertMap.put("func", "selectListRoomBroadcastsUser");
					insertMap.put("funcName", "webRTC 방 리스트 & 송출 사용자 리스트 조회");
					insertMap.put("service", "webRTCApiUtilService");
					insertMap.put("serviceName", "webRTC");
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
		log.debug("WebRTCApiUtilController selectListRoomBroadcastsUser END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

	/**
	 * 송출 사용자 제거
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webrtcapiutil/deleteBroadcastsUser.do")
	public ModelAndView deleteBroadcastsUser(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebRTCApiUtilController deleteBroadcastsUser START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = webRTCApiUtilService.deleteBroadcastsUser(paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			errorMsg.append(e);
		}finally {
			if(Constants.OK == map.get("msgCode")) {

			}else{
				map.put("msgCode", Constants.FAIL);
				map.put("success", false);

				if(null == map.get("msgDesc") || ("").equals(map.get("msgDesc"))) {
					map.put("msgDesc","정상적으로 수행되지 않았습니다. (E0034)");
				}
			}

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/webrtcapiutil/deleteBroadcastsUser.do");
				insertMap.put("func", "deleteBroadcastsUser");
				insertMap.put("funcName", "송출 사용자 제거");
				insertMap.put("service", "webRTCApiUtilService");
				insertMap.put("serviceName", "webRTC");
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
		log.debug("WebRTCApiUtilController deleteBroadcastsUser END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}

}
