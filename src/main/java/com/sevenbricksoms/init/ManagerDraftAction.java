package com.sevenbricksoms.init;

import com.sevenbricksoms.service.api.ebsapi.EbsApiService;
import com.sevenbricksoms.service.web.webtokenhist.WebTokenHistService;
import com.sevenbricksoms.util.ValidationCheckUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;

@Slf4j
public class ManagerDraftAction {

	@Autowired
	private EbsApiService ebsApiService;

	@Autowired
	private WebTokenHistService webTokenHistService;

	public boolean adminCheckLogin(HttpSession session) throws Exception {
		if (session == null) {
			return false;
		}
		String ntsoftId = (String) session.getAttribute("ntsoftId");
		String ntsoftManagerId = (String) session.getAttribute("ntsoftManagerId");
		String ntsoftManagerName = (String) session.getAttribute("ntsoftManagerName");
		String managerType = (String) session.getAttribute("managerType");
		String sbCompanyId = (String) session.getAttribute("sbCompanyId");
		log.debug("======================== MANAGER CHECKLOGIN START =========================");
		log.debug("ntsoftId             : "+ ntsoftId);
		log.debug("ntsoftManagerId      : "+ ntsoftManagerId);
		log.debug("ntsoftManagerName    : "+ ntsoftManagerName);
		log.debug("managerType          : "+ managerType);
		log.debug("sbCompanyId          : "+ sbCompanyId);
		log.debug("========================= MANAGER CHECKLOGIN END ==========================");
		if ((ntsoftId == null) || ("".equals(ntsoftId)) || (ntsoftManagerId == null) || ("".equals(ntsoftManagerId))) {
			return false;
		}
		
		if (managerType.equals("MA") || managerType.equals("GU")) {
			return false;
		}
		return true;
	}
	
	public boolean adminCheckLogin(HttpSession session,String t) throws Exception {
		if (session == null) {
			return false;
		}
		String ntsoftId = (String) session.getAttribute("ntsoftId");
		String ntsoftManagerId = (String) session.getAttribute("ntsoftManagerId");
		String ntsoftManagerName = (String) session.getAttribute("ntsoftManagerName");
		String managerType = (String) session.getAttribute("managerType");
		String sbCompanyId = (String) session.getAttribute("sbCompanyId");
		log.debug("======================== MANAGER CHECKLOGIN START =========================");
		log.debug("ntsoftId             : "+ ntsoftId);
		log.debug("ntsoftManagerId      : "+ ntsoftManagerId);
		log.debug("ntsoftManagerName    : "+ ntsoftManagerName);
		log.debug("managerType          : "+ managerType);
		log.debug("sbCompanyId          : "+ sbCompanyId);
		log.debug("========================= MANAGER CHECKLOGIN END ==========================");
		if ((ntsoftId == null) || ("".equals(ntsoftId)) || (ntsoftManagerId == null) || ("".equals(ntsoftManagerId))) {
			return false;
		}
		
		if (!managerType.equals(t)) {
			return false;
		}
		return true;
	}

	public boolean webCheckLogin(HttpSession session)throws Exception{
		
		if(session == null){
			return false;
		}else{


			log.debug("$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$");
			log.debug(String.valueOf(session));
			log.debug(session.getId());
			log.debug(String.valueOf(session.getAttribute("sbUserId")));
			log.debug("$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$");


			String sbUserId     = (String)session.getAttribute("sbUserId");
			String loginId      = (String)session.getAttribute("loginId");
			String userName     = (String)session.getAttribute("userName");
			log.debug("======================== USER CHECKLOGIN START =========================");
			log.debug(" sbUserId          : "+ sbUserId);
			log.debug(" loginId           : "+ loginId);
			log.debug(" userName          : "+ userName);
			log.debug("======================== USER CHECKLOGIN END ===========================");

			log.debug("======================================= session ID Start2 =======================================");
			log.debug("=============== Session ID                 :"+session.getId());
			log.debug("======================================= session ID End2   =======================================");
			if(null==sbUserId||("").equals(sbUserId)){
				return false;
			}else{
				return true;
			}
		}
	}

