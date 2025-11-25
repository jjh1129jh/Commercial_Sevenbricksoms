package com.sevenbricksoms.controller.web.webtokenhist;

import com.sevenbricksoms.init.ManagerDraftAction;
import com.sevenbricksoms.service.common.loghistory.LogHistoryService;
import com.sevenbricksoms.service.web.webtokenhist.WebTokenHistService;
import com.sevenbricksoms.util.HttpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;


@Slf4j
@Controller
public class WebTokenHistController extends ManagerDraftAction{

	@Autowired 
	private WebTokenHistService webTokenHistService;

	@Autowired
	private LogHistoryService logHistoryService;

	@Value("${defaultSessionTime}")
	int defaultSessionTime;

	/**
	 * 토큰 체크
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webtokenhist/selectTokenHistCheck.do")
	public ModelAndView selectTokenHistCheck(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebTokenHistController selectTokenHistCheck START");

		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		HashMap<String, Object> map = new HashMap<String, Object>();
		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
//			userMap = webCheckLogin(session, request, "U");
//			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
//				return null;
//			}else{
//				paramMap.put("sbUserId", String.valueOf(userMap.get("sbUserId")));
				map = webTokenHistService.selectTokenHistCheck(paramMap);
//			}
		}catch (Exception e) {
			e.printStackTrace();
		}
		log.debug("WebTokenHistController selectTokenHistCheck END");
		return HttpUtil.makeHashToJsonModelAndView(map);
	}
}