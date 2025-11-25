package com.sevenbricksoms.service.web.webcategoryitem.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webcategoryitem.WebCategoryItemSqlMapDAO;
import com.sevenbricksoms.service.web.webcategoryitem.WebCategoryItemService;
import com.sevenbricksoms.util.ValidationCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service("WebCategoryItemService")
public class WebCategoryItemServiceImpl implements WebCategoryItemService {

	@Autowired
	private WebCategoryItemSqlMapDAO webCategoryItemSqlMapDAO;
	
	/**
	 * 분류 아이템 정보 리스트 조회 (option)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectListCategoryItemOption(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebCategoryItemServiceImpl selectListCategoryItemOption START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("categoryCode     : "+paramMap.get("categoryCode"));
		
		try{
			boolean check = true;

			String categoryCode = String.valueOf(paramMap.get("categoryCode"));

			if(true != ValidationCheckUtil.emptyCheck(categoryCode)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","분류 코드 정보가 없습니다.");
			}
			
			if(true == check) {
				List<Map<String, Object>> listMap = webCategoryItemSqlMapDAO.selectListCategoryItemOption(paramMap);
				
				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("rows",listMap);
			}
			
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebCategoryItemServiceImpl selectListCategoryItemOption END");
		return map;
	}

	/**
	 * 분류 아이템 정보 리스트 조회 (option - LEVEL)
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectListCategoryItemLevelOption(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebCategoryItemServiceImpl selectListCategoryItemLevelOption START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		try{
			boolean check = true;

			if(true == check) {
				// level별 조회
				List<Map<String, Object>> koreanLevelListMap = null;
				List<Map<String, Object>> mathematicsLevelListMap = null;
				List<Map<String, Object>> englishLevelListMap = null;
				for(int i=0; i<3; i++){
					if(0==i){
						// 국어
						paramMap.put("categoryCode", "KOREAN_LEVEL");
						koreanLevelListMap = webCategoryItemSqlMapDAO.selectListCategoryItemOption(paramMap);
					}else if(1==i){
						// 수학
						paramMap.put("categoryCode", "MATHEMATICS_LEVEL");
						mathematicsLevelListMap = webCategoryItemSqlMapDAO.selectListCategoryItemOption(paramMap);
					}else if(2==i){
						// 영어
						paramMap.put("categoryCode", "ENGLISH_LEVEL");
						englishLevelListMap = webCategoryItemSqlMapDAO.selectListCategoryItemOption(paramMap);
					}
				}


				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("koreanLevelList",koreanLevelListMap);
				map.put("mathematicsLevelList",mathematicsLevelListMap);
				map.put("englishLevelList",englishLevelListMap);
			}

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebCategoryItemServiceImpl selectListCategoryItemOption END");
		return map;
	}
}
