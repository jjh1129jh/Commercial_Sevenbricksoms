package com.sevenbricksoms.service.web.webuserschedule;

import java.util.HashMap;

public interface WebUserScheduleService {
    HashMap<String, Object> selectScheduleList(HashMap<String, Object> paramMap) throws Exception;
    HashMap<String, Object> updateSchedule(HashMap<String, Object> paramMap) throws Exception;
    HashMap<String, Object> updateScheduleRange(HashMap<String, Object> paramMap) throws Exception;
    HashMap<String, Object> deleteSchedule(HashMap<String, Object> paramMap) throws Exception;
    HashMap<String, Object> selectExistingSchedule(HashMap<String, Object> paramMap) throws Exception;
}
