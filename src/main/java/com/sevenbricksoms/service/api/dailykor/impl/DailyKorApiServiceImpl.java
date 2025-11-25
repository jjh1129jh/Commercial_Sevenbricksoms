package com.sevenbricksoms.service.api.dailykor.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.api.dailykor.DailyKorApiSqlMapDAO;
import com.sevenbricksoms.service.api.dailykor.DailyKorApiService;
import com.sevenbricksoms.util.SecurityUtil;
import com.sevenbricksoms.util.ValidationCheckUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service("DailyKorApiService")
public class DailyKorApiServiceImpl implements DailyKorApiService{

	@Value("${JWT_SECRET_KEY}")
	String JWT_SECRET_KEY;

	@Autowired
	private DailyKorApiSqlMapDAO dailyKorApiSqlMapDAO;

	/**
	 * 학습이력 조회
	 * 
	 * 
	 * @param paramMap
	 * @param authorization
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> selectListChatClassUserRelationDailyKor(
			HashMap<String, Object> paramMap, String authorization) throws Exception {
		log.debug("DailyKorApiServiceImpl selectListChatClassUserRelationDailyKor START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		log.debug("authorization   : "+authorization);
		log.debug("id              : "+paramMap.get("id"));
		log.debug("searchStartDate : "+paramMap.get("searchStartDate"));
		log.debug("searchEndDate   : "+paramMap.get("searchEndDate"));

		try{
			boolean check = true;
			boolean success = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String id  = String.valueOf(paramMap.get("id"));

			// API KEY 조회
			if(true != ValidationCheckUtil.emptyCheck(authorization)){
				check = false;
				success = false;
				map.put("code", Constants.API_KEY_NONE);
				map.put("message","API KEY 정보가 없습니다.");
			}else{
				paramMap.put("apiKey", authorization);
				List<Map<String, Object>> apiKeyListMap = dailyKorApiSqlMapDAO.selectApiKeyDailyKorCheck(paramMap);
				int apiKeyListMapSize = apiKeyListMap.size();

				if(0<apiKeyListMapSize){
					paramMap.put("sbCompanyId", apiKeyListMap.get(0).get("sbCompanyId"));

				}else{
					check = false;
					success = false;
					map.put("code", Constants.API_KEY_NONE);
					map.put("message","API KEY 정보가 일치하지 않습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(id)){

			}else{
				paramMap.put("dailyKorId", paramMap.get("id"));
				List<Map<String, Object>> dailyKorMap = dailyKorApiSqlMapDAO.selectUserDailyKorCheck(paramMap);
				int dailyKorMapSize = dailyKorMap.size();

				if(0<dailyKorMapSize){
					paramMap.put("sbUserId", dailyKorMap.get(0).get("sbUserId"));
				}else{
					check = false;
					success = false;
					map.put("code", Constants.EBS_ID_UNEQUAL);
					map.put("message","사용자 정보가 없습니다.");
				}
			}

			if(true == check){
				List<Map<String, Object>> listMap = dailyKorApiSqlMapDAO.selectListChatClassUserRelationDailyKor(paramMap);
				map.put("data", listMap);
			}

			map.put("success", success);

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		log.debug("DailyKorApiServiceImpl selectListChatClassUserRelationDailyKor END");
		return map;
	}

	/**
	 * 사용자 등록
	 *
	 *
	 * @param paramMap
	 * @param authorization
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertUserDailyKor(
			HashMap<String, Object> paramMap, String authorization) throws Exception {
		log.debug("DailyKorApiServiceImpl insertUserDailyKor START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("authorization  : "+authorization);
		log.debug("id             : "+paramMap.get("id"));
		log.debug("userName       : "+paramMap.get("userName"));

		try{
			boolean check = true;
			boolean success = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String id  = String.valueOf(paramMap.get("id"));
			String userName  = String.valueOf(paramMap.get("userName"));

			// API KEY 조회
			if(true != ValidationCheckUtil.emptyCheck(authorization)){
				check = false;
				success = false;
				map.put("code", Constants.API_KEY_NONE);
				map.put("message","API KEY 정보가 없습니다.");
			}else{
				paramMap.put("apiKey", authorization);
				List<Map<String, Object>> apiKeyListMap = dailyKorApiSqlMapDAO.selectApiKeyDailyKorCheck(paramMap);
				int apiKeyListMapSize = apiKeyListMap.size();

				if(0<apiKeyListMapSize){
					paramMap.put("sbCompanyId", apiKeyListMap.get(0).get("sbCompanyId"));

				}else{
					check = false;
					success = false;
					map.put("code", Constants.API_KEY_NONE);
					map.put("message","API KEY 정보가 일치하지 않습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(id)){
				check = false;
				success = false;
				map.put("code", Constants.EBS_ID_NONE);
				map.put("message","회원의 암호화키 정보가 없습니다.");
			}else{
				paramMap.put("dailyKorId", paramMap.get("id"));
			}

			/*if(true != ValidationCheckUtil.emptyCheck(userName)){
				check = false;
				success = false;
				map.put("code", Constants.USER_NAME_NONE);
				map.put("message","학생명 정보가 없습니다.");
			}*/

