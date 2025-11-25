package com.sevenbricksoms.dao.web.webstudytestkorean;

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
public class WebStudyTestKoreanSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 국어 테스트 결과 리스트 조회
	 * 
	 * 
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestKorean(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectListStudyTestKorean START");
		String sqlId = "WebStudyTestKorean.selectListStudyTestKorean";
		log.debug("WebStudyTestKoreanSqlMapDAO selectListStudyTestKorean END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 국어 테스트 결과 리스트 조회 (주간 학습 보고서)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestKoreanTestReportWeek(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectListStudyTestKoreanTestReportWeek START");
		String sqlId = "WebStudyTestKorean.selectListStudyTestKoreanTestReportWeek";
		log.debug("WebStudyTestKoreanSqlMapDAO selectListStudyTestKoreanTestReportWeek END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 국어 테스트 결과 리스트 조회 (월간 학습 보고서)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestKoreanTestReportMonth(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectListStudyTestKoreanTestReportMonth START");
		String sqlId = "WebStudyTestKorean.selectListStudyTestKoreanTestReportMonth";
		log.debug("WebStudyTestKoreanSqlMapDAO selectListStudyTestKoreanTestReportMonth END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 국어 테스트 결과 레벨 그룹 리스트 조회 (월간 학습 보고서)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestKoreanTestReportMonthLevelGroup(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectListStudyTestKoreanTestReportMonthLevelGroup START");
		String sqlId = "WebStudyTestKorean.selectListStudyTestKoreanTestReportMonthLevelGroup";
		log.debug("WebStudyTestKoreanSqlMapDAO selectListStudyTestKoreanTestReportMonthLevelGroup END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 국어 테스트 결과 어제 학습 회차 갯수 조회 (배치)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestKoreanCountStudyMonthBatch(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectListStudyTestKoreanCountStudyMonthBatch START");
		String sqlId = "WebStudyTestKorean.selectListStudyTestKoreanCountStudyMonthBatch";
		log.debug("WebStudyTestKoreanSqlMapDAO selectListStudyTestKoreanCountStudyMonthBatch END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 국어 테스트 결과 체험 학생 리스트 조회(배치)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestKoreanUserTypeD(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectListStudyTestKoreanUserTypeD START");
		String sqlId = "WebStudyTestKorean.selectListStudyTestKoreanUserTypeD";
		log.debug("WebStudyTestKoreanSqlMapDAO selectListStudyTestKoreanUserTypeD END");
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
	public List<Map<String, Object>> selectStudyTestKoreanAverageScoreBatch(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectStudyTestKoreanAverageScoreBatch START");
		String sqlId = "WebStudyTestKorean.selectStudyTestKoreanAverageScoreBatch";
		log.debug("WebStudyTestKoreanSqlMapDAO selectStudyTestKoreanAverageScoreBatch END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 국어 테스트 결과 상세 조회
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestKorean(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectStudyTestKorean START");
		String sqlId = "WebStudyTestKorean.selectStudyTestKorean";
		log.debug("WebStudyTestKoreanSqlMapDAO selectStudyTestKorean END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 국어 학습 가능 체크
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestKoreanCheck(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectStudyTestKoreanCheck START");
		String sqlId = "WebStudyTestKorean.selectStudyTestKoreanCheck";
		log.debug("WebStudyTestKoreanSqlMapDAO selectStudyTestKoreanCheck END");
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
	public List<Map<String, Object>> selectFirstStudyTestKorean(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectFirstStudyTestKorean START");
		String sqlId = "WebStudyTestKorean.selectFirstStudyTestKorean";
		log.debug("WebStudyTestKoreanSqlMapDAO selectFirstStudyTestKorean END");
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
	public List<Map<String, Object>> selectReviewStudyTestKoreanCount(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectReviewStudyTestKoreanCount START");
		String sqlId = "WebStudyTestKorean.selectReviewStudyTestKoreanCount";
		log.debug("WebStudyTestKoreanSqlMapDAO selectReviewStudyTestKoreanCount END");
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
	public List<Map<String, Object>> selectKoreanLevelCount(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectKoreanLevelCount START");
		String sqlId = "WebStudyTestKorean.selectKoreanLevelCount";
		log.debug("WebStudyTestKoreanSqlMapDAO selectKoreanLevelCount END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 국어 테스트 결과 마지막 챕터 조회
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestKoreanLastChapter(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectStudyTestKoreanLastChapter START");
		String sqlId = "WebStudyTestKorean.selectStudyTestKoreanLastChapter";
		log.debug("WebStudyTestKoreanSqlMapDAO selectStudyTestKoreanLastChapter END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 국어 테스트 결과 학습챕터 조회 (배치)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestKoreanChapterCountBatch(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectStudyTestKoreanChapterCountBatch START");
		String sqlId = "WebStudyTestKorean.selectStudyTestKoreanChapterCountBatch";
		log.debug("WebStudyTestKoreanSqlMapDAO selectStudyTestKoreanChapterCountBatch END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 국어 테스트 결과 조회 (진단 보고서)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestKoreanLevelTestReport(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO selectStudyTestKoreanLevelTestReport START");
		String sqlId = "WebStudyTestKorean.selectStudyTestKoreanLevelTestReport";
		log.debug("WebStudyTestKoreanSqlMapDAO selectStudyTestKoreanLevelTestReport END");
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
	public int insertStudyTestKoreanFirst(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO insertStudyTestKoreanFirst START");
		String sqlId = "WebStudyTestKorean.insertStudyTestKoreanFirst";
		log.debug("WebStudyTestKoreanSqlMapDAO insertStudyTestKoreanFirst END");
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
	public int insertStudyTestKoreanReview(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO insertStudyTestKoreanReview START");
		String sqlId = "WebStudyTestKorean.insertStudyTestKoreanReview";
		log.debug("WebStudyTestKoreanSqlMapDAO insertStudyTestKoreanReview END");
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
	public int insertStudyTestKoreanLevelTest(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO insertStudyTestKoreanLevelTest START");
		String sqlId = "WebStudyTestKorean.insertStudyTestKoreanLevelTest";
		log.debug("WebStudyTestKoreanSqlMapDAO insertStudyTestKoreanLevelTest END");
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
	public int updateStudyTestKoreanUseYnUserTypeD(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestKoreanSqlMapDAO updateStudyTestKoreanUseYnUserTypeD START");
		String sqlId = "WebStudyTestKorean.updateStudyTestKoreanUseYnUserTypeD";
		log.debug("WebStudyTestKoreanSqlMapDAO updateStudyTestKoreanUseYnUserTypeD END");
		return getSqlSession().update(sqlId, paramMap);
	}
}
