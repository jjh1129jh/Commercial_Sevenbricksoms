package com.sevenbricksoms.service.web.loginlog.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.loginlog.LoginLogSqlMapDAO;
import com.sevenbricksoms.service.web.loginlog.LoginLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;


@Slf4j
@Service("LoginLogService")
public class LoginLogServiceImpl implements LoginLogService{

	@Autowired
	private LoginLogSqlMapDAO loginLogSqlMapDAO;
	
	/**
	 * 접속 로그 등록
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertLoginLog(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("LoginLogServiceImpl insertLoginLog START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("sbUserId      : "+paramMap.get("sbUserId"));
		log.debug("sbManagerId   : "+paramMap.get("sbManagerId"));
		log.debug("sbCompanyId   : "+paramMap.get("sbCompanyId"));
		log.debug("regId         : "+paramMap.get("regId"));
		log.debug("modId         : "+paramMap.get("modId"));

		try{
			boolean check  = true;

			if(true == check){
				
				paramMap.put("sbUserId", paramMap.get("sbUserId"));
				paramMap.put("sbManagerId", paramMap.get("sbManagerId"));
				paramMap.put("sbCompanyId", paramMap.get("sbCompanyId"));
				paramMap.put("regId", paramMap.get("regId"));
				paramMap.put("modId", paramMap.get("modId"));
				paramMap.put("sbLoginLogId", ("LL").concat(String.valueOf(System.currentTimeMillis())));

				loginLogSqlMapDAO.insertLoginLog(paramMap);

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "등록되었습니다.");
			}
		} catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("LoginLogServiceImpl insertLoginLog END");
		return map;
	}

}
