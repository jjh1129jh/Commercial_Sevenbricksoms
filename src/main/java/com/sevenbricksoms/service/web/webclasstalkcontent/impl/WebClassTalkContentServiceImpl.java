package com.sevenbricksoms.service.web.webclasstalkcontent.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webclasstalkcontent.WebClassTalkContentSqlMapDAO;
import com.sevenbricksoms.service.web.webclasstalkcontent.WebClassTalkContentService;
import com.sevenbricksoms.util.ValidationCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@Service("WebClassTalkContentService")
public class WebClassTalkContentServiceImpl implements WebClassTalkContentService{

	@Autowired
	private WebClassTalkContentSqlMapDAO webClassTalkContentSqlMapDAO;

	/**
	 * 수업 교실, 학생 릴레이션 정보 리스트 조회 (List)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectListClassTalkContent(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassTalkContentServiceImpl selectListClassTalkContent START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("sbUserId  : "+paramMap.get("sbUserId"));
		log.debug("start     : "+paramMap.get("start"));
		log.debug("limit     : "+paramMap.get("limit"));
		log.debug("type      : "+paramMap.get("type"));

		try{

			List<Map<String, Object>> listMap = webClassTalkContentSqlMapDAO.selectListClassTalkContent(paramMap);

			map.put("msgCode", Constants.OK);
			map.put("success","true");
			map.put("rows",listMap);
			
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassTalkContentServiceImpl selectListClassTalkContent END");
		return map;
	}

	/**
	 * 수업 교실, 학생 릴레이션 정보 등록
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertClassTalkContent(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebClassTalkContentServiceImpl insertClassTalkContent START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("chatClassTalkId  : "+paramMap.get("chatClassTalkId"));
		log.debug("sbManagerId      : "+paramMap.get("sbManagerId"));
		log.debug("sbUserId         : "+paramMap.get("sbUserId"));
		log.debug("sendId           : "+paramMap.get("sendId"));
		log.debug("type             : "+paramMap.get("type"));
		log.debug("content          : "+paramMap.get("content"));
		log.debug("chatType         : "+paramMap.get("chatType"));

		try{
			boolean check  = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String chatClassTalkId    = String.valueOf(paramMap.get("chatClassTalkId"));
			String sbManagerId        = String.valueOf(paramMap.get("sbManagerId"));
			String sbUserId           = String.valueOf(paramMap.get("sbUserId"));
			String sendId             = String.valueOf(paramMap.get("sendId"));
			String content            = String.valueOf(paramMap.get("content"));
			String chatType           = String.valueOf(paramMap.get("chatType"));

			/*if(true != ValidationCheckUtil.emptyCheck(chatClassTalkId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","상담 정보가 없습니다.");
			}else{

			}*/

			if(true != ValidationCheckUtil.emptyCheck(sbManagerId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","선생님 식별자 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학생 식별자 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(sendId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","보내는 사람 식별자 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(content)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","내용 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(chatType)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","구분 정보가 없습니다.");
			}else{

			}

			if(true == check){
				String chatClassTalkContentId = ("CTC").concat(String.valueOf(System.currentTimeMillis()));
				paramMap.put("tId",tId);
				paramMap.put("tDate",tDate);
				paramMap.put("chatClassTalkContentId",chatClassTalkContentId);
				paramMap.put("regId", sendId);
				paramMap.put("modId", sendId);
				webClassTalkContentSqlMapDAO.insertClassTalkContent(paramMap);
				log.debug("chatClassTalkContentId :"+paramMap.get("id"));
				paramMap.put("chatClassTalkContentId", paramMap.get("id"));
				map.put("chatClassTalkContentId", paramMap.get("chatClassTalkContentId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "등록되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebClassTalkContentServiceImpl insertClassTalkContent END");
		return map;
	}
}
