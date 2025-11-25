package com.sevenbricksoms.service.web.webproduct;

import java.util.HashMap;


public interface WebProductService {

	public HashMap<String, Object> selectListProduct(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectListProductCoupon(HashMap<String, Object> paramMap) throws Exception;

}
