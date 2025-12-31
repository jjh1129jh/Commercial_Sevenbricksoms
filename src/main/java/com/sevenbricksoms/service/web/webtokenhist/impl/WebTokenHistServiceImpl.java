package com.sevenbricksoms.service.web.webtokenhist.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webclassuserrelation.WebClassUserRelationSqlMapDAO;
import com.sevenbricksoms.dao.web.webtokenhist.WebTokenHistSqlMapDAO;
import com.sevenbricksoms.dao.web.webuserclass.WebUserClassSqlMapDAO;
import com.sevenbricksoms.dao.web.webuserlinkservicerelation.WebUserLinkServiceRelationSqlMapDAO;
import com.sevenbricksoms.service.web.webdailykorapiutil.WebDailyKorApiUtilService;
import com.sevenbricksoms.service.web.webtokenhist.WebTokenHistService;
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
@Service("WebTokenHistService")
public class WebTokenHistServiceImpl implements WebTokenHistService {

	@Autowired
	private WebTokenHistSqlMapDAO webTokenHistSqlMapDAO;

	@Autowired
	private WebUserClassSqlMapDAO webUserClassSqlMapDAO;

	@Autowired
	private WebUserLinkServiceRelationSqlMapDAO webUserLinkServiceRelationSqlMapDAO;

	@Autowired
	private WebDailyKorApiUtilService webDailyKorApiUtilService;

	@Autowired
	private WebClassUserRelationSqlMapDAO webClassUserRelationSqlMapDAO;

	@Value("${DAILY_KOR_API_URL}")
	String DAILY_KOR_API_URL;

	@Value("${DAILY_KOR_API_KEY}")
	String DAILY_KOR_API_KEY;

