package com.sevenbricksoms.service.web.webuserfreetrial;


import java.util.HashMap;

public interface WebUserFreeTrialService {

    HashMap<String, Object> insertFreeTrial(HashMap<String, Object> paramMap) throws Exception;

    boolean promotionCheck(HashMap<String, Object> paramMap) throws Exception;
}