			List<Map<String, Object>> dailyKorMap = dailyKorApiSqlMapDAO.selectUserDailyKorCheck(paramMap);

			if(0<dailyKorMap.size()){
				check = false;
				success = false;
				map.put("code", Constants.USER_SAME);
				map.put("message","이미 등록되어 있는 사용자입니다.");
			}

			if(true == check){
				// 매일국어
				String loginId = tId.concat("@dailykor.com");
				String password = SecurityUtil.encryptSHA256(tId);

				paramMap.put("loginId", loginId);
				paramMap.put("password", password);
				// 하드코딩 : 매일국어
//				paramMap.put("sbCompanyId", "C169874308869000000000114");
				paramMap.put("characterName", "비버");	// 기본 캐릭터 이름 : 비버

				String sbUserId = ("U").concat(String.valueOf(System.currentTimeMillis()));
				paramMap.put("sbUserId", sbUserId);
				paramMap.put("tId", tId);
				paramMap.put("tDate", tDate);
				paramMap.put("userType", "C");

				// 회원 등록
				dailyKorApiSqlMapDAO.insertUserDailyKor(paramMap);
				paramMap.put("sbUserId", paramMap.get("id"));

				/*// 사용자 - 연동 서비스 릴레이션 등록
				dailyKorApiSqlMapDAO.insertUserLinkServiceRelation(paramMap);*/
			}

