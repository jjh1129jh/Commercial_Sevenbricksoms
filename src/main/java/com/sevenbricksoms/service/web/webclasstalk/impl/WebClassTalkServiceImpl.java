package com.sevenbricksoms.service.web.webclasstalk.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webclasstalk.WebClassTalkSqlMapDAO;
import com.sevenbricksoms.dao.web.webuser.WebUserSqlMapDAO;
import com.sevenbricksoms.service.web.webclasstalk.WebClassTalkService;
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
@Service("WebClassTalkService")
public class WebClassTalkServiceImpl implements WebClassTalkService{

	@Autowired
	private WebClassTalkSqlMapDAO webClassTalkSqlMapDAO;

	@Autowired
	private WebUserSqlMapDAO webUserSqlMapDAO;

	/**
	 * 상담 정보 리스트 조회 (List)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectListClassTalk(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassTalkServiceImpl selectListClassTalk START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("userType       : "+paramMap.get("userType"));
		log.debug("sbUserId       : "+paramMap.get("sbUserId"));
		
		log.debug("selectParam       : "+paramMap.get("selectParam"));
		log.debug("keywordParam      : "+paramMap.get("keywordParam"));
		log.debug("sort              : "+paramMap.get("sort"));
		log.debug("dir               : "+paramMap.get("dir"));
		log.debug("start             : "+paramMap.get("start"));
		log.debug("limit             : "+paramMap.get("limit"));

		log.debug("searchStartDate   : "+paramMap.get("searchStartDate"));
		log.debug("searchEndDate     : "+paramMap.get("searchEndDate"));

		try{
			// 정렬 
			if(null==paramMap.get("dir")||("").equals(paramMap.get("dir"))){
				
			}else{
				String dir = String.valueOf(paramMap.get("dir"));
				if(("A").equals(dir)){
					paramMap.put("dir", "DESC");
				}else if(("B").equals(dir)){
					paramMap.put("dir", "ASC");
				}else {
					paramMap.put("dir", "DESC");
				}
			}
			
			List<Map<String, Object>> totalCountListMap = webClassTalkSqlMapDAO.selectTotalClassTalkCount(paramMap);
			List<Map<String, Object>> listMap = webClassTalkSqlMapDAO.selectListClassTalk(paramMap);

			map.put("msgCode", Constants.OK);
			map.put("success","true");
			map.put("totalCount",totalCountListMap.get(0).get("totalCount"));
			map.put("rows",listMap);
			
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassTalkServiceImpl selectListClassTalk END");
		return map;
	}

	/**
	 * 상담 정보 상세 조회 (one)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectClassTalk(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebClassTalkServiceImpl selectClassTalk START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("userType     : "+paramMap.get("userType"));
		log.debug("sbUserId     : "+paramMap.get("sbUserId"));
		
		log.debug("chatClassTalkId      : "+paramMap.get("chatClassTalkId"));
		
		try{
			boolean check  = true;
			
			if(true == check){
				List<Map<String, Object>> listMap = webClassTalkSqlMapDAO.selectClassTalk(paramMap);
				int listMapSize = listMap.size();

				map.put("msgCode", Constants.OK);
				map.put("success","true");
				map.put("rows",listMap);
				
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassTalkServiceImpl selectClassTalk END");
		return map;
	}

	/**
	 * 상담 정보 등록
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertClassTalk(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebClassTalkServiceImpl insertClassTalk START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("roomId      : "+paramMap.get("roomId"));
		log.debug("userId      : "+paramMap.get("userId"));
		log.debug("type        : "+paramMap.get("type"));

		try{
			boolean check  = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String roomId   = String.valueOf(paramMap.get("roomId"));
			String userId   = String.valueOf(paramMap.get("userId"));
			String type     = String.valueOf(paramMap.get("type"));

			if(true != ValidationCheckUtil.emptyCheck(roomId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","수업 교실 상세 정보가 없습니다.");
			}

			if(true == check){

				paramMap.put("chatClassDetailId", roomId);

				if(("U").equals(type)){
					paramMap.put("sbUserId", userId);
				}else if(("M").equals(type)){
					paramMap.put("sbManagerId", userId);
				}

				paramMap.put("regId", userId);
				paramMap.put("modId", userId);

				String chatClassTalkId = ("CT").concat(String.valueOf(System.currentTimeMillis()));
				paramMap.put("status", "R");
				paramMap.put("tId",tId);
				paramMap.put("tDate",tDate);
				paramMap.put("chatClassTalkId",chatClassTalkId);
				webClassTalkSqlMapDAO.insertClassTalk(paramMap);
				log.debug("chatClassTalkId :"+paramMap.get("id"));
				paramMap.put("chatClassTalkId", paramMap.get("id"));
				map.put("chatClassTalkId", paramMap.get("chatClassTalkId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "등록되었습니다.");
				map.put("tId", paramMap.get("tId"));
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassTalkServiceImpl insertClassTalk END");
		return map;
	}

	/**
	 * 상담 정보 수정
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateClassTalk(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebClassTalkServiceImpl updateClassTalk START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("roomId      : "+paramMap.get("roomId"));
		log.debug("userId      : "+paramMap.get("userId"));
		log.debug("type        : "+paramMap.get("type"));
		log.debug("newRoomId   : "+paramMap.get("newRoomId"));
		log.debug("status      : "+paramMap.get("status"));

		try{
			boolean check  = true;

			String roomId     = String.valueOf(paramMap.get("roomId"));
			String userId     = String.valueOf(paramMap.get("userId"));
			String type       = String.valueOf(paramMap.get("type"));
			String newRoomId  = String.valueOf(paramMap.get("newRoomId"));
			String status     = String.valueOf(paramMap.get("status"));

			/*if(true != ValidationCheckUtil.emptyCheck(newRoomId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","수업 교실 상세 식별자 정보가 없습니다.");
			}*/

