package com.sevenbricksoms.service.api.ebsapi.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.api.ebsapi.EbsApiSqlMapDAO;
import com.sevenbricksoms.service.api.ebsapi.EbsApiService;
import com.sevenbricksoms.util.ValidationCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service("EbsApiService")
public class EbsApiServiceImpl implements EbsApiService{

	@Autowired
	private EbsApiSqlMapDAO ebsApiSqlMapDAO;

	/**
	 * 토큰 체크
	 *
	 * @param paramMap
	 * @param authorization
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> selectTokenCheck(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("EbsApiServiceImpl selectTokenCheck START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("token          : "+paramMap.get("token"));

		try{
			boolean check = true;

			String token  = String.valueOf(paramMap.get("token"));

			if(true != ValidationCheckUtil.emptyCheck(token)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","토큰 정보가 없습니다.");
			}

			if(true == check){
				List<Map<String, Object>> listMap = ebsApiSqlMapDAO.selectTokenCheck(paramMap);
				int listMapSize = listMap.size();

				if(1==listMapSize){
					String timeDiffYn = String.valueOf(listMap.get(0).get("timeDiffYn"));

					if(("Y").equals(timeDiffYn)){
						map.put("checkYn", "Y");

						map.put("sbUserId", listMap.get(0).get("sbUserId"));
						map.put("sbCompanyId", listMap.get(0).get("sbCompanyId"));
						map.put("loginId", listMap.get(0).get("loginId"));
						map.put("userName", listMap.get(0).get("userName"));
						map.put("levelTestYn", listMap.get(0).get("levelTestYn"));
						map.put("firstLoginYn", listMap.get(0).get("firstLoginYn"));
						map.put("userType", listMap.get(0).get("userType"));
					}else{
						map.put("checkYn", "N");
					}
				}else{
					map.put("checkYn", "N");
				}

				map.put("rows", listMap);
			}

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		log.debug("EbsApiServiceImpl selectTokenCheck END");
		return map;
	}
}
