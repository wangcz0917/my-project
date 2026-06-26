package com.deskmedia.utils;

import com.deskmedia.base.ConstKit;
import org.ehcache.Cache;
import org.ehcache.CacheManager;

/**
 * 缓存工具类
 * @author chenjiacheng
 * @since 2020/6/15 14:45
 */
public class CacheUtils {

	/**
	 * 设置验证码
	 * @author chenjiacheng
	 * @since 2020/6/15 14:39
	 * @param cacheManager
	 * @param key
	 * @param value
	 */
	public static void putVerifyCode(CacheManager cacheManager, String key, String value) {
		Cache<String, String> cache = cacheManager.getCache(ConstKit.EHCACHE_VERIFY_CODE, String.class, String.class);
		cache.put(key, value);
	}



	/**
	 * 获取验证码
	 * @author chenjiacheng
	 * @since 2020/6/15 14:39
	 * @param key
	 * @param cacheManager
	 * @return java.lang.String
	 */
	public static String getVerifyCode(CacheManager cacheManager, String key) {

		Cache<String, String> cache = cacheManager.getCache(ConstKit.EHCACHE_VERIFY_CODE, String.class, String.class);

		if(cache == null){
			return null;
		}

		return cache.get(key);
	}

	/**
	 * 删除验证码
	 * @author chenjiacheng
	 * @since 2020/6/15 14:40
	 * @param cacheManager
	 * @param key
	 * @return void
	 */
	public static void removeVerifyCode(CacheManager cacheManager, String key) {
		Cache<String, String> cache = cacheManager.getCache(ConstKit.EHCACHE_VERIFY_CODE, String.class, String.class);
		cache.remove(key);
	}

}
