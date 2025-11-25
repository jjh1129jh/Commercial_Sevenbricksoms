package com.sevenbricksoms.service.web.webproduct.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webcoupon.WebCouponSqlMapDAO;
import com.sevenbricksoms.dao.web.webproduct.WebProductSqlMapDAO;
import com.sevenbricksoms.service.web.webproduct.WebProductService;
import com.sevenbricksoms.util.ValidationCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service("WebProductService")
public class WebProductServiceImpl implements WebProductService {

	@Autowired
	private WebProductSqlMapDAO webProductSqlMapDAO;

	@Autowired
	private WebCouponSqlMapDAO webCouponSqlMapDAO;

	/**
	 * 이용권 정보 리스트 조회 (List)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectListProduct(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebProductServiceImpl selectListProduct START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		try{
			List<Map<String, Object>> listMap = webProductSqlMapDAO.selectListProduct(paramMap);

			map.put("msgCode", Constants.OK);
			map.put("success","true");
			map.put("rows",listMap);
			
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebProductServiceImpl selectListProduct END");
		return map;
	}

	/**
	 * 이용권 정보 리스트 조회 (List) (쿠폰)
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectListProductCoupon(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebProductServiceImpl selectListProductCoupon START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("couponNumber    :"+paramMap.get("couponNumber"));

		try{
			boolean check = true;
			String couponNumber        = String.valueOf(paramMap.get("couponNumber"));

			if(true != ValidationCheckUtil.emptyCheck(couponNumber)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","쿠폰이 적용되지 않았습니다.");
			}

			if(true == check){
				List<Map<String, Object>> listMap = webProductSqlMapDAO.selectListProductCoupon(paramMap);
				/*List<Map<String, Object>> listMap2 = webCouponSqlMapDAO.selectCoupon(paramMap);*/

				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("rows",listMap);
				/*map.put("rows2",listMap2);*/
			}

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebProductServiceImpl selectListProductCoupon END");
		return map;
	}
}
