package com.sevenbricksoms.service.web.webdailykorapiutil.ipml;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webuser.WebUserSqlMapDAO;
import com.sevenbricksoms.service.web.webdailykorapiutil.WebDailyKorApiUtilService;
import com.sevenbricksoms.util.ValidationCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@Service("WebDailyKorApiUtilService")
public class WebDailyKorApiUtilServiceImpl implements WebDailyKorApiUtilService{

	@Value("${DAILY_KOR_API_URL}")
	String DAILY_KOR_API_URL;

	@Value("${DAILY_KOR_API_KEY}")
	String DAILY_KOR_API_KEY;

	@Value("${DAILY_KOR_USER_TOKEN}")
	String DAILY_KOR_USER_TOKEN;

	@Value("${DAILY_KOR_USER_REGISTER}")
	String DAILY_KOR_USER_REGISTER;

	@Value("${DAILY_KOR_USER_SERVICE_PERIOD}")
	String DAILY_KOR_USER_SERVICE_PERIOD;

	@Value("${DAILY_KOR_USER_RESTART_SERVICE}")
	String DAILY_KOR_USER_RESTART_SERVICE;

	@Value("${DAILY_KOR_USER_STOP_SERVICE}")
	String DAILY_KOR_USER_STOP_SERVICE;

	@Value("${DAILY_KOR_USER_LEARNING_PROGRESS}")
	String DAILY_KOR_USER_LEARNING_PROGRESS;

	@Value("${DAILY_KOR_USER_UPDATE_GRADE_TERM}")
	String DAILY_KOR_USER_UPDATE_GRADE_TERM;

	@Value("${DAILY_KOR_USER_REFUND}")
	String DAILY_KOR_USER_REFUND;

	@Autowired
	private WebUserSqlMapDAO webUserSqlMapDAO;

