package com.deskmedia.utils;


import com.alibaba.fastjson.util.TypeUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: MAP工具类
 * @Author:chenjiacheng
 * @Date:2018/7/16 14:25
 */
public class MapUtil {
	
	/**
	 * 实现功能：获取Map集合中指定的key的String类型的value值. <br/>
	 * @param map
	 * @param key
	 * @return
	 */
	public static String getStr(Map<String,Object> map, String key) {
				
		Object value = map.get(key);
		if(value == null) {
			return null;
		}
		if(value instanceof String) {
			return (String)value;
		}
		
		return String.valueOf(value);
		
	}
	
	/**
	 * 实现功能：获取Map集合中指定的key的String类型的value值. <br/>
	 * @param map
	 * @param key
	 * @param dv	默认值
	 * @return
	 */
	public static String getStr(Map<String,Object> map, String key, String dv) {
		
		String value = MapUtil.getStr(map, key);
		if(value == null) {
			return dv;
		}
		return value;
	}
	
	/**
	 * 实现功能：获取Map集合中指定的key的Integer类型的value值. <br/>
	 * @param map
	 * @param key
	 * @return
	 */
	public static Integer getInt(Map<String,Object> map, String key) {
				
		Object value = map.get(key);
		if(value == null) {
			return null;
		}

        String valueStr = String.valueOf(value);
        return StringUtils.isEmpty(valueStr) ? null : Integer.parseInt(valueStr);
		
	}
	
	/**
	 * 实现功能：获取Map集合中指定的key的Integer类型的value值. <br/>
	 * @param map
	 * @param key
	 * @return
	 */
	public static Integer getInt(Map<String,Object> map, String key, Integer dv) {
				
		Object value = map.get(key);
		if(value == null || StringUtils.isEmpty(String.valueOf(value))) {
			return dv;
		}

        String valueStr = String.valueOf(value);
        return StringUtils.isEmpty(valueStr) ? null : Integer.parseInt(valueStr);
	}
	
	/**
	 * 实现功能：获取Map集合中指定的key的String类型的value值. <br/>
	 * @param map
	 * @param key
	 * @return
	 */
	public static String getString(Map<String,Object> map, String key) {
				
		Object value = map.get(key);
		if(value == null) {
			
			return null;
		}
		return value.toString();
		
	}
	
	
	/**
	 * 实现功能：获取Map集合中指定的key的String类型的value值. <br/>
	 * @param map
	 * @param key
	 * @return
	 */
	public static String getString(Map<String,Object> map, String key, String dv) {
				
		Object value = map.get(key);
		if(value == null) {
			return dv;
		}
		return value.toString();
	}

	/**
	 * 实现功能：获取Map集合中指定的key的String类型的value值. <br/>
	 * @param map
	 * @param key
	 * @return
	 */
	public static Double getDouble(Map<String,Object> map, String key) {

		Object value = map.get(key);
		if(value == null) {
			return null;
		}
		return TypeUtils.castToDouble(value);
	}

	/**
	 * 实现功能：获取Map集合中指定的key的Long类型的value值. <br/>
	 * @param map
	 * @param key
	 * @return
	 */
	public static Long getLong(Map<String,Object> map, String key) {

		Object value = map.get(key);
		if(value == null) {
			return null;
		}
		return TypeUtils.castToLong(value);
	}


}