	@Value("${DAILY_KOR_AUTHORIZATION}")
	String DAILY_KOR_AUTHORIZATION;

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
	public HashMap<String, Object> selectTokenHistCheck(
			HashMap<String, Object> paramMap) throws Exception {
		log.debug("WebTokenHistServiceImpl selectTokenHistCheck START");

		HashMap<String, Object> map = new HashMap<String, Object>();

		log.debug("token          : "+paramMap.get("token"));
		log.debug("type           : "+paramMap.get("type"));
		log.debug("chatClassId        : "+paramMap.get("chatClassId"));
		log.debug("chatClassDetailId  : "+paramMap.get("chatClassDetailId"));

		try{
			boolean check = true;

			String token  = String.valueOf(paramMap.get("token"));
			String type  = String.valueOf(paramMap.get("type"));
			String chatClassId        = String.valueOf(paramMap.get("chatClassId"));
			String chatClassDetailId  = String.valueOf(paramMap.get("chatClassDetailId"));

			if(true != ValidationCheckUtil.emptyCheck(token)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","토큰 정보가 없습니다.");
			}

			if(true != ValidationCheckUtil.emptyCheck(type)){
				check = false;
				map.put("msgCode", Constants.FAIL);
				map.put("msgDesc","구분 정보가 없습니다.");
			}

			if(true == check){
				List<Map<String, Object>> listMap = null;
				int listMapSize = 0;

				if(("U").equals(type)){
					listMap = webTokenHistSqlMapDAO.selectTokenHistCheckUser(paramMap);
					listMapSize = listMap.size();

					if(1==listMapSize){
						String timeDiffYn = String.valueOf(listMap.get(0).get("timeDiffYn"));

						if(("Y").equals(timeDiffYn)){
							map.put("checkYn", "Y");

							map.put("loginId", listMap.get(0).get("loginId"));
							map.put("sbCompanyId", listMap.get(0).get("sbCompanyId"));
							map.put("sbUserId", listMap.get(0).get("sbUserId"));
							map.put("userName", listMap.get(0).get("userName"));
							map.put("parentName", listMap.get(0).get("parentName"));
							map.put("sbManagerId", listMap.get(0).get("sbManagerId"));
							map.put("managerName", listMap.get(0).get("managerName"));
							map.put("userType", listMap.get(0).get("userType"));

							map.put("token", paramMap.get("token"));

							map.put("msgCode", Constants.OK);


							// 연동 서비스 리스트 조회
							HashMap<String, Object> selectMap = new HashMap<String, Object>();
							selectMap.put("sbUserId", listMap.get(0).get("sbUserId"));
							List<Map<String, Object>> relationListMap = webUserLinkServiceRelationSqlMapDAO.selectListUserLinkServiceRelation(selectMap);
							int relationListMapSize = relationListMap.size();
							if(0<relationListMapSize){
								for(int i=0; i<relationListMapSize; i++){
									String linkServiceCode = String.valueOf(relationListMap.get(i).get("linkServiceCode"));
									// 하드코딩
									if(("LS0001").equals(linkServiceCode)){
										// 세븐브릭스
										map.put("sevenbricksYn", "Y");
									}else if(("LS0002").equals(linkServiceCode)){
										// 매일국어
										map.put("dailyKorYn", "Y");


										// 매일 국어 사용자 토큰 발급
										String sbUserId = String.valueOf(relationListMap.get(0).get("sbUserId"));
										HashMap<String, Object> dailyKorApiParamMap = new HashMap<String, Object>();
										dailyKorApiParamMap.put("id", sbUserId);
										HashMap<String, Object> dailyKorApiTokenMap = webDailyKorApiUtilService.userToken(dailyKorApiParamMap);
										String msgCode = String.valueOf(dailyKorApiTokenMap.get("msgCode"));
										if((Constants.OK).equals(msgCode)){
											map.put("dailyKorToken", dailyKorApiTokenMap.get("token"));
											log.debug("dailyKorToken : "+dailyKorApiTokenMap.get("token"));
										}
									}else if(("LS0003").equals(linkServiceCode)){
										// 독도
										map.put("dokdoYn", "Y");
									}else if(("LS0004").equals(linkServiceCode)){
										// 오늘할일
										map.put("todoYn", "Y");
									}
								}
							}


							// 방 배정 로직 시작

							// chatClassId, chatClassDetailId 있는 지 체크 (학생이 이미 방에 들어가 있는지 조회)
							if(true == ValidationCheckUtil.emptyCheck(chatClassId) && true == ValidationCheckUtil.emptyCheck(chatClassDetailId)){
								// 있으면
								// 방 조회
								List<Map<String, Object>> classListMap = webUserClassSqlMapDAO.selectUserClass(paramMap);
								int classListMapSize = classListMap.size();

								if(1==classListMapSize){
									map.put("rows", classListMap);
									map.put("screenYn", classListMap.get(0).get("screenYn"));
								}else{
									map.put("msgDesc", "개설된 방이 없습니다. 잠시 후 다시 시도해 주시기 바랍니다.");
								}

							}else{
								// 없으면
								// 오늘 방에 들어왔는지 조회
								List<Map<String, Object>> classUserListMap = webClassUserRelationSqlMapDAO.selectClassUserRelationCheckToday(selectMap);
								int classUserListMapSize = classUserListMap.size();

								if(0<classUserListMapSize){
									map.put("rows", classUserListMap);
									map.put("screenYn", classUserListMap.get(0).get("screenYn"));
								}else{
									// 없으면
									// 현재 열려있는 방 리스트 조회 (방에 사람이 없는)
									// 1. 선생님이 있다면
									// 2. 방에 사람이 없는 곳으로

									// 선생님이 있는 방 리스트 조회 (있으면 제일 학생이 없는 방 식별자 조회)
									paramMap.put("sbCompanyId", listMap.get(0).get("sbCompanyId"));
									List<Map<String, Object>> classManagerListMap = webUserClassSqlMapDAO.selectListUserClassManager(paramMap);
									int classManageListMapSize = classManagerListMap.size();

									if(1==classManageListMapSize){
										map.put("rows", classManagerListMap);
										map.put("screenYn", classManagerListMap.get(0).get("screenYn"));
									}else{
										// 제일 학생이 없는 방 조회
										List<Map<String, Object>> classListMap = webUserClassSqlMapDAO.selectListUserClass(paramMap);
										int classListMapSize = classListMap.size();

										if(1==classListMapSize){
											map.put("rows", classListMap);
											map.put("screenYn", classListMap.get(0).get("screenYn"));
										}else{
											map.put("msgDesc", "입실할 수 있는 방이 없습니다. 잠시 후 다시 시도해 주시기 바랍니다.");
										}
									}
								}
							}

						}else{
							map.put("checkYn", "N");
						}

					}else{
						map.put("checkYn", "N");
					}

				}else if(("M").equals(type)){
					listMap = webTokenHistSqlMapDAO.selectTokenHistCheckManager(paramMap);
					listMapSize = listMap.size();

					if(1==listMapSize){
						String timeDiffYn = String.valueOf(listMap.get(0).get("timeDiffYn"));

						if(("Y").equals(timeDiffYn)){
							map.put("checkYn", "Y");

							map.put("loginId", listMap.get(0).get("loginId"));
							map.put("sbCompanyId", listMap.get(0).get("sbCompanyId"));
							map.put("sbUserId", listMap.get(0).get("sbUserId"));
							map.put("userName", listMap.get(0).get("userName"));
							map.put("sbManagerId", listMap.get(0).get("sbManagerId"));
							map.put("managerName", listMap.get(0).get("managerName"));
							map.put("endYn", listMap.get(0).get("endYn"));
							map.put("sbLinkServiceId", listMap.get(0).get("sbLinkServiceId"));

							map.put("token", paramMap.get("token"));

							map.put("msgCode", Constants.OK);
						}else{
							map.put("checkYn", "N");
						}
					}else{
						map.put("checkYn", "N");
					}
				}else{
					map.put("checkYn", "N");
				}

				// N일 때만 msgDesc 추가
				if(("N").equals(String.valueOf(map.get("checkYn")))){
					map.put("msgDesc","토큰이 만료되었거나 잘못되었습니다.\n다시 시도해주시기 바랍니다.");
				}
			}

		}catch (Exception e) {
			e.printStackTrace();
            throw e;
		}
		log.debug("WebTokenHistServiceImpl selectTokenHistCheck END");
		return map;
	}
}
