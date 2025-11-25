package com.sevenbricksoms.dao.web.webstudytestenglish;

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
public class WebStudyTestEnglishSqlMapDAO extends SqlSessionDaoSupport{

	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;

	@PostConstruct
	void init() {
		setSqlSessionTemplate(sqlSessionTemplate);
	}

	/**
	 * 영어 테스트 결과 리스트 조회
	 * 
	 * 
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestEnglish(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectListStudyTestEnglish START");
		String sqlId = "WebStudyTestEnglish.selectListStudyTestEnglish";
		log.debug("WebStudyTestEnglishSqlMapDAO selectListStudyTestEnglish END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 영어 테스트 결과 리스트 조회 (주간 학습 보고서)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestEnglishTestReportWeek(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectListStudyTestEnglishTestReportWeek START");
		String sqlId = "WebStudyTestEnglish.selectListStudyTestEnglishTestReportWeek";
		log.debug("WebStudyTestEnglishSqlMapDAO selectListStudyTestEnglishTestReportWeek END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 영어 테스트 결과 리스트 조회 (월간 학습 보고서)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestEnglishTestReportMonth(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectListStudyTestEnglishTestReportMonth START");
		String sqlId = "WebStudyTestEnglish.selectListStudyTestEnglishTestReportMonth";
		log.debug("WebStudyTestEnglishSqlMapDAO selectListStudyTestEnglishTestReportMonth END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 영어 테스트 결과 레벨 그룹 리스트 조회 (월간 학습 보고서)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestEnglishTestReportMonthLevelGroup(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectListStudyTestEnglishTestReportMonthLevelGroup START");
		String sqlId = "WebStudyTestEnglish.selectListStudyTestEnglishTestReportMonthLevelGroup";
		log.debug("WebStudyTestEnglishSqlMapDAO selectListStudyTestEnglishTestReportMonthLevelGroup END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 영어 테스트 결과 어제 학습 회차 갯수 조회 (배치)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestEnglishCountStudyMonthBatch(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectListStudyTestEnglishCountStudyMonthBatch START");
		String sqlId = "WebStudyTestEnglish.selectListStudyTestEnglishCountStudyMonthBatch";
		log.debug("WebStudyTestEnglishSqlMapDAO selectListStudyTestEnglishCountStudyMonthBatch END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 영어 테스트 결과 체험 학생 리스트 조회(배치)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectListStudyTestEnglishUserTypeD(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectListStudyTestEnglishUserTypeD START");
		String sqlId = "WebStudyTestEnglish.selectListStudyTestEnglishUserTypeD";
		log.debug("WebStudyTestEnglishSqlMapDAO selectListStudyTestEnglishUserTypeD END");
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
	public List<Map<String, Object>> selectStudyTestEnglishAverageScoreBatch(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectStudyTestEnglishAverageScoreBatch START");
		String sqlId = "WebStudyTestEnglish.selectStudyTestEnglishAverageScoreBatch";
		log.debug("WebStudyTestEnglishSqlMapDAO selectStudyTestEnglishAverageScoreBatch END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 영어 테스트 결과 상세 조회
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestEnglish(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectStudyTestEnglish START");
		String sqlId = "WebStudyTestEnglish.selectStudyTestEnglish";
		log.debug("WebStudyTestEnglishSqlMapDAO selectStudyTestEnglish END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 영어 학습 가능 체크
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestEnglishCheck(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectStudyTestEnglishCheck START");
		String sqlId = "WebStudyTestEnglish.selectStudyTestEnglishCheck";
		log.debug("WebStudyTestEnglishSqlMapDAO selectStudyTestEnglishCheck END");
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
	public List<Map<String, Object>> selectFirstStudyTestEnglish(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectFirstStudyTestEnglish START");
		String sqlId = "WebStudyTestEnglish.selectFirstStudyTestEnglish";
		log.debug("WebStudyTestEnglishSqlMapDAO selectFirstStudyTestEnglish END");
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
	public List<Map<String, Object>> selectReviewStudyTestEnglishCount(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectReviewStudyTestEnglishCount START");
		String sqlId = "WebStudyTestEnglish.selectReviewStudyTestEnglishCount";
		log.debug("WebStudyTestEnglishSqlMapDAO selectReviewStudyTestEnglishCount END");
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
	public List<Map<String, Object>> selectEnglishLevelCount(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectEnglishLevelCount START");
		String sqlId = "WebStudyTestEnglish.selectEnglishLevelCount";
		log.debug("WebStudyTestEnglishSqlMapDAO selectEnglishLevelCount END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 영어 테스트 결과 마지막 챕터 조회
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestEnglishLastChapter(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectStudyTestEnglishLastChapter START");
		String sqlId = "WebStudyTestEnglish.selectStudyTestEnglishLastChapter";
		log.debug("WebStudyTestEnglishSqlMapDAO selectStudyTestEnglishLastChapter END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 영어 테스트 결과 학습챕터 조회 (배치)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestEnglishChapterCountBatch(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectStudyTestEnglishChapterCountBatch START");
		String sqlId = "WebStudyTestEnglish.selectStudyTestEnglishChapterCountBatch";
		log.debug("WebStudyTestEnglishSqlMapDAO selectStudyTestEnglishChapterCountBatch END");
		return getSqlSession().selectList(sqlId, paramMap);
	}

	/**
	 * 영어 테스트 결과 조회 (진단 테스트)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public List<Map<String, Object>> selectStudyTestEnglishLevelTestReport(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO selectStudyTestEnglishLevelTestReport START");
		String sqlId = "WebStudyTestEnglish.selectStudyTestEnglishLevelTestReport";
		log.debug("WebStudyTestEnglishSqlMapDAO selectStudyTestEnglishLevelTestReport END");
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
	public int insertStudyTestEnglishFirst(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO insertStudyTestEnglishFirst START");
		String sqlId = "WebStudyTestEnglish.insertStudyTestEnglishFirst";
		log.debug("WebStudyTestEnglishSqlMapDAO insertStudyTestEnglishFirst END");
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
	public int insertStudyTestEnglishReview(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO insertStudyTestEnglishReview START");
		String sqlId = "WebStudyTestEnglish.insertStudyTestEnglishReview";
		log.debug("WebStudyTestEnglishSqlMapDAO insertStudyTestEnglishReview END");
		return getSqlSession().insert(sqlId, paramMap);
	}

	/**
	 * 학습 테스트 결과 등록2 (오늘 학습시 복습하는 경우)
	 *
	 *
	 * @param map
	 * @return
	 * @throws Exception
	 */
	public int insertStudyTestEnglishReview2(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO insertStudyTestEnglishReview2 START");
		String sqlId = "WebStudyTestEnglish.insertStudyTestEnglishReview2";
		log.debug("WebStudyTestEnglishSqlMapDAO insertStudyTestEnglishReview2 END");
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
	public int insertStudyTestEnglishLevelTest(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO insertStudyTestEnglishLevelTest START");
		String sqlId = "WebStudyTestEnglish.insertStudyTestEnglishLevelTest";
		log.debug("WebStudyTestEnglishSqlMapDAO insertStudyTestEnglishLevelTest END");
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
	public int updateStudyTestEnglishUseYnUserTypeD(HashMap<String, Object> paramMap)
			throws Exception {
		log.debug("WebStudyTestEnglishSqlMapDAO updateStudyTestEnglishUseYnUserTypeD START");
		String sqlId = "WebStudyTestEnglish.updateStudyTestEnglishUseYnUserTypeD";
		log.debug("WebStudyTestEnglishSqlMapDAO updateStudyTestEnglishUseYnUserTypeD END");
		return getSqlSession().update(sqlId, paramMap);
	}

}
