package com.sevenbricksoms.controller.web.webbrowsercontroller;

import com.sevenbricksoms.init.ManagerDraftAction;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;


@Slf4j
@Controller
public class WebBrowserController extends ManagerDraftAction{

	/**
	 * 브라우저 업데이트 화면 이동
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webbrowser/browserIntro.do")
	public String browserIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebLoginController browserIntro START");

		log.debug("WebLoginController browserIntro END");
		
		return "/web/browser/browser";
	}
}