	public HashMap<String, Object> webCheckLogin(HttpSession session, HttpServletRequest request)throws Exception{

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		String token = "";
		token = String.valueOf(request.getHeader("token"));

		if(true != ValidationCheckUtil.emptyCheck(token)){
			token = request.getParameter("token");
		}

		log.debug("token : "+token);

		if(true == ValidationCheckUtil.emptyCheck(token)){
			HashMap<String, Object> selectMap = new HashMap<String, Object>();
			selectMap.put("token", token);

			userMap = ebsApiService.selectTokenCheck(selectMap);
			userMap.put("tokenYn", "Y");

			String checkYn = String.valueOf(userMap.get("checkYn"));
			if(("Y").equals(checkYn)){
				userMap.put("checkYn", "Y");
            }else{
				userMap.put("checkYn", "N");
            }

        }else{
			userMap.put("tokenYn", "N");
			if(session == null){
				userMap.put("checkYn", "N");
            }else{
				HashMap<String, Object> selectMap = new HashMap<String, Object>();
				selectMap.put("sbUserId", session.getAttribute("sbUserId"));

				String sbUserId     = String.valueOf(session.getAttribute("sbUserId"));
				String sbCompanyId  = String.valueOf(session.getAttribute("sbCompanyId"));
				String loginId      = String.valueOf(session.getAttribute("loginId"));
				String userName     = String.valueOf(session.getAttribute("userName"));
				String levelTestYn  = String.valueOf(session.getAttribute("levelTestYn"));
				String firstLoginYn = String.valueOf(session.getAttribute("firstLoginYn"));
				String userType     = String.valueOf(session.getAttribute("userType"));

				userMap.put("sbUserId", sbUserId);
				userMap.put("sbCompanyId", sbCompanyId);
				userMap.put("loginId", loginId);
				userMap.put("userName", userName);
				userMap.put("levelTestYn", levelTestYn);
				userMap.put("firstLoginYn", firstLoginYn);
				userMap.put("userType", userType);

				log.debug("======================== USER CHECKLOGIN START =========================");
				log.debug(" sbUserId          : "+ sbUserId);
				log.debug(" sbCompanyId       : "+ sbCompanyId);
				log.debug(" loginId           : "+ loginId);
				log.debug(" userName          : "+ userName);
				log.debug(" levelTestYn       : "+ levelTestYn);
				log.debug(" firstLoginYn      : "+ firstLoginYn);
				log.debug(" userType          : "+ userType);
				log.debug("======================== USER CHECKLOGIN END ===========================");

				if(null==sbUserId||("").equals(sbUserId)||("null").equals(sbUserId)||("NULL").equals(sbUserId)){
					userMap.put("checkYn", "N");
                }else{
					userMap.put("checkYn", "Y");
                }
            }
        }
        return userMap;
    }

	public HashMap<String, Object> webCheckTokenLogin(HttpSession session, HttpServletRequest request, String type)throws Exception{

		HashMap<String, Object> userMap = new HashMap<String, Object>();

		String token = "";
		token = String.valueOf(request.getHeader("token"));

		if(true != ValidationCheckUtil.emptyCheck(token)){
			token = request.getParameter("token");
		}

		if(true == ValidationCheckUtil.emptyCheck(token)){
			HashMap<String, Object> selectMap = new HashMap<String, Object>();
			selectMap.put("token", token);
			selectMap.put("type", type);
			selectMap.put("chatClassId", request.getParameter("chatClassId"));
			selectMap.put("chatClassDetailId", request.getParameter("chatClassDetailId"));

			userMap = webTokenHistService.selectTokenHistCheck(selectMap);

			String checkYn = String.valueOf(userMap.get("checkYn"));



			log.debug("===========================================================");
			log.debug("checkYn : "+userMap.get("checkYn"));
			log.debug("===========================================================");


			if(("Y").equals(checkYn)){
				userMap.put("checkYn", "Y");
            }else{
				userMap.put("checkYn", "N");
            }
        }

        return userMap;
    }
}
