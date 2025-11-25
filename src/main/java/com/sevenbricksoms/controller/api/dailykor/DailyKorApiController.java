package com.sevenbricksoms.controller.api.dailykor;

import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.api.dailykor.DailyKorApiService;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.util.HttpUtil;
import com.sevenbricksoms.util.RequestLogUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;


@Slf4j
@Controller
public class DailyKorApiController extends ManagerDraftAction{

	@Autowired
	private DailyKorApiService dailyKorApiService;

	@Autowired
	private LogHistoryService logHistoryService;

	/**
	 * <b>학습이력 조회</b>
	 * 페이지 처리 없음 
	 * request: 
	 * response : msgCode, msgDesc		
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/user/learning-progress",method=RequestMethod.POST,produces="application/json;charset=utf8")
	@ResponseBody
	public HashMap<String, Object> selectListChatClassUserRelationDailyKor(HttpServletRequest request, HttpServletResponse response, @RequestHeader("authorization") String authorization) {
			
		log.debug("DailyKorApiController selectListChatClassUserRelationDailyKor START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = dailyKorApiService.selectListChatClassUserRelationDailyKor(paramMap, authorization);
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/user/learning-progress");
				insertMap.put("func", "selectListChatClassUserRelationDailyKor");
				insertMap.put("funcName", "학습이력 조회");
				insertMap.put("service", "dailyKorApiService");
				insertMap.put("serviceName", "매일국어 API");
				insertMap.put("requestValue", String.valueOf(paramMap));
				insertMap.put("responseValue", String.valueOf(map));
				insertMap.put("tId", map.get("tId"));
				if((String.valueOf(errorMsg)).equals("") || (String.valueOf(errorMsg) == null) || String.valueOf(errorMsg).length() == 0){
					insertMap.put("resultCode", "SUCCESS");
				}else{
					insertMap.put("resultCode", "ERROR");
				}
				insertMap.put("resultMsg", String.valueOf(errorMsg));
//				insertMap.put("sbUserId", paramMap.get("sbUserId"));

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	
		log.debug("DailyKorApiController selectListChatClassUserRelationDailyKor END");
		
		return map;
	}

	/**
	 * <b>사용자 등록</b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/user/register",method=RequestMethod.POST,produces="application/json;charset=utf8")
	@ResponseBody
	public HashMap<String, Object> insertUserDailyKor(HttpServletRequest request, HttpServletResponse response, @RequestHeader("authorization") String authorization) {

		log.debug("DailyKorApiController insertUserDailyKor START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = dailyKorApiService.insertUserDailyKor(paramMap, authorization);
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/user/register");
				insertMap.put("func", "insertUserDailyKor");
				insertMap.put("funcName", "사용자 등록");
				insertMap.put("service", "dailyKorApiService");
				insertMap.put("serviceName", "매일국어 API");
				insertMap.put("requestValue", String.valueOf(paramMap));
				insertMap.put("responseValue", String.valueOf(map));
				insertMap.put("tId", map.get("tId"));
				if((String.valueOf(errorMsg)).equals("") || (String.valueOf(errorMsg) == null) || String.valueOf(errorMsg).length() == 0){
					insertMap.put("resultCode", "SUCCESS");
				}else{
					insertMap.put("resultCode", "ERROR");
				}
				insertMap.put("resultMsg", String.valueOf(errorMsg));
//				insertMap.put("sbUserId", paramMap.get("sbUserId"));

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		log.debug("DailyKorApiController insertUserDailyKor END");

		return map;
	}

	/**
	 * <b>토큰 발급</b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/token",method=RequestMethod.POST,produces="application/json;charset=utf8")
	@ResponseBody
	public HashMap<String, Object> insertTokenHist(HttpSession session, HttpServletRequest request, HttpServletResponse response, @RequestHeader("authorization") String authorization) {

		log.debug("DailyKorApiController insertTokenHist START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = dailyKorApiService.insertTokenHist(paramMap, authorization);
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/token");
				insertMap.put("func", "insertTokenHist");
				insertMap.put("funcName", "토큰 발급");
				insertMap.put("service", "dailyKorApiService");
				insertMap.put("serviceName", "매일국어 API");
				insertMap.put("requestValue", String.valueOf(paramMap));
				insertMap.put("responseValue", String.valueOf(map));
				insertMap.put("tId", map.get("tId"));
				if((String.valueOf(errorMsg)).equals("") || (String.valueOf(errorMsg) == null) || String.valueOf(errorMsg).length() == 0){
					insertMap.put("resultCode", "SUCCESS");
				}else{
					insertMap.put("resultCode", "ERROR");
				}
				insertMap.put("resultMsg", String.valueOf(errorMsg));
//				insertMap.put("sbUserId", paramMap.get("sbUserId"));

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		log.debug("DailyKorApiController insertTokenHist END");

		return map;
	}

	/**
	 * <b>서비스 기간 중지</b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/user/stop-service",method=RequestMethod.POST,produces="application/json;charset=utf8")
	@ResponseBody
	public HashMap<String, Object> updateUserServiceDateN(HttpSession session, HttpServletRequest request, HttpServletResponse response, @RequestHeader("authorization") String authorization) {

		log.debug("DailyKorApiController updateUserServiceDateN START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = dailyKorApiService.updateUserServiceDateN(paramMap, authorization);
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/user/stop-service");
				insertMap.put("func", "updateUserServiceDateN");
				insertMap.put("funcName", "서비스 기간 중지");
				insertMap.put("service", "dailyKorApiService");
				insertMap.put("serviceName", "매일국어 API");
				insertMap.put("requestValue", String.valueOf(paramMap));
				insertMap.put("responseValue", String.valueOf(map));
				insertMap.put("tId", map.get("tId"));
				if((String.valueOf(errorMsg)).equals("") || (String.valueOf(errorMsg) == null) || String.valueOf(errorMsg).length() == 0){
					insertMap.put("resultCode", "SUCCESS");
				}else{
					insertMap.put("resultCode", "ERROR");
				}
				insertMap.put("resultMsg", String.valueOf(errorMsg));
//				insertMap.put("sbUserId", paramMap.get("sbUserId"));

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		log.debug("DailyKorApiController updateUserServiceDateN END");

		return map;
	}

	/**
	 * <b>서비스 기간 재시작</b>
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/user/restart-service",method=RequestMethod.POST,produces="application/json;charset=utf8")
	@ResponseBody
	public HashMap<String, Object> updateUserServiceDateY(HttpSession session, HttpServletRequest request, HttpServletResponse response, @RequestHeader("authorization") String authorization) {

		log.debug("DailyKorApiController updateUserServiceDateY START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();

		StringBuffer errorMsg = new StringBuffer();

		try{
			map = dailyKorApiService.updateUserServiceDateY(paramMap, authorization);
		}catch(Exception e){
			e.printStackTrace();
			errorMsg.append(e);
		}finally {

			try {
				HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

				insertMap.put("url", "/user/restart-service");
				insertMap.put("func", "updateUserServiceDateY");
				insertMap.put("funcName", "서비스 기간 재시작");
				insertMap.put("service", "dailyKorApiService");
				insertMap.put("serviceName", "매일국어 API");
				insertMap.put("requestValue", String.valueOf(paramMap));
				insertMap.put("responseValue", String.valueOf(map));
				insertMap.put("tId", map.get("tId"));
				if((String.valueOf(errorMsg)).equals("") || (String.valueOf(errorMsg) == null) || String.valueOf(errorMsg).length() == 0){
					insertMap.put("resultCode", "SUCCESS");
				}else{
					insertMap.put("resultCode", "ERROR");
				}
				insertMap.put("resultMsg", String.valueOf(errorMsg));
//				insertMap.put("sbUserId", paramMap.get("sbUserId"));

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		log.debug("DailyKorApiController updateUserServiceDateY END");

		return map;
	}
}