			map.put("success", success);

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		log.debug("DailyKorApiServiceImpl insertUserDailyKor END");
		return map;
	}

	/**
	 * 토큰 발급
	 *
	 * @param paramMap
	 * @param authorization
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> insertTokenHist(
			HashMap<String, Object> paramMap, String authorization) throws Exception {
		log.debug("DailyKorApiServiceImpl insertTokenHist START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("authorization  : "+authorization);
		log.debug("id             : "+paramMap.get("id"));

		try{
			boolean check = true;
			boolean success = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String id  = String.valueOf(paramMap.get("id"));

			List<Map<String, Object>> listMap = null;

			// API KEY 조회
			if(true != ValidationCheckUtil.emptyCheck(authorization)){
				check = false;
				success = false;
				map.put("code", Constants.API_KEY_NONE);
				map.put("message","API KEY 정보가 없습니다.");
			}else{
				paramMap.put("apiKey", authorization);
				List<Map<String, Object>> apiKeyListMap = dailyKorApiSqlMapDAO.selectApiKeyDailyKorCheck(paramMap);
				int apiKeyListMapSize = apiKeyListMap.size();

				if(0==apiKeyListMapSize){
					check = false;
					success = false;
					map.put("code", Constants.API_KEY_NONE);
					map.put("message","API KEY 정보가 일치하지 않습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(id)){
				check = false;
				success = false;
				map.put("code", Constants.EBS_ID_NONE);
				map.put("message","회원의 암호화키 정보가 없습니다.");
			}else{
				paramMap.put("dailyKorId", paramMap.get("id"));
				listMap = dailyKorApiSqlMapDAO.selectUserDailyKorCheck(paramMap);

				if(0 == listMap.size()){
					check = false;
					success = false;
					map.put("code", Constants.EBS_ID_UNEQUAL);
					map.put("message","사용자 정보가 없습니다.");
				}
			}

			if(true == check){
				// JWT 토큰 생성
				String token = createJwtToken(id);

				if(true == ValidationCheckUtil.emptyCheck(token)){
					success = true;

					String sbTokenHistId = ("TH").concat(String.valueOf(System.currentTimeMillis()));
					paramMap.put("sbTokenHistId", sbTokenHistId);
					paramMap.put("sbCompanyId", listMap.get(0).get("sbCompanyId"));
					paramMap.put("sbUserId", listMap.get(0).get("sbUserId"));
					paramMap.put("dailyKorId", paramMap.get("id"));
					paramMap.put("token", token);
					paramMap.put("regId", listMap.get(0).get("sbUserId"));
					paramMap.put("modId", listMap.get(0).get("sbUserId"));
					paramMap.put("tId", tId);
					paramMap.put("tDate", tDate);

					// 토큰 이력 등록
					dailyKorApiSqlMapDAO.insertTokenHist(paramMap);

				}else{
					success = false;
				}

				map.put("token", token);
				map.put("success", success);
			}

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		log.debug("DailyKorApiServiceImpl insertTokenHist END");
		return map;
	}

	/**
	 * 서비스 기간 중지
	 *
	 * @param paramMap
	 * @param authorization
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateUserServiceDateN(
			HashMap<String, Object> paramMap, String authorization) throws Exception {
		log.debug("DailyKorApiServiceImpl updateUserServiceDateN START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("authorization  : "+authorization);
		log.debug("id             : "+paramMap.get("id"));

		try{
			boolean check = true;
			boolean success = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String id  = String.valueOf(paramMap.get("id"));

			List<Map<String, Object>> listMap = null;

			// API KEY 조회
			if(true != ValidationCheckUtil.emptyCheck(authorization)){
				check = false;
				success = false;
				map.put("code", Constants.API_KEY_NONE);
				map.put("message","API KEY 정보가 없습니다.");
			}else{
				paramMap.put("apiKey", authorization);
				List<Map<String, Object>> apiKeyListMap = dailyKorApiSqlMapDAO.selectApiKeyDailyKorCheck(paramMap);
				int apiKeyListMapSize = apiKeyListMap.size();

				if(0==apiKeyListMapSize){
					check = false;
					success = false;
					map.put("code", Constants.API_KEY_NONE);
					map.put("message","API KEY 정보가 일치하지 않습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(id)){
				check = false;
				success = false;
				map.put("code", Constants.EBS_ID_NONE);
				map.put("message","회원의 암호화키 정보가 없습니다.");
			}else{
				paramMap.put("dailyKorId", paramMap.get("id"));
				listMap = dailyKorApiSqlMapDAO.selectUserDailyKorCheck(paramMap);

				if(0 == listMap.size()){
					check = false;
					success = false;
					map.put("code", Constants.EBS_ID_UNEQUAL);
					map.put("message","사용자 정보가 없습니다.");
				}
			}

			if(true == check){
				paramMap.put("tId", tId);
				paramMap.put("tDate", tDate);
				paramMap.put("omsYn", "N");
				paramMap.put("serviceYn", "N");
				paramMap.put("userStatus", "N");
				paramMap.put("sbUserId", listMap.get(0).get("sbUserId"));
				paramMap.put("regId", listMap.get(0).get("sbUserId"));
				paramMap.put("modId", listMap.get(0).get("sbUserId"));

				dailyKorApiSqlMapDAO.updateUserServiceDateN(paramMap);
			}

			map.put("success", success);

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		log.debug("DailyKorApiServiceImpl updateUserServiceDateN END");
		return map;
	}

	/**
	 * 서비스 기간 재시작
	 *
	 * @param paramMap
	 * @param authorization
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> updateUserServiceDateY(
			HashMap<String, Object> paramMap, String authorization) throws Exception {
		log.debug("DailyKorApiServiceImpl updateUserServiceDateY START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("authorization  : "+authorization);
		log.debug("id             : "+paramMap.get("id"));

		try{
			boolean check = true;
			boolean success = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String id  = String.valueOf(paramMap.get("id"));

			List<Map<String, Object>> listMap = null;

			// API KEY 조회
			if(true != ValidationCheckUtil.emptyCheck(authorization)){
				check = false;
				success = false;
				map.put("code", Constants.API_KEY_NONE);
				map.put("message","API KEY 정보가 없습니다.");
			}else{
				paramMap.put("apiKey", authorization);
				List<Map<String, Object>> apiKeyListMap = dailyKorApiSqlMapDAO.selectApiKeyDailyKorCheck(paramMap);
				int apiKeyListMapSize = apiKeyListMap.size();

				if(0==apiKeyListMapSize){
					check = false;
					success = false;
					map.put("code", Constants.API_KEY_NONE);
					map.put("message","API KEY 정보가 일치하지 않습니다.");
				}
			}

			if(true != ValidationCheckUtil.emptyCheck(id)){
				check = false;
				success = false;
				map.put("code", Constants.EBS_ID_NONE);
				map.put("message","회원의 암호화키 정보가 없습니다.");
			}else{
				paramMap.put("dailyKorId", paramMap.get("id"));
				listMap = dailyKorApiSqlMapDAO.selectUserDailyKorCheck(paramMap);

				if(0 == listMap.size()){
					check = false;
					success = false;
					map.put("code", Constants.EBS_ID_UNEQUAL);
					map.put("message","사용자 정보가 없습니다.");
				}
			}

			if(true == check){
				paramMap.put("tId", tId);
				paramMap.put("tDate", tDate);
				paramMap.put("omsYn", "Y");
				paramMap.put("serviceYn", "Y");
				paramMap.put("userStatus", "G");
				paramMap.put("sbUserId", listMap.get(0).get("sbUserId"));
				paramMap.put("regId", listMap.get(0).get("sbUserId"));
				paramMap.put("modId", listMap.get(0).get("sbUserId"));

				dailyKorApiSqlMapDAO.updateUserServiceDateY(paramMap);
			}

			map.put("success", success);

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		log.debug("DailyKorApiServiceImpl updateUserServiceDateY END");
		return map;
	}


	// JWT 토큰 생성
	public String createJwtToken(String audience){
		SecretKey secretKey = Keys.hmacShaKeyFor(JWT_SECRET_KEY.getBytes(StandardCharsets.UTF_8));

		String token = "";

		try {
			token = Jwts.builder()
//					.setIssuer("")            // 토큰 발급자
//					.setSubject("test")      // 토큰 제목
					.setAudience(audience)      // 토큰 대상자
					.setExpiration(new Date(System.currentTimeMillis() + 86400000)) // 토큰의 만료시간 (24 hour)
//	                .setExpiration(new Date(System.currentTimeMillis() + 3600000)) // 토큰의 만료시간 (1 hour)
					.setNotBefore(new Date()) // 토큰의 활성 날짜
					.setIssuedAt(new Date())  // 토큰이 발급된 시간
//					.setId("") // JWT 고유 식별자
					.signWith(secretKey, SignatureAlgorithm.HS256)
					.compact();
		}catch (Exception e){
			token = "";
		}

		return token;
	}
}
