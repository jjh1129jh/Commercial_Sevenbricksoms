package com.sevenbricksoms.batch;

import com.sevenbricksoms.dao.web.webclassuserrelation.WebClassUserRelationSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakao.WebKakaoSqlMapDAO;
import com.sevenbricksoms.dao.web.webkakaotemplate.WebKakaoTemplateSqlMapDAO;
import com.sevenbricksoms.dao.web.webtodo.WebTodoSqlMapDAO;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class YesterdayTodoBatch {

    private static String senderPhoneNumber;

    @Value("${senderPhoneNumber}")
    public void setSenderPhoneNumber(String value){
        senderPhoneNumber = value;
    }

    @Autowired
    private WebClassUserRelationSqlMapDAO webClassUserRelationSqlMapDAO;

    @Autowired
    private WebTodoSqlMapDAO webTodoSqlMapDAO;

    @Autowired
    private WebKakaoSqlMapDAO webKakaoSqlMapDAO;

    @Autowired
    private WebKakaoTemplateSqlMapDAO webKakaoTemplateSqlMapDAO;

	@Autowired
	private LogHistoryService logHistoryService;

    //https://blog.naver.com/lovemema/140200056062
//    @Scheduled(fixedDelay = 30000000) // 5분마다 실행
//    @Scheduled(cron = "0 0 3 * * *") // 매일 3시 실행
    public void go() {
        log.debug("****************** YesterdayTodoBatch START ******************");

        boolean check = true;

		StringBuffer errorMsg = new StringBuffer();

        try{
            HashMap<String, Object> selectMap = new HashMap<String, Object>();
            HashMap<String, Object> insertMap = new HashMap<String, Object>();
            HashMap<String, Object> kakaoSelectMap = new HashMap<String, Object>();
            HashMap<String, Object> kakaoInsertMap = new HashMap<String, Object>();

            String tId = String.valueOf(System.currentTimeMillis());

            insertMap.put("regId", "BatchSystem");
            insertMap.put("modId", "BatchSystem");
            insertMap.put("tId", tId);

            kakaoInsertMap.put("regId", "BatchSystem");
            kakaoInsertMap.put("modId", "BatchSystem");
            kakaoInsertMap.put("tId", tId);


            // 어제 날짜 조회
            LocalDate today = LocalDate.now(); // 오늘 날짜
            LocalDate yesterday = today.minusDays(1); // 어제 날짜
            log.debug("today     : "+today);
            log.debug("yesterday : "+yesterday);

            DayOfWeek dayOfWeek = yesterday.getDayOfWeek();
            int dayOfWeekNum = dayOfWeek.getValue();

            log.debug("dayOfWeekNum : "+dayOfWeekNum);
            
            
            // 월요일 : 1, 화요일 : 2, ..., 토요일 : 6, 일요일 : 7
            // 어제 날짜가 토요일, 일요일인 경우 배치 x
            if(6 != dayOfWeekNum && 7 != dayOfWeekNum){
                selectMap.put("searchDate", yesterday);
                selectMap.put("searchStartDateTime", String.valueOf(yesterday).concat(" 15:00:00")); // 입실시간이 3시 이후

                // 대상자 리스트 조회
                List<Map<String, Object>> userListMap = webClassUserRelationSqlMapDAO.selectListClassUserRelationBatch(selectMap);
                int userListSize = userListMap.size();


                // 알림톡 템플릿 조회
                String templateCode = "024090000768";
                kakaoSelectMap.put("templateCode", templateCode);
                List<Map<String, Object>> templateListMap = webKakaoTemplateSqlMapDAO.selectKakaoTemplate(kakaoSelectMap);

                String kakaoTemplateContent = String.valueOf(templateListMap.get(0).get("content"));


                if(0<userListSize){
                    for(int i=0; i<userListSize; i++){
                        String sbUserId          = String.valueOf(userListMap.get(i).get("sbUserId"));
                        String userName          = String.valueOf(userListMap.get(i).get("userName"));
                        String gradeName         = String.valueOf(userListMap.get(i).get("gradeName"));
                        String minStartDate      = String.valueOf(userListMap.get(i).get("minStartDate"));
                        String totalTimeDiff     = String.valueOf(userListMap.get(i).get("totalTimeDiff"));
                        String parentPhoneNumber = String.valueOf(userListMap.get(i).get("parentPhoneNumber"));
                        String kakaoContent = kakaoTemplateContent;

                        // 학습시간 변환
                        String [] totalTimeDiffArr = totalTimeDiff.split(":");
                        String hour = totalTimeDiffArr[0];
                        String min  = totalTimeDiffArr[1];
                        String sec  = totalTimeDiffArr[2];

                        String tempTotalTimeDiff = "";

                        if(!("00").equals(hour)){
                            if(("0").equals(String.valueOf(hour.charAt(0)))){
                                hour = hour.substring(1);
                            }

                            tempTotalTimeDiff = tempTotalTimeDiff.concat(hour).concat("시간 ");
                        }

                        if(!("00").equals(min)){
                            if(("0").equals(String.valueOf(min.charAt(0)))){
                                min = min.substring(1);
                            }
                            tempTotalTimeDiff = tempTotalTimeDiff.concat(min).concat("분 ");
                        }

                        tempTotalTimeDiff = tempTotalTimeDiff.substring(0, tempTotalTimeDiff.lastIndexOf(" "));

                        kakaoContent = kakaoContent.replace("#{학생명}", userName);
                        kakaoContent = kakaoContent.replace("#{학년}", gradeName);
                        kakaoContent = kakaoContent.replace("#{시작시간}", minStartDate);
                        kakaoContent = kakaoContent.replace("#{숙제시간}", tempTotalTimeDiff);


                        selectMap.put("sbUserId", userListMap.get(i).get("sbUserId"));

                        // 대상자 오늘할일 리스트 조회
                        List<Map<String, Object>> todoListMap = webTodoSqlMapDAO.selectListTodoBatch(selectMap);
                        int todoListMapSize = todoListMap.size();

                        String studyHistContent = "";
                        if(0<todoListMapSize){
                            for(int j=0; j<todoListMapSize; j++){
                                String todoTitle = String.valueOf(todoListMap.get(j).get("title"));
                                String todoContent = String.valueOf(todoListMap.get(j).get("content"));

                                studyHistContent = studyHistContent.concat("- ").concat(todoTitle).concat(" : ").concat(todoContent).concat("\n"); // ex) - 수학 : 연산 A,B 2장씩
                            }
                        }

                        kakaoContent = kakaoContent.replace("#{학습내역}", studyHistContent);


                        // 알림톡 등록
                        kakaoInsertMap.put("chatKakaoId", ("K").concat(String.valueOf(System.currentTimeMillis())));
                        kakaoInsertMap.put("sbUserId", sbUserId);
                        kakaoInsertMap.put("userName", userName);
                        kakaoInsertMap.put("receiver", parentPhoneNumber);
                        kakaoInsertMap.put("templateCode", templateCode);
                        kakaoInsertMap.put("state", "R");
                        kakaoInsertMap.put("popbillState", "0");
                        kakaoInsertMap.put("kakaoType", "YT");
                        kakaoInsertMap.put("sender", senderPhoneNumber);

                        kakaoInsertMap.put("content", kakaoContent);

                        webKakaoSqlMapDAO.insertKakao(kakaoInsertMap);
                    }
                }
            }

        }catch(Exception e){
            log.debug("Exception YesterdayTodoBatch - run" + e.getMessage());
            errorMsg.append(e);
            check = false;
        }finally {

			try {
				HashMap<String, Object> visitLogParamMap = new HashMap<String, Object>();
				HashMap<String, Object> insertMap = new HashMap<String, Object>();

                insertMap.put("service", "YesterdayTodoBatch");
				insertMap.put("serviceName", "어제 학습 내역 등록 배치");
				if(true != check){
					insertMap.put("resultCode", "ERROR");
				}else{
					insertMap.put("resultCode", "SUCCESS");
				}
				insertMap.put("resultMsg", String.valueOf(errorMsg));
                insertMap.put("sbManagerId", "BatchSystem");
                insertMap.put("sbUserId", "BatchSystem");

				logHistoryService.insertLogHistory(insertMap, visitLogParamMap);
			} catch (Exception e) {
				e.printStackTrace();
			}
        }
        log.debug("****************** YesterdayTodoBatch END   ******************");
    }
}
