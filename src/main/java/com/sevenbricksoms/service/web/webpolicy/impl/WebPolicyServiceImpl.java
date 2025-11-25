package com.sevenbricksoms.service.web.webpolicy.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webpolicy.WebPolicySqlMapDAO;
import com.sevenbricksoms.service.web.webpolicy.WebPolicyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@Service("WebPolicyService")
public class WebPolicyServiceImpl implements WebPolicyService {

	@Autowired
	private WebPolicySqlMapDAO webPolicySqlMapDAO;

	/**
	 * 약관 리스트 조회 (option)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectListPolicyOption(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebPolicyServiceImpl selectListPolicyOption START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();

		try{
			boolean check  = true;
			
			if(true == check){
				List<Map<String, Object>> listMap = webPolicySqlMapDAO.selectListPolicyOption(paramMap);

				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("rows",listMap);
				
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebPolicyServiceImpl selectListPolicyOption END");
		return map;
	}

	/**
	 * 약관 정보 상세 조회 (회원가입)
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectPolicy(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebPolicyServiceImpl selectPolicy START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		try{
			boolean check  = true;

			if(true == check){
				List<Map<String, Object>> listMap = webPolicySqlMapDAO.selectPolicy(paramMap);

				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("rows",listMap);

			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebPolicyServiceImpl selectPolicy END");
		return map;
	}

	/**
	 * 약관 정보 상세 조회2 (결제)
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectPolicy2(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebPolicyServiceImpl selectPolicy2 START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		try{
			boolean check  = true;

			if(true == check){
				List<Map<String, Object>> listMap = webPolicySqlMapDAO.selectPolicy2(paramMap);

				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("rows",listMap);

			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebPolicyServiceImpl selectPolicy2 END");
		return map;
	}

	/**
	 * 약관 정보 상세 조회3 (설정에서 새탭)
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectPolicy3(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebPolicyServiceImpl selectPolicy3 START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		try{
			boolean check  = true;

			if(true == check){
				List<Map<String, Object>> listMap = webPolicySqlMapDAO.selectPolicy3(paramMap);

				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("rows",listMap);

			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebPolicyServiceImpl selectPolicy3 END");
		return map;
	}
}
