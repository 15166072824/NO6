package com.cl.utils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.baomidou.mybatisplus.mapper.Wrapper;

/**
 * MyBatis-Plus工具类
 */
public class MPUtil {

	public static Wrapper allEQMapPre(Wrapper wrapper,Object bean,String pre) {
		Map<String, Object> map = BeanUtil.beanToMap(bean);
		return eqMapPre(wrapper, map, pre);
	}
	
	public static Wrapper eqMapPre(Wrapper wrapper,Object bean,String pre) {
		Map<String, Object> map = BeanUtil.beanToMap(bean);
		return eqMapPre(wrapper, map, pre);
	}
	
	public static Wrapper eqMapPre(Wrapper wrapper,Map<String, Object> params,String pre) {
		if(params == null) return wrapper;
		Iterator<String> it = params.keySet().iterator();
		while(it.hasNext()) {
			String key = it.next();
			String value = params.get(key)==null?"":params.get(key).toString();
			key = key.replaceFirst(pre, "");
			if(StringUtils.isNotBlank(value)) {
				wrapper.eq(key, value);
			}
		}
		return wrapper;
	}

	public static Wrapper likeOrEq(Wrapper wrapper,Object bean) {
		Map<String, Object> map = BeanUtil.beanToMap(bean);
		return likeOrEq(wrapper, map);
	}
	
	public static Wrapper likeOrEq(Wrapper wrapper,Map<String, Object> params) {
		Iterator<String> it = params.keySet().iterator();
		while(it.hasNext()) {
			String key = it.next();
			String value = params.get(key)==null?"":params.get(key).toString();
			if(StringUtils.isNotBlank(value)) {
				if(value.contains("%")) {
					wrapper.like(key, value.replaceAll("%", ""));
				} else {
					wrapper.eq(key, value);
				}
			}
		}
		return wrapper;
	}
	
	public static Wrapper between(Wrapper wrapper,Map<String, Object> params) {
		for(String key : params.keySet()) {
			String columnName = "";
			if(key.endsWith("_start")) {
				columnName = key.substring(0, key.indexOf("_start"));
				if(StringUtils.isNotBlank(params.get(key).toString())) {
					wrapper.ge(columnName, params.get(key));
				}
			}
			if(key.endsWith("_end")) {
				columnName = key.substring(0, key.indexOf("_end"));
				if(StringUtils.isNotBlank(params.get(key).toString())) {
					wrapper.le(columnName, params.get(key));
				}
			}
		}
		return wrapper;
	}
	
	public static Wrapper sort(Wrapper wrapper,Map<String, Object> params) {
		String order = "";
		if(params.get("order") != null && StringUtils.isNotBlank(params.get("order").toString())) {
			order = params.get("order").toString();
		}
		if(params.get("sort") != null && StringUtils.isNotBlank(params.get("sort").toString())) {
			if(order.equalsIgnoreCase("desc")) {
				wrapper.orderDesc(Arrays.asList(params.get("sort")));
			} else {
				wrapper.orderAsc(Arrays.asList(params.get("sort")));
			}
		}
		return wrapper;
	}
	
	/**
	 * 驼峰格式字符串转换为下划线格式字符串
	 */
	public static String camelToSnake(String str) {
		if (str == null) {
			return null;
		}
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < str.length(); i++) {
			char c = str.charAt(i);
			if (Character.isUpperCase(c)) {
				sb.append("_").append(Character.toLowerCase(c));
			} else {
				sb.append(c);
			}
		}
		return sb.toString();
	}
	
	/**
	 * 将List<Map>中的key从下划线转换为驼峰
	 */
	public static java.util.List<Map<String, Object>> snakeListToCamel(java.util.List<Map<String, Object>> list) {
		if(list == null) return null;
		java.util.List<Map<String, Object>> result = new java.util.ArrayList<>();
		for(Map<String, Object> map : list) {
			result.add(snakeToCamel(map));
		}
		return result;
	}
	
	/**
	 * 将Map中的key从下划线转换为驼峰
	 */
	public static Map<String, Object> snakeToCamel(Map<String, Object> map) {
		if(map == null) return null;
		Map<String, Object> result = new HashMap<>();
		for(String key : map.keySet()) {
			result.put(snakeToCamel(key), map.get(key));
		}
		return result;
	}
	
	/**
	 * 下划线格式字符串转换为驼峰格式字符串
	 */
	public static String snakeToCamel(String str) {
		if (str == null) {
			return null;
		}
		StringBuilder sb = new StringBuilder();
		boolean nextUpperCase = false;
		for (int i = 0; i < str.length(); i++) {
			char c = str.charAt(i);
			if (c == '_') {
				nextUpperCase = true;
			} else {
				if (nextUpperCase) {
					sb.append(Character.toUpperCase(c));
					nextUpperCase = false;
				} else {
					sb.append(c);
				}
			}
		}
		return sb.toString();
	}
}
