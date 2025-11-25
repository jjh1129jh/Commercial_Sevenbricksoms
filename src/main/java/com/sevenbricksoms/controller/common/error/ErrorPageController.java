package com.sevenbricksoms.controller.common.error;

import com.sevenbricksoms.util.HttpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Controller
public class ErrorPageController implements ErrorController {

	/**
	 * <b>에러</b>
	 * 페이지 처리 없음 
	 * request: 
	 * response : msgCode, msgDesc		
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	//@RequestMapping(value="/error/errorIntro.do", method=RequestMethod.POST)
	@RequestMapping(value="/error/errorIntro.do")
	public String errorIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {
			
		log.debug("ErrorController errorIntro START");
		HashMap<String, Object> paramMap = HttpUtil.getParameterMap(request);
		List<Map<String, Object>> listMap = new ArrayList<Map<String,Object>>();
		
		try{
			listMap.add(0,paramMap);
			model.addAttribute("list",listMap);
		}catch (Exception e) {
			e.printStackTrace();
			return "/error/error";
		}
	
		log.debug("ErrorController errorIntro END");
		
		return "/error/error";
	}
}
