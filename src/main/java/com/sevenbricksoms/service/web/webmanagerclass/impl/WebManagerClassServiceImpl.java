package com.sevenbricksoms.service.web.webmanagerclass.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webmanagerclass.WebManagerClassSqlMapDAO;
import com.sevenbricksoms.service.web.webmanagerclass.WebManagerClassService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@Service("WebManagerClassService")
public class WebManagerClassServiceImpl implements WebManagerClassService {

	@Autowired
	private WebManagerClassSqlMapDAO webManagerClassSqlMapDAO;

	/**
	 * 수업 교실 정보 리스트 조회 (List)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectListManagerClass(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassServiceImpl selectListManagerClass START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("start             : "+paramMap.get("start"));
		log.debug("limit             : "+paramMap.get("limit"));

		try{
			List<Map<String, Object>> totalCountListMap = webManagerClassSqlMapDAO.selectTotalManagerClassCount(paramMap);
			List<Map<String, Object>> listMap = webManagerClassSqlMapDAO.selectListManagerClass(paramMap);

			map.put("msgCode", Constants.OK);
			map.put("success","true");
			map.put("totalCount",totalCountListMap.get(0).get("totalCount"));
			map.put("rows",listMap);
			
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassServiceImpl selectListClass END");
		return map;
	}
	
	/**
	 * 수업 교실 정보 상세 조회 (one)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectManagerClass(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassServiceImpl selectClass START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("sbClassId      : "+paramMap.get("sbClassId"));
		
		try{
			boolean check  = true;
			
			if(true == check){
				List<Map<String, Object>> listMap = webManagerClassSqlMapDAO.selectManagerClass(paramMap);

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
