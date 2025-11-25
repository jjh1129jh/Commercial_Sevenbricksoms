package com.sevenbricksoms.service.web.webpaymenthist;

import java.util.HashMap;


public interface WebPaymentHistService {

	public HashMap<String, Object> selectListPaymentHist(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectPaymentHistCompleteMobile(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> insertPaymentHist(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> insertPaymentHistCoupon(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updatePaymentHist(HashMap<String, Object> paramMap) throws Exception;

}
