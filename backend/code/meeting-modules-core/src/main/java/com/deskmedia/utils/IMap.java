package com.deskmedia.utils;

import org.springframework.util.LinkedCaseInsensitiveMap;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 
 * @ClassName IMap
 * @Description
 * 
 */
public class IMap {
	/**
	 * 快速创建LinkedCaseInsensitiveMap,格式为 key1,value1,key2,value2...
	 * 
	 * @param paras
	 * @return
	 */
	public static LinkedCaseInsensitiveMap<Object> createAttrMap(Object... paras) {
		if(paras == null || paras.length < 2){
			return null;
		}
		LinkedCaseInsensitiveMap<Object> paraMap = new LinkedCaseInsensitiveMap<>();
		for (int i = 0; i < paras.length / 2; i++) {
			if (paras[2 * i] == null || paras[2 * i + 1] == null){
				continue;
			}
			paraMap.put((String) paras[2 * i], paras[2 * i + 1]);
		}
		return paraMap;
	}

	/**
	 * 
	 * @param map
	 *            原map
	 * @param paras
	 *            额外添加参数
	 * @return
	 */
	public static LinkedCaseInsensitiveMap<Object> createAttrMap(LinkedCaseInsensitiveMap<Object> map, Object... paras) {
		if (map == null && paras == null){
			return null;
		}
		else if (map == null){
			return createAttrMap(paras);
		}
		else if (paras == null){
			return map;
		}
		else {
			map.putAll(createAttrMap(paras));
			return map;
		}
	}

	/**
	 * 快速创建LinkedCaseInsensitiveMap
	 * 
	 * @param paras
	 * @return
	 */
	public static LinkedCaseInsensitiveMap<Object> createAttrMap(Map<String, Object> map) {
		if (map == null){
			return null;
		}
		LinkedCaseInsensitiveMap<Object> paraMap = new LinkedCaseInsensitiveMap<>();
		paraMap.putAll(map);
		return paraMap;
	}




	/**
	 * 快速创建Map,格式为 key1,value1,key2,value2...
	 * 
	 * @param paras
	 * @return
	 */
	public static Map<String, String> createParaMap(String... paras) {
		if (paras == null || paras.length < 2){
			return null;
		}
		Map<String, String> paraMap = new HashMap<>();
		for (int i = 0; i < paras.length / 2; i++) {
			if (paras[2 * i] == null || paras[2 * i + 1] == null){
				continue;
			}
			paraMap.put((String) paras[2 * i], paras[2 * i + 1]);
		}
		return paraMap;
	}

	/**
	 * 得到LinkedHashMap的第一个
	 * 
	 * @param map
	 * @return
	 */
	public static <K, V> Map.Entry<K, V> getHead(LinkedHashMap<K, V> map) {
		if (map != null && map.size() > 0){
			return map.entrySet().iterator().next();
		}
		else{
			return null;
		}
	}

	/**
	 * 得到LinkedHashMap的最后一个
	 * 
	 * @param map
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public static <K, V> Map.Entry<K, V> getTailByReflection(LinkedHashMap<K, V> map) throws NoSuchFieldException, IllegalAccessException {
		if (map == null || map.size() == 0){
			return null;
		}
		else if (map.size() == 1){
			return getHead(map);
		}
		else {
			Field tail = map.getClass().getDeclaredField("tail");
			tail.setAccessible(true);
			return (Map.Entry<K, V>) tail.get(map);
		}
	}

}
