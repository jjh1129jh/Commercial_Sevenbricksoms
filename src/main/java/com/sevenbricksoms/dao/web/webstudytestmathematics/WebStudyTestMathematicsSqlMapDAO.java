package com.sevenbricksoms.dao.web.webstudytestmathematics;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Repository
public class WebStudyTestMathematicsSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 수학 테스트 결과 리스트 조회
	 * 
	 * 
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestMathematics(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectListStudyTestMathematics START");
		String sqlId = "WebStudyTestMathematics.selectListStudyTestMathematics";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectListStudyTestMathematics END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수학 테스트 결과 리스트 조회 (주간 학습 보고서)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestMathematicsTestReportWeek(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectListStudyTestMathematicsTestReportWeek START");
		String sqlId = "WebStudyTestMathematics.selectListStudyTestMathematicsTestReportWeek";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectListStudyTestMathematicsTestReportWeek END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수학 테스트 결과 리스트 조회 (월간 학습 보고서)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestMathematicsTestReportMonth(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectListStudyTestMathematicsTestReportMonth START");
		String sqlId = "WebStudyTestMathematics.selectListStudyTestMathematicsTestReportMonth";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectListStudyTestMathematicsTestReportMonth END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수학 테스트 결과 레벨 그룹 리스트 조회 (월간 학습 보고서)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestMathematicsTestReportMonthLevelGroup(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectListStudyTestMathematicsTestReportMonthLevelGroup START");
		String sqlId = "WebStudyTestMathematics.selectListStudyTestMathematicsTestReportMonthLevelGroup";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectListStudyTestMathematicsTestReportMonthLevelGroup END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수학 테스트 결과 어제 학습 회차 갯수 조회 (배치)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestMathematicsCountStudyMonthBatch(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectListStudyTestMathematicsCountStudyMonthBatch START");
		String sqlId = "WebStudyTestMathematics.selectListStudyTestMathematicsCountStudyMonthBatch";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectListStudyTestMathematicsCountStudyMonthBatch END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수학 테스트 결과 체험 학생 리스트 조회(배치)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestMathematicsUserTypeD(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectListStudyTestMathematicsUserTypeD START");
		String sqlId = "WebStudyTestMathematics.selectListStudyTestMathematicsUserTypeD";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectListStudyTestMathematicsUserTypeD END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 월간 학습 보고서 평균 정답률, 상위 조회 (배치)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestMathematicsAverageScoreBatch(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectStudyTestMathematicsAverageScoreBatch START");
		String sqlId = "WebStudyTestMathematics.selectStudyTestMathematicsAverageScoreBatch";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectStudyTestMathematicsAverageScoreBatch END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수학 테스트 결과 상세 조회
	 * 
	 * 
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestMathematics(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectStudyTestMathematics START");
		String sqlId = "WebStudyTestMathematics.selectStudyTestMathematics";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectStudyTestMathematics END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수학 학습 가능 체크
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestMathematicsCheck(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectStudyTestMathematicsCheck START");
		String sqlId = "WebStudyTestMathematics.selectStudyTestMathematicsCheck";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectStudyTestMathematicsCheck END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 학습 최초 테스트 조회
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectFirstStudyTestMathematics(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectFirstStudyTestMathematics START");
		String sqlId = "WebStudyTestMathematics.selectFirstStudyTestMathematics";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectFirstStudyTestMathematics END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 학습 최초 테스트 조회
	 * 
	 * 
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectReviewStudyTestMathematicsCount(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectReviewStudyTestMathematicsCount START");
		String sqlId = "WebStudyTestMathematics.selectReviewStudyTestMathematicsCount";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectReviewStudyTestMathematicsCount END");
		return getSqlSession().selectList(sqlId, paramMap);
	}
	
	/**
	 * 학습 레벨 갯수 조회 (한 달에 한 번 바꾸기 위한 조회)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectMathematicsLevelCount(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectMathematicsLevelCount START");
		String sqlId = "WebStudyTestMathematics.selectMathematicsLevelCount";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectMathematicsLevelCount END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수학 테스트 결과 마지막 챕터 조회
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestMathematicsLastChapter(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectStudyTestMathematicsLastChapter START");
		String sqlId = "WebStudyTestMathematics.selectStudyTestMathematicsLastChapter";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectStudyTestMathematicsLastChapter END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수학 테스트 결과 학습챕터 조회 (배치)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestMathematicsChapterCountBatch(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectStudyTestMathematicsChapterCountBatch START");
		String sqlId = "WebStudyTestMathematics.selectStudyTestMathematicsChapterCountBatch";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectStudyTestMathematicsChapterCountBatch END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 수학 테스트 결과 조회 (진단 보고서)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestMathematicsLevelTestReport(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO selectStudyTestMathematicsLevelTestReport START");
		String sqlId = "WebStudyTestMathematics.selectStudyTestMathematicsLevelTestReport";
		log.debug("WebStudyTestMathematicsSqlMapDAO selectStudyTestMathematicsLevelTestReport END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 학습 테스트 결과 등록 (최초)
	 * 
	 * 
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int insertStudyTestMathematicsFirst(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO insertStudyTestMathematicsFirst START");
		String sqlId = "WebStudyTestMathematics.insertStudyTestMathematicsFirst";
		log.debug("WebStudyTestMathematicsSqlMapDAO insertStudyTestMathematicsFirst END");
		return getSqlSession().insert(sqlId, paramMap);
	}
	
	/**
	 * 학습 테스트 결과 등록 (반복)
	 * 
	 * 
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int insertStudyTestMathematicsReview(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO insertStudyTestMathematicsReview START");
		String sqlId = "WebStudyTestMathematics.insertStudyTestMathematicsReview";
		log.debug("WebStudyTestMathematicsSqlMapDAO insertStudyTestMathematicsReview END");
		return getSqlSession().insert(sqlId, paramMap);
	}
	
	/**
	 * 학습 테스트 결과 등록 (진단평가)
	 * 
	 * 
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int insertStudyTestMathematicsLevelTest(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO insertStudyTestMathematicsLevelTest START");
		String sqlId = "WebStudyTestMathematics.insertStudyTestMathematicsLevelTest";
		log.debug("WebStudyTestMathematicsSqlMapDAO insertStudyTestMathematicsLevelTest END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 체험 학생 사용 여부 수정
	 *
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int updateStudyTestMathematicsUseYnUserTypeD(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestMathematicsSqlMapDAO updateStudyTestMathematicsUseYnUserTypeD START");
		String sqlId = "WebStudyTestMathematics.updateStudyTestMathematicsUseYnUserTypeD";
		log.debug("WebStudyTestMathematicsSqlMapDAO updateStudyTestMathematicsUseYnUserTypeD END");
		return getSqlSession().update(sqlId, paramMap);
	}
}