			if(true == check){

				String chatClassDetailId = "";
				String sbManagerId = "";
				String sbUserId = "";

				if(true == ValidationCheckUtil.emptyCheck(newRoomId)){
					String[] tempArr = newRoomId.split("_");
					chatClassDetailId = tempArr[0];
					sbManagerId = tempArr[1];
					sbUserId = tempArr[2];
				}else{
					chatClassDetailId = roomId;
					if(("M").equals(type)){
						sbManagerId = userId;
					}else if(("U").equals(type)){
						sbUserId = userId;
					}
				}


				if(("G").equals(status)){
					paramMap.put("oldStatus", "R");
				}else if(("Y").equals(status)){
					paramMap.put("oldStatus", "G");
				}

				paramMap.put("chatClassDetailId", chatClassDetailId);
				paramMap.put("sbManagerId", sbManagerId);
				paramMap.put("sbUserId", sbUserId);
				paramMap.put("modId", userId);
				paramMap.put("type", type);

				webClassTalkSqlMapDAO.updateClassTalk(paramMap);
				map.put("chatClassTalkId", paramMap.get("chatClassTalkId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebClassTalkServiceImpl updateClassTalk END");
		return map;
	}

	/**
	 * 상담 정보 삭제
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> deleteClassTalk(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebClassTalkServiceImpl deleteClassTalk START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("roomId      : "+paramMap.get("roomId"));
		log.debug("userId      : "+paramMap.get("userId"));
		log.debug("type        : "+paramMap.get("type"));
		log.debug("newRoomId   : "+paramMap.get("newRoomId"));
		log.debug("status      : "+paramMap.get("status"));

		try{
			boolean check  = true;

			String roomId     = String.valueOf(paramMap.get("roomId"));
			String userId     = String.valueOf(paramMap.get("userId"));
			String type       = String.valueOf(paramMap.get("type"));
			String status     = String.valueOf(paramMap.get("status"));

			/*if(true != ValidationCheckUtil.emptyCheck(newRoomId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","수업 교실 상세 식별자 정보가 없습니다.");
			}*/

			if(true == check){

				String chatClassDetailId = roomId;
				String sbManagerId = "";
				String sbUserId = "";

				if(("M").equals(type)){
					sbManagerId = userId;
				}else if(("U").equals(type)){
					sbUserId = userId;
				}

				paramMap.put("chatClassDetailId", chatClassDetailId);
				paramMap.put("sbManagerId", sbManagerId);
				paramMap.put("sbUserId", sbUserId);
				paramMap.put("modId", userId);
				paramMap.put("type", type);

				webClassTalkSqlMapDAO.deleteClassTalk(paramMap);
				map.put("chatClassTalkId", paramMap.get("chatClassTalkId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebClassTalkServiceImpl deleteClassTalk END");
		return map;
	}
}
