package com.sevenbricksoms.controller.common.loghistory;

import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.util.HttpUtil;
import com.sevenbricksoms.util.RequestLogUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;


@Slf4j
@Controller
public class LogHistoryController extends ManagerDraftAction{

	@Autowired
	private LogHistoryService logHistoryService;

	/**	
	 * 상담 정보 등록 (학생)
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/loghistory/insertLogHistory2.do")
	public ModelAndView insertLogHistory2(HttpSession session,HttpServletRequest request, HttpServletResponse response) {
				
		log.debug("LogHistoryController insertLogHistory2 START");
		
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> visitLogParamMap = RequestLogUtil.getVisitLogParameterMap(request);

		try{
			map = logHistoryService.insertLogHistory2(paramMap, visitLogParamMap);
		}catch (Exception e) {
			e.printStackTrace();
		}
		log.debug("LogHistoryController insertLogHistory2 END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}
}
