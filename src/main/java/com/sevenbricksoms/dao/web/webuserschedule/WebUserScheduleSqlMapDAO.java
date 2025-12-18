package com.sevenbricksoms.dao.web.webuserschedule;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Repository
public class WebUserScheduleSqlMapDAO extends SqlSessionDaoSupport {

    @Autowired
    private SqlSessionTemplate sqlSessionTemplate;

    @PostConstruct
    void init() {
        setSqlSessionTemplate(sqlSessionTemplate);
    }

    /**
     * 플래너 - 주간스케줄 리스트 조회 (List)
     *
     * @param paramMap
     * @return
     * @throws DataAccessException
     */
    public List<Map<String, Object>> selectScheduleList(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserScheduleSqlMapDAO selectScheduleList START");
        String sqlId = "WebUserSchedule.selectScheduleList";
        log.debug("WebUserScheduleSqlMapDAO selectScheduleList END");
        return getSqlSession().selectList(sqlId, paramMap);
    }

    /**
     * 플래너 - 주간스케줄 존재 여부
     *
     * @param paramMap
     * @return
     * @throws DataAccessException
     */
    public String selectExistingSchedule(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserScheduleSqlMapDAO selectExistingSchedule START");
        String sqlId = "WebUserSchedule.selectExistingSchedule";
        log.debug("WebUserScheduleSqlMapDAO selectExistingSchedule END");
        return getSqlSession().selectOne(sqlId, paramMap);
    }

    /**
     * 플래너 - 주간스케줄 등록
     * @param paramMap
     * @return
     * @throws DataAccessException
     */
    public void insertSchedule(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserScheduleSqlMapDAO insertSchedule START");
        String sqlId = "WebUserSchedule.insertSchedule";
        log.debug("WebUserScheduleSqlMapDAO insertSchedule END");
        getSqlSession().insert(sqlId, paramMap);
    }

    /**
     * 플래너 - 주간스케줄 업데이트
     * @param paramMap
     * @return
     * @throws DataAccessException
     */
    public void updateSchedule(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserScheduleSqlMapDAO updateSchedule START");
        String sqlId = "WebUserSchedule.updateSchedule";
        log.debug("WebUserScheduleSqlMapDAO updateSchedule END");
        getSqlSession().update(sqlId, paramMap);
    }

    /**
     * 플래너 - 주간스케줄 삭제
     * @param paramMap
     * @return
     * @throws DataAccessException
     */
    public void deleteSchedule(HashMap<String, Object> paramMap)
            throws DataAccessException {
        log.debug("WebUserScheduleSqlMapDAO deleteSchedule START");
        String sqlId = "WebUserSchedule.deleteSchedule";
        log.debug("WebUserScheduleSqlMapDAO deleteSchedule END");
        getSqlSession().update(sqlId, paramMap);
    }
}
