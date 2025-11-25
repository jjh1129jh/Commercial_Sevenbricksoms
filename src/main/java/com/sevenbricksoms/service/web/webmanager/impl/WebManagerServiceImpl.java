package com.sevenbricksoms.service.web.webmanager.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webmanager.WebManagerSqlMapDAO;
import com.sevenbricksoms.service.web.webmanager.WebManagerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@Service("WebManagerService")
public class WebManagerServiceImpl implements WebManagerService {

	@Autowired
	private WebManagerSqlMapDAO webManagerSqlMapDAO;
	
	/**
	 * 수업 교실 정보 상세 조회 (one)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectManager(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassServiceImpl selectClass START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("sbManagerId      : "+paramMap.get("sbManagerId"));
		
		try{
			boolean check  = true;
			
			if(true == check){
				List<Map<String, Object>> listMap = webManagerSqlMapDAO.selectManager(paramMap);

				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("rows",listMap);
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassServiceImpl selectClass END");
		return map;
	}
}
