package com.sevenbricksoms.service.web.webtodo.impl;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webtodo.WebTodoSqlMapDAO;
import com.sevenbricksoms.dao.web.webuser.WebUserSqlMapDAO;
import com.sevenbricksoms.service.web.webtodo.WebTodoService;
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
@Service("WebTodoService")
public class WebTodoServiceImpl implements WebTodoService{

	@Autowired
	private WebTodoSqlMapDAO webTodoSqlMapDAO;

	@Autowired
	private WebUserSqlMapDAO webUserSqlMapDAO;

	/**
	 * 오늘할일 정보 리스트 조회 (List)
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> selectListTodo(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebTodoServiceImpl selectListTodo START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("chatClassDetailId     : "+paramMap.get("chatClassDetailId"));
		log.debug("endYn                 : "+paramMap.get("endYn"));

		try{
			List<Map<String, Object>> totalCountListMap = webTodoSqlMapDAO.selectTotalTodoCount(paramMap);
			List<Map<String, Object>> listMap = webTodoSqlMapDAO.selectListTodo(paramMap);

			map.put("msgCode", Constants.OK);
			map.put("success","true");
			map.put("totalCount",totalCountListMap.get(0).get("totalCount"));
			map.put("rows",listMap);
			
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebTodoServiceImpl selectListTodo END");
		return map;
	}

	/**
	 * 선생님이 학생 오늘할일 리스트 조회 (List)
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	public HashMap<String, Object> selectListTodoUser(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebTodoServiceImpl selectListTodoUser START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbManagerId     : "+paramMap.get("sbManagerId"));
		log.debug("sbUserId        : "+paramMap.get("sbUserId"));
		log.debug("todoDate        : "+paramMap.get("todoDate"));

		try{
			List<Map<String, Object>> listMap = webTodoSqlMapDAO.selectListTodoUser(paramMap);

			map.put("msgCode", Constants.OK);
			map.put("success","true");
			map.put("rows",listMap);

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebTodoServiceImpl selectListTodoUser END");
		return map;
	}

	/**
	 * 오늘할일 정보 등록
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertTodo(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebTodoServiceImpl insertTodo START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId      : "+paramMap.get("sbUserId"));
		
		log.debug("todoDate      : "+paramMap.get("todoDate"));
		log.debug("title         : "+paramMap.get("title"));
		log.debug("content       : "+paramMap.get("content"));

		try{
			boolean check  = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String todoDate         = String.valueOf(paramMap.get("todoDate"));
			String title   = String.valueOf(paramMap.get("title"));
			String content   = String.valueOf(paramMap.get("content"));

			if(true != ValidationCheckUtil.emptyCheck(todoDate)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","일자 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(title)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학습과목 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(content)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학습내용 정보가 없습니다.");
			}else{

			}

			if(true == check){
				String chatTodoId = ("T").concat(String.valueOf(System.currentTimeMillis()));
				paramMap.put("tId",tId);
				paramMap.put("tDate",tDate);
				paramMap.put("chatTodoId",chatTodoId);
				paramMap.put("sbUserId", paramMap.get("sbUserId"));
				webTodoSqlMapDAO.insertTodo(paramMap);
				log.debug("chatTodoId :"+paramMap.get("id"));
				paramMap.put("chatTodoId", paramMap.get("id"));
				map.put("chatTodoId", paramMap.get("chatTodoId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "저장되었습니다.");
				map.put("tId", paramMap.get("tId"));
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebTodoServiceImpl insertTodo END");
		return map;
	}

	/**
	 * 오늘할일 정보 등록 (일괄)
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertTodoAll(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebTodoServiceImpl insertTodoAll START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId      : "+paramMap.get("sbUserId"));

		log.debug("todoDate      : "+paramMap.get("todoDate"));
		log.debug("todoArrData   : "+paramMap.get("todoArrData"));

		try{
			boolean check  = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String todoDate         = String.valueOf(paramMap.get("todoDate"));
			String todoArrDataParam = String.valueOf(paramMap.get("todoArrData"));

			if(true != ValidationCheckUtil.emptyCheck(todoDate)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","일자 정보가 없습니다.");
			}else{

			}

			if(true != ValidationCheckUtil.emptyCheck(todoArrDataParam)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","할 일 정보가 없습니다.");
			}else{

			}

			if(true == check){

				//gson 변경 후 등록
				Gson gsonPaser = new GsonBuilder().setPrettyPrinting().create();

				String data = String.valueOf(paramMap.get("todoArrData"));

				//json 변환
				JsonObject itemData = gsonPaser.fromJson(data, JsonObject.class);

				JsonArray itemArr = (JsonArray) itemData.get("itemArr");

				//학습테스트 문제별 상세 결과 저장
				for(int i=0;i<itemArr.size();i++) {
					HashMap<String, Object> insertDetailParamMap = new HashMap<String, Object>();
					insertDetailParamMap.put("chatTodoId", ("T").concat(String.valueOf(System.currentTimeMillis())));
					insertDetailParamMap.put("todoDate", paramMap.get("todoDate"));
					insertDetailParamMap.put("sbUserId", paramMap.get("sbUserId"));
					insertDetailParamMap.put("regId", paramMap.get("sbUserId"));
					insertDetailParamMap.put("modId", paramMap.get("sbUserId"));
					insertDetailParamMap.put("tId", tId);
					insertDetailParamMap.put("tDate", tDate);

					//배열 값 해쉬맵 형식으로 한번에 변환
					insertDetailParamMap.putAll(gsonPaser.fromJson(itemArr.get(i).toString(), HashMap.class));

					//등록
					webTodoSqlMapDAO.insertTodo(insertDetailParamMap);
				}

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "저장되었습니다.");
				map.put("tId", paramMap.get("tId"));
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebTodoServiceImpl insertTodoAll END");
		return map;
	}

	/**
	 * 오늘할일 정보 수정
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateTodo(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebTodoServiceImpl updateTodo START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("sbUserId       : "+paramMap.get("sbUserId"));
		log.debug("chatTodoId     : "+paramMap.get("chatTodoId"));
		log.debug("todoDate       : "+paramMap.get("todoDate"));
		log.debug("title          : "+paramMap.get("title"));
		log.debug("content        : "+paramMap.get("content"));

		try{
			boolean check  = true;

			String sbUserId     = String.valueOf(paramMap.get("sbUserId"));
			String chatTodoId   = String.valueOf(paramMap.get("chatTodoId"));
			String todoDate     = String.valueOf(paramMap.get("todoDate"));
			String title        = String.valueOf(paramMap.get("title"));
			String content      = String.valueOf(paramMap.get("content"));

			if(true != ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학생 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(chatTodoId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","오늘할일 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(todoDate)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","일자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(title)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학습과목 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(content)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학습내용 정보가 없습니다.");
			}

			if(true == check){
				webTodoSqlMapDAO.updateTodo(paramMap);
				map.put("chatTodoId", paramMap.get("chatTodoId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebTodoServiceImpl updateTodo END");
		return map;
	}

	/**
	 * 오늘할일 정보 수정 (완료체크)
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateTodoCheck(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebTodoServiceImpl updateTodoCheck START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("sbUserId       : "+paramMap.get("sbUserId"));
		log.debug("chatTodoId     : "+paramMap.get("chatTodoId"));
		log.debug("todoDate       : "+paramMap.get("todoDate"));
		log.debug("checkYn          : "+paramMap.get("checkYn"));

		try{
			boolean check  = true;

			String sbUserId     = String.valueOf(paramMap.get("sbUserId"));
			String chatTodoId   = String.valueOf(paramMap.get("chatTodoId"));
			String todoDate     = String.valueOf(paramMap.get("todoDate"));
			String checkYn      = String.valueOf(paramMap.get("checkYn"));

			if(true != ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학생 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(chatTodoId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","오늘할일 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(todoDate)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","일자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(checkYn)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","완료여부 정보가 없습니다.");
			}

			if(true == check){
				webTodoSqlMapDAO.updateTodoCheck(paramMap);
				map.put("chatTodoId", paramMap.get("chatTodoId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebTodoServiceImpl updateTodoCheck END");
		return map;
	}

	/**
	 * 오늘할일 정보 삭제
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> deleteTodo(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebTodoServiceImpl deleteTodo START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("sbUserId       : "+paramMap.get("sbUserId"));
		log.debug("chatTodoId     : "+paramMap.get("chatTodoId"));

		try{
			boolean check  = true;

			String sbUserId     = String.valueOf(paramMap.get("sbUserId"));
			String chatTodoId   = String.valueOf(paramMap.get("chatTodoId"));

			if(true != ValidationCheckUtil.emptyCheck(sbUserId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","학생 식별자 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(chatTodoId)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","오늘할일 식별자 정보가 없습니다.");
			}

			if(true == check){
				webTodoSqlMapDAO.deleteTodo(paramMap);
				map.put("chatTodoId", paramMap.get("chatTodoId"));

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "삭제되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebTodoServiceImpl deleteTodo END");
		return map;
	}
}
