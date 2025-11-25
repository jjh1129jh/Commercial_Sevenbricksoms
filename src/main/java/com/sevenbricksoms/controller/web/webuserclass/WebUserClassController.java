package com.sevenbricksoms.controller.web.webuserclass;

import com.sevenbricksoms.init.ManagerDraftAction;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;


@Slf4j
@Controller
public class WebUserClassController extends ManagerDraftAction {

	/**
	 * 학생 수업 교실 화면 이동
	 * 페이지 처리 없음 
	 * request: 
	 * response : msgCode, msgDesc
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webuserclass/selectUserClassIntro.do")
	public String selectUserClassIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {
			
		log.debug("WebUserClassController selectUserClassIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return "/web/login/tokenLogout";
			}else{
				model.addAttribute("sevenbricksYn", userMap.get("sevenbricksYn"));
				model.addAttribute("dailyKorYn", userMap.get("dailyKorYn"));
				model.addAttribute("dokdoYn", userMap.get("dokdoYn"));
				model.addAttribute("todoYn", userMap.get("todoYn"));
				model.addAttribute("screenYn", userMap.get("screenYn"));
				model.addAttribute("dailyKorToken", userMap.get("dailyKorToken"));
				model.addAttribute("sbUserId", userMap.get("sbUserId"));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebUserClassController selectUserClassIntro END");

		return "/web/userclass/userclassSelect";
	}

	/**
	 * 학생 수업 교실 화면 이동
	 * 페이지 처리 없음 
	 * request: 
	 * response : msgCode, msgDesc
	 * 
	 * @param request
	 * @param response 
	 * @return
	 */
	@RequestMapping(value="/webuserclass/selectUserClassApiIntro.do")
	public String selectUserClassApiIntro(HttpSession session,HttpServletRequest request, HttpServletResponse response, Model model) {
			
		log.debug("WebUserClassController selectUserClassApiIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "U");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return "/web/login/tokenLogout";
			}else{
				model.addAttribute("sevenbricksYn", userMap.get("sevenbricksYn"));
				model.addAttribute("dailyKorYn", userMap.get("dailyKorYn"));
				model.addAttribute("dokdoYn", userMap.get("dokdoYn"));
				model.addAttribute("todoYn", userMap.get("todoYn"));
				model.addAttribute("screenYn", userMap.get("screenYn"));
				model.addAttribute("dailyKorToken", userMap.get("dailyKorToken"));
				model.addAttribute("sbUserId", userMap.get("sbUserId"));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebUserClassController selectUserClassApiIntro END");

		return "/web/userclassapi/userclassapiSelect";
	}

}