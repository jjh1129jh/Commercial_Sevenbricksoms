package com.sevenbricksoms.service.web.webtodo;

import java.util.HashMap;


public interface WebTodoService {

	public HashMap<String, Object> selectListTodo(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> selectListTodoUser(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> insertTodo(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> insertTodoAll(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateTodo(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> updateTodoCheck(HashMap<String, Object> paramMap) throws Exception;
	public HashMap<String, Object> deleteTodo(HashMap<String, Object> paramMap) throws Exception;

}
