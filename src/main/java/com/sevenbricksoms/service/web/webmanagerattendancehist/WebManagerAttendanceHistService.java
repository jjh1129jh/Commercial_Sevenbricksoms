package com.sevenbricksoms.service.web.webmanagerattendancehist;

import java.util.HashMap;


public interface WebManagerAttendanceHistService {

	public HashMap<String, Object> selectListManagerAttendanceHist(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectManagerAttendanceHistEndYnCheck(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> insertManagerAttendanceHist(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateManagerAttendanceHist(HashMap<String, Object> paramMap) throws Exception;

}
