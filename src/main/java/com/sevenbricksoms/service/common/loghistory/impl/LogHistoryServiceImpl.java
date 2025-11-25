package com.sevenbricksoms.service.common.loghistory.impl;

import com.sevenbricksoms.dao.common.loghistory.LogHistorySqlMapDAO;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;


@Slf4j
@Service("LogHistoryService")
public class LogHistoryServiceImpl implements LogHistoryService {

	@Autowired
	private LogHistorySqlMapDAO logHistorySqlMapDAO;
	
	/**
	 * 로그 이력 등록
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertLogHistory(
			HashMap<String, Object> paramMap, HashMap<String, Object> visitLogParamMap) throws Exception{
		log.debug("LogHistoryServiceImpl insertLogHistory START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("url              : "+paramMap.get("url"));
		log.debug("func             : "+paramMap.get("func"));
		log.debug("service          : "+paramMap.get("service"));
		log.debug("requestValue     : "+paramMap.get("requestValue"));
		log.debug("responseValue    : "+paramMap.get("responseValue"));
		log.debug("tId              : "+paramMap.get("tId"));
		log.debug("resultCode       : "+paramMap.get("resultCode"));
		log.debug("resultMsg        : "+paramMap.get("resultMsg"));
		
		try{
			paramMap.put("visitIp", visitLogParamMap.get("visitIp"));
			paramMap.put("visitOriginAgent", visitLogParamMap.get("visitOriginAgent"));
			paramMap.put("visitAgent", visitLogParamMap.get("visitAgent"));
			paramMap.put("visitOs", visitLogParamMap.get("visitOs"));
			paramMap.put("regId", "SYSTEM");
			paramMap.put("modId", "SYSTEM");

            String nmLogHistoryId = ("H").concat(String.valueOf(System.currentTimeMillis()));
            paramMap.put("sbLogHistoryId",nmLogHistoryId);
            logHistorySqlMapDAO.insertLogHistory(paramMap);
			
		} catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("LogHistoryServiceImpl insertLogHistory END");
		return map;
	}

	/**
	 * 로그 이력 등록2
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertLogHistory2(
			HashMap<String, Object> paramMap, HashMap<String, Object> visitLogParamMap) throws Exception{
		log.debug("LogHistoryServiceImpl insertLogHistory2 START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("url              : "+paramMap.get("url"));
		log.debug("func             : "+paramMap.get("func"));
		log.debug("service          : "+paramMap.get("service"));
		log.debug("requestValue     : "+paramMap.get("requestValue"));
		log.debug("responseValue    : "+paramMap.get("responseValue"));
		log.debug("tId              : "+paramMap.get("tId"));
		log.debug("resultCode       : "+paramMap.get("resultCode"));
		log.debug("resultMsg        : "+paramMap.get("resultMsg"));

		try{

			paramMap.put("url", "/loghistory/insertLogHistory2.do");
			paramMap.put("func", "insertLogHistory2");
			paramMap.put("funcName", "로그 히스토리 등록");
			paramMap.put("service", "logHistoryService");
			paramMap.put("serviceName", "로그 히스토리");
			paramMap.put("requestValue", String.valueOf(paramMap));
			paramMap.put("responseValue", String.valueOf(map));
			paramMap.put("tId", map.get("tId"));
			paramMap.put("resultCode", "SUCCESS");
			paramMap.put("resultMsg", "");
			paramMap.put("sbManagerId", paramMap.get("sbManagerId"));
			paramMap.put("sbUserId", paramMap.get("sbUserId"));

			paramMap.put("visitIp", visitLogParamMap.get("visitIp"));
			paramMap.put("visitOriginAgent", visitLogParamMap.get("visitOriginAgent"));
			paramMap.put("visitAgent", visitLogParamMap.get("visitAgent"));
			paramMap.put("visitOs", visitLogParamMap.get("visitOs"));
			paramMap.put("regId", "SYSTEM");
			paramMap.put("modId", "SYSTEM");

            String nmLogHistoryId = ("H").concat(String.valueOf(System.currentTimeMillis()));
            paramMap.put("sbLogHistoryId",nmLogHistoryId);
            logHistorySqlMapDAO.insertLogHistory(paramMap);

		} catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("LogHistoryServiceImpl insertLogHistory2 END");
		return map;
	}

	/**
	 * 로그 이력 등록 (chatController)
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertLogHistoryChat(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("LogHistoryServiceImpl insertLogHistoryChat START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("url              : "+paramMap.get("url"));
		log.debug("func             : "+paramMap.get("func"));
		log.debug("service          : "+paramMap.get("service"));
		log.debug("requestValue     : "+paramMap.get("requestValue"));
		log.debug("responseValue    : "+paramMap.get("responseValue"));
		log.debug("tId              : "+paramMap.get("tId"));
		log.debug("resultCode       : "+paramMap.get("resultCode"));
		log.debug("resultMsg        : "+paramMap.get("resultMsg"));

		try{
			paramMap.put("regId", "SYSTEM");
			paramMap.put("modId", "SYSTEM");

            String nmLogHistoryId = ("H").concat(String.valueOf(System.currentTimeMillis()));
            paramMap.put("sbLogHistoryId",nmLogHistoryId);
            logHistorySqlMapDAO.insertLogHistory(paramMap);

		} catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("LogHistoryServiceImpl insertLogHistoryChat END");
		return map;
	}

}