	/**
	 * 학습 진도율
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	public HashMap<String, Object> userLearningProgress(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebDailyKorApiUtilServiceImpl userLearningProgress START");
		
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

			map.put("msgCode", Constants.OK);
			map.put("success","true");

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebDailyKorApiUtilServiceImpl userLearningProgress END");
		return map;
	}

	/**
	 * 토큰 발급
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> userToken(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebDailyKorApiUtilServiceImpl userToken START");
		
		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("id      : "+paramMap.get("id"));

		try{
			boolean check  = true;
			String tId = String.valueOf(System.currentTimeMillis());

			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String tDate = simpleDateFormat.format(Long.parseLong(tId));

			String id   = String.valueOf(paramMap.get("id"));

			if(true == check){

				// 토큰 발급
				String url = DAILY_KOR_API_URL.concat(DAILY_KOR_USER_TOKEN);
				System.out.println("url : "+url);
				String bodyData = ("id=").concat(id);

				HashMap<String, Object> dailyKorMap = dailyKorApiConnection(url, bodyData);
				String msgCode = String.valueOf(dailyKorMap.get("msgCode"));

				if(("0").equals(msgCode)){
					Gson gsonParser = new GsonBuilder().setPrettyPrinting().create();
					String docJson = String.valueOf(dailyKorMap.get("docJson"));
					JsonObject itemData = gsonParser.fromJson(docJson, JsonObject.class);
					String dailyKorToken = String.valueOf(itemData.get("token"));

					// "" 제거
					dailyKorToken = dailyKorToken.substring(1, dailyKorToken.length()-1);

					map.put("msgCode", Constants.OK);
					map.put("msgDesc", "발급되었습니다.");
					map.put("token", dailyKorToken);
				}else{
					// 사용자 조회
					paramMap.put("sbUserId", id);
					List<Map<String, Object>> userListMap = webUserSqlMapDAO.selectUser(paramMap);
					String grade = String.valueOf(userListMap.get(0).get("grade"));
					String name = String.valueOf(userListMap.get(0).get("name"));

					int[] monthArr1 = {12, 1, 2, 3, 4, 5, 6};
					int[] monthArr2 = {7, 8, 9, 10, 11};

					Calendar calendar = Calendar.getInstance();
					int month = calendar.get(Calendar.MONTH)+1;
					String term = "1";

					for(int i=0; i<monthArr1.length; i++){
						if(month == monthArr1[i]){
							term = "1";
						}
					}

					for(int i=0; i<monthArr2.length; i++){
						if(month == monthArr2[i]){
							term = "2";
						}
					}

					// 사용자 등록
					bodyData = bodyData.concat("&grade=").concat(grade);
					bodyData = bodyData.concat("&term=").concat(term);
					bodyData = bodyData.concat("&name=").concat(name);

					url = DAILY_KOR_API_URL.concat(DAILY_KOR_USER_REGISTER);
					HashMap<String, Object> dailyKorMap2 = dailyKorApiConnection(url, bodyData);
					String msgCode2 = String.valueOf(dailyKorMap2.get("msgCode"));

					if("0".equals(msgCode2)){
						LocalDate today  = LocalDate.now();
						String startDate = String.valueOf(today);
						String endDate   = String.valueOf(today.plusMonths(1));

						// 서비스 기간 등록
						bodyData = bodyData.concat("&start_date=").concat(startDate);
						bodyData = bodyData.concat("&end_date=").concat(endDate);
						url = DAILY_KOR_API_URL.concat(DAILY_KOR_USER_SERVICE_PERIOD);
						HashMap<String, Object> dailyKorMap3 = dailyKorApiConnection(url, bodyData);

						String msgCode3 = String.valueOf(dailyKorMap3.get("msgCode"));

						if("0".equals(msgCode3)){
							// 토큰 발급
							dailyKorMap = dailyKorApiConnection(url, bodyData);
							msgCode = String.valueOf(dailyKorMap.get("msgCode"));

							if("0".equals(msgCode)){
								Gson gsonParser = new GsonBuilder().setPrettyPrinting().create();
								String docJson = String.valueOf(dailyKorMap.get("docJson"));
								JsonObject itemData = gsonParser.fromJson(docJson, JsonObject.class);
								String dailyKorToken = String.valueOf(itemData.get("token"));

								// "" 제거
								dailyKorToken = dailyKorToken.substring(1, dailyKorToken.length()-1);

								map.put("msgCode", Constants.OK);
								map.put("msgDesc", "발급되었습니다.");
								map.put("token", dailyKorToken);
							}else{
								map.put("msgCode", Constants.FAIL);
							}
						}else{
							map.put("msgCode", Constants.FAIL);
						}
					}else{
						map.put("msgCode", Constants.FAIL);
					}
				}
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebDailyKorApiUtilServiceImpl userToken END");
		return map;
	}

	/**
	 * 사용자 등록
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> userRegister(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebDailyKorApiUtilServiceImpl userRegister START");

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

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "등록되었습니다.");
				map.put("tId", paramMap.get("tId"));
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebDailyKorApiUtilServiceImpl userRegister END");
		return map;
	}

	/**
	 * 서비스 기간 설정
	 * 
	 * @param paramMap
	 * @return
	 * @throws Exception 
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> userServicePeriod(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebDailyKorApiUtilServiceImpl userServicePeriod START");
		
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

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		
		log.debug("WebDailyKorApiUtilServiceImpl userServicePeriod END");
		return map;
	}

	/**
	 * 서비스 재시작
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> userRestartService(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebDailyKorApiUtilServiceImpl userRestartService START");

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

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebDailyKorApiUtilServiceImpl userRestartService END");
		return map;
	}

	/**
	 * 서비스 중지
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> userStopService(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebDailyKorApiUtilServiceImpl userStopService START");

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

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebDailyKorApiUtilServiceImpl userStopService END");
		return map;
	}

	/**
	 * 학습 학년, 학기 변경
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> userUpdateGradeTerm(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebDailyKorApiUtilServiceImpl userUpdateGradeTerm START");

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

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebDailyKorApiUtilServiceImpl userUpdateGradeTerm END");
		return map;
	}

	/**
	 * 환불
	 *
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public HashMap<String, Object> userRefund(
			HashMap<String, Object> paramMap) throws Exception{
		log.debug("WebDailyKorApiUtilServiceImpl userRefund START");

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

				map.put("msgCode", Constants.OK);
				map.put("msgDesc", "수정되었습니다.");
			}
		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}

		log.debug("WebDailyKorApiUtilServiceImpl userRefund END");
		return map;
	}



	public HashMap<String, Object> dailyKorApiConnection(String paramUrl, String bodyData){

		log.debug("dailyKorApiConnection START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		try {
			log.debug("API URL : "+paramUrl);
			log.debug("bodyData : "+bodyData);


			URL url = new URL(paramUrl);

			HttpsURLConnection conn = (HttpsURLConnection)url.openConnection();


			// header 설정
			conn.setRequestMethod("POST");
			conn.setRequestProperty("authorization", DAILY_KOR_API_KEY);
			conn.setDoOutput(true);
			conn.setDoInput(true);

			// body 설정
			OutputStream os = conn.getOutputStream();
			os.write(bodyData.getBytes("UTF-8"));
			os.flush();
			os.close();

			BufferedReader rd = null;
			StringBuffer docJson = new StringBuffer();

			int status = conn.getResponseCode();
			if(200 == status){
				rd = new BufferedReader(new InputStreamReader(conn.getInputStream(),"UTF-8"));

				String line;

				while((line=rd.readLine())!=null){
					docJson.append(line);
				}

				rd.close();

				map.put("msgCode", Constants.OK);
				map.put("docJson", docJson);
			}else{
				map.put("msgCode", Constants.FAIL);
			}

		}catch (Exception e){
			log.debug("Exception Message :   " + e.getMessage());
		}

		log.debug("dailyKorApiConnection END");

		return map;
	}
}
