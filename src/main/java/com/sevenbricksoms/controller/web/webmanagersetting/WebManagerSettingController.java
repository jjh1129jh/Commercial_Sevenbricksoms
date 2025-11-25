package com.sevenbricksoms.controller.web.webmanagersetting;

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
public class WebManagerSettingController extends ManagerDraftAction {

	/**
	 * 선생님 설정 화면 이동
	 * 페이지 처리 없음
	 * request:
	 * response : msgCode, msgDesc
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value="/webmanagersetting/selectManagerSettingIntro.do")
	public String selectManagerSettingIntro(HttpSession session, HttpServletRequest request, HttpServletResponse response, Model model) {

		log.debug("WebManagerSettingController selectManagerSettingIntro START");

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		try{
			userMap = webCheckTokenLogin(session, request, "M");
			if(!("Y").equals(String.valueOf(userMap.get("checkYn")))){
				return "/web/login/tokenLogout";
			}else{
				model.addAttribute("managerName", userMap.get("managerName"));
				model.addAttribute("endYn", userMap.get("endYn"));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log.debug("WebManagerSettingController selectManagerSettingIntro END");

		System.out.println("======================%");
		System.out.println(model.getAttribute("managerName"));
		System.out.println(model.getAttribute("endYn"));
		System.out.println("======================%");

		return "/web/managersetting/managersettingSelect";
	}
}