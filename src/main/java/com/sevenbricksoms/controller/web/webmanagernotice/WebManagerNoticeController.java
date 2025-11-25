package com.sevenbricksoms.controller.web.webmanagernotice;

import com.sevenbricksoms.init.ManagerDraftAction;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;


@Slf4j
@Controller
public class WebManagerNoticeController extends ManagerDraftAction {

	/**
	 * 선생님 공지사항 화면 이동
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webmanagernotice/selectListManagerNoticeIntro.do")
	public String selectListManagerNoticeIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response) {

		log.debug("WebManagerNoticeController selectListManagerNoticeIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "M");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return "/web/login/tokenLogout";
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebManagerNoticeController selectListManagerNoticeIntro END");

		return "/web/managernotice/managernoticeSelectList";
	}
}