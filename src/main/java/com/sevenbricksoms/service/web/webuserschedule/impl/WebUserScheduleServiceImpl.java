package com.sevenbricksoms.service.web.webuserschedule.impl;

import com.sevenbricksoms.constants.Constants;
import com.sevenbricksoms.dao.web.webuserschedule.WebUserScheduleSqlMapDAO;
import com.sevenbricksoms.service.web.webuserschedule.WebUserScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service("WebUserScheduleService")
public class WebUserScheduleServiceImpl implements WebUserScheduleService {

    @Autowired
    private WebUserScheduleSqlMapDAO webUserScheduleSqlMapDAO;

    /**
     * 플래너 - 주간스케줄 리스트 조회
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> selectScheduleList(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserScheduleServiceImpl selectScheduleList START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        log.debug("sbUserId    : "+paramMap.get("sbUserId"));
        log.debug("seasonType  : "+paramMap.get("seasonType"));

        try {
            boolean check = true;

            String sbUserId = String.valueOf(paramMap.get("sbUserId"));
            String seasonType = String.valueOf(paramMap.get("seasonType"));

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(seasonType)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","학기&방학 정보가 없습니다.");
            }

            if (check) {
                List<Map<String, Object>> scheduleList = webUserScheduleSqlMapDAO.selectScheduleList(paramMap);

                map.put("msgCode", Constants.OK);
                map.put("rows", scheduleList);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserScheduleServiceImpl selectScheduleList END");
        return map;
    }
    
    /**
     * 플래너 - 주간스케줄 등록 및 업데이트
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> updateSchedule(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserScheduleServiceImpl updateSchedule START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        log.debug("sbUserId             : "+paramMap.get("sbUserId"));
        log.debug("seasonType           : "+paramMap.get("seasonType"));
        log.debug("planActivityCode     : "+paramMap.get("planActivityCode"));
        log.debug("activityName         : "+paramMap.get("activityName"));
        log.debug("selectedTime         : "+paramMap.get("selectedTime"));
        log.debug("selectedDay          : "+paramMap.get("selectedDay"));

        try {
            boolean check = true;

            String sbUserId = String.valueOf(paramMap.get("sbUserId"));
            String seasonType = String.valueOf(paramMap.get("seasonType"));
            String selectedTime = String.valueOf(paramMap.get("selectedTime"));
            String selectedDay = String.valueOf(paramMap.get("selectedDay"));

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(seasonType)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","학기&방학 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(selectedTime)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","시간 정보가 없습니다.");
            }
            
            if (StringUtils.isEmpty(selectedDay)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","요일 정보가 없습니다.");
            }

            if (check) {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String tId = String.valueOf(System.currentTimeMillis());
                String tDate = simpleDateFormat.format(Long.parseLong(tId));
                String idPrefix = "WS".concat(String.valueOf(System.currentTimeMillis()));

                paramMap.put("tId",tId);
                paramMap.put("tDate",tDate);
                paramMap.put("idPrefix", idPrefix);

                String[] timeArr = selectedTime.split(",");
                String[] dayArr = selectedDay.split(",");

                for (String dayOfWeek : dayArr) {

                    for (String startTime : timeArr) {

                        paramMap.put("dayOfWeek", Integer.parseInt(dayOfWeek.trim()));
                        paramMap.put("startTime", startTime.trim());

                        String scheduleId = webUserScheduleSqlMapDAO.selectExistingSchedule(paramMap);

                        if (StringUtils.isEmpty(scheduleId)) {
                            webUserScheduleSqlMapDAO.insertSchedule(paramMap);
                        } else {
                            paramMap.put("chatWeeklyScheduleId", scheduleId);;
                            webUserScheduleSqlMapDAO.updateSchedule(paramMap);
                        }

                    }

                }

                map.put("msgCode", Constants.OK);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserScheduleServiceImpl updateSchedule END");
        return map;
    }

    /**
     * 플래너 - 주간스케줄 등록 및 업데이트 (범위 지정)
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> updateScheduleRange(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserScheduleServiceImpl updateScheduleRange START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        log.debug("sbUserId             : "+paramMap.get("sbUserId"));
        log.debug("seasonType           : "+paramMap.get("seasonType"));
        log.debug("planActivityCode     : "+paramMap.get("planActivityCode"));
        log.debug("activityName         : "+paramMap.get("activityName"));
        log.debug("firstTime            : "+paramMap.get("firstTime"));
        log.debug("lastTime             : "+paramMap.get("lastTime"));
        log.debug("selectedDay          : "+paramMap.get("selectedDay"));

        try {
            boolean check = true;

            String sbUserId = String.valueOf(paramMap.get("sbUserId"));
            String seasonType = String.valueOf(paramMap.get("seasonType"));
            String planActivityCode = String.valueOf(paramMap.get("planActivityCode"));
            String firstTime = String.valueOf(paramMap.get("firstTime"));
            String lastTime = String.valueOf(paramMap.get("lastTime"));
            String selectedDay = String.valueOf(paramMap.get("selectedDay"));

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(seasonType)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","학기&방학 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(planActivityCode)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","활동 타입 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(firstTime)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","시작 시간 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(lastTime)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","종료 시간 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(selectedDay)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","요일 정보가 없습니다.");
            }

            if (check) {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String tId = String.valueOf(System.currentTimeMillis());
                String tDate = simpleDateFormat.format(Long.parseLong(tId));
                String idPrefix = "WS".concat(String.valueOf(System.currentTimeMillis()));

                paramMap.put("tId",tId);
                paramMap.put("tDate",tDate);
                paramMap.put("idPrefix", idPrefix);

                String selectedTime = "";
                List<String> timeList = new ArrayList<>();

                // 시작 시간과 종료 시간을 숫자로 변환
                int start = Integer.parseInt(firstTime); // ex) 0600
                int end = Integer.parseInt(lastTime);   // ex) 0800 (실제 선택은 08:30)

                int current = start;

                // 루프를 돌며 시간을 리스트에 담기
                while (current <= end) {
                    // 4자리 문자열 포맷
                    String timeStr = String.format("%04d", current);
                    timeList.add(timeStr);

                    // 30분씩 증가
                    int hour = current / 100;
                    int min = current % 100;

                    min += 30;
                    if (min >= 60) {
                        hour += 1;
                        min = 0;
                    }

                    current = (hour * 100) + min;
                }

                selectedTime = String.join(",", timeList);

                String[] timeArr = selectedTime.split(",");
                String[] dayArr = selectedDay.split(",");

                for (String dayOfWeek : dayArr) {

                    for (String startTime : timeArr) {

                        paramMap.put("dayOfWeek", Integer.parseInt(dayOfWeek.trim()));
                        paramMap.put("startTime", startTime.trim());

                        String scheduleId = webUserScheduleSqlMapDAO.selectExistingSchedule(paramMap);

                        if (StringUtils.isEmpty(scheduleId)) {
                            webUserScheduleSqlMapDAO.insertSchedule(paramMap);
                        } else {
                            paramMap.put("chatWeeklyScheduleId", scheduleId);;
                            webUserScheduleSqlMapDAO.updateSchedule(paramMap);
                        }

                    }

                }

                map.put("msgCode", Constants.OK);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserScheduleServiceImpl updateScheduleRange END");
        return map;
    }

    /**
     * 플래너 - 주간스케줄 삭제
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> deleteSchedule(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserScheduleServiceImpl deleteSchedule START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        log.debug("sbUserId             : "+paramMap.get("sbUserId"));
        log.debug("seasonType           : "+paramMap.get("seasonType"));
        log.debug("selectedTime         : "+paramMap.get("selectedTime"));
        log.debug("selectedDay          : "+paramMap.get("selectedDay"));

        try {
            boolean check = true;

            String sbUserId = String.valueOf(paramMap.get("sbUserId"));
            String seasonType = String.valueOf(paramMap.get("seasonType"));
            String selectedTime = String.valueOf(paramMap.get("selectedTime"));
            String selectedDay = String.valueOf(paramMap.get("selectedDay"));

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","사용자 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(seasonType)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","학기&방학 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(selectedTime)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","시간 정보가 없습니다.");
            }

            if (StringUtils.isEmpty(selectedDay)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","요일 정보가 없습니다.");
            }

            if (check) {

                if (!"A".equals(selectedTime) && !"A".equals(selectedDay)) {
                    // 개별 초기화
                    String[] timeArr = selectedTime.split(",");
                    String[] dayArr = selectedDay.split(",");

                    List<Map<String, Object>> scheduleList = new ArrayList<>();

                    for (String dayOfWeek : dayArr) {
                        for (String startTime : timeArr) {
                            Map<String, Object> scheduleItem = new HashMap<>(paramMap);

                            scheduleItem.put("dayOfWeek", Integer.parseInt(dayOfWeek.trim()));
                            scheduleItem.put("startTime", startTime.trim());

                            scheduleList.add(scheduleItem);
                        }
                    }

                    paramMap.put("scheduleList", scheduleList);
                }

                webUserScheduleSqlMapDAO.deleteSchedule(paramMap);

                map.put("msgCode", Constants.OK);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserScheduleServiceImpl deleteSchedule END");
        return map;
    }

    /**
     * 플래너 - 주간스케줄 등록 여부
     * @param paramMap
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor={Exception.class}, propagation = Propagation.REQUIRES_NEW)
    public HashMap<String,Object> selectExistingSchedule(HashMap<String, Object> paramMap) throws Exception {

        log.debug("WebUserScheduleServiceImpl selectExistingSchedule START");

        HashMap<String, Object> map = new HashMap<String, Object>();

        log.debug("sbUserId    : "+paramMap.get("sbUserId"));

        try {
            boolean check = true;

            String sbUserId = String.valueOf(paramMap.get("sbUserId"));

            if (StringUtils.isEmpty(sbUserId)) {
                check = false;
                map.put("msgCode", Constants.FAIL);
                map.put("msgDesc","사용자 정보가 없습니다.");
            }

            if (check) {
                paramMap.put("useYn", "Y");

                String scheduleId = webUserScheduleSqlMapDAO.selectExistingSchedule(paramMap);

                map.put("msgCode", Constants.OK);
                map.put("isExist", StringUtils.isNotEmpty(scheduleId));
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        log.debug("WebUserScheduleServiceImpl selectExistingSchedule END");
        return map;
    }

}
