package com.deskmedia.utils;

import java.util.regex.Pattern;

/**
 * 校验器：利用正则表达式校验邮箱、手机号等
 * 
 * @author fishlord
 * 2016年6月5日下午12:55:44
 */
public class ValidateUtils {
	/**
	 * 正则表达式：验证用户名，6-16位数字字母_-
	 */
	public static final String REGEX_USERNAME = "^[a-z0-9_-]{6,16}$";

	/**
	 * 正则表达式：验证密码，必须是6-16位数字和字母的组合
	 */
	public static final String REGEX_PASSWORD = "^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{6,16}$";
	/**
	 * 正则表达式：支付密码，必须是6位纯数字
	 */
	public static final String REGEX_PAYPASSWORD = "^[0-9]{6}$";

	/**
	 * 正则表达式：验证手机号
	 */
	public static final String REGEX_MOBILE = "^(13[0-9]|14[01456879]|15[0-35-9]|16[2567]|17[0-8]|18[0-9]|19[0-35-9])\\d{8}$";

	/**
	 * 正则表达式：验证邮箱
	 */
	public static final String REGEX_EMAIL = "^([a-z0-9_\\.-]+)@([\\da-z\\.-]+)\\.([a-z\\.]{2,6})$";
	
	/**
	 * 正则表达式：验证汉字,Unicode编码中的汉字范围
	 */
	public static final String REGEX_CHINESE = "^[\u2E80-\u9FFF]+$";

	/**
	 * 正则表达式：验证不包含中文，全是非中文
	 */
	public static final String REGEX_NOT_CHINESE = "^[^\u4e00-\u9fa5]+$";

	/**
	 * 正则表达式：验证身份证
	 */
	public static final String REGEX_ID_CARD = "(^[1-9]\\d{5}(18|19|([23]\\d))\\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$)|(^[1-9]\\d{5}\\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\\d{3}$)";

	/**
	 * 正则表达式：验证URL
	 */
	public static final String REGEX_URL = "^(https?:\\/\\/)?([\\da-z\\.-]+)\\.([a-z\\.]{2,6})([\\/\\w \\.-]*)*\\/?$";

	/**
	 * 正则表达式：验证IP地址
	 */
	public static final String REGEX_IP = "^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$";
	
	/**
	 * 正则表达式：十六进制值
	 */
	public static final String REGEX_HEX = "^#?([a-f0-9]{6}|[a-f0-9]{3})$";

	/**
	 * 正则表达式：年月日  1990-01-01
	 */
	public static final String REGEX_DATE = "^([0-9]{3}[1-9]|[0-9]{2}[1-9][0-9]{1}|[0-9]{1}[1-9][0-9]{2}|[1-9][0-9]{3})-(((0[13578]|1[02])-(0[1-9]|[12][0-9]|3[01]))|((0[469]|11)-(0[1-9]|[12][0-9]|30))|(02-(0[1-9]|[1][0-9]|2[0-8])))$";

	/**
	 * 正则表达式：正整数
	 */
	public static final String REGEX_POSITIVE_INTEGER = "^[1-9]\\d*$";
	
	/**
	 * 正则表达式：负整数
	 */ 
	public static final String REGEX_NAGTIVE_INTEGER = "^-[1-9]\\d*$";
	
	/**
	 * 正则表达式：非负整数
	 */ 
	public static final String REGEX_NOT_NAGTIVE_INTEGER = "^[1-9]\\d*|0$";
	
	/**
	 * 正则表达式：非正整数
	 */ 
	public static final String REGEX_NOT_POSITIVE_INTEGER = "^-[1-9]\\d*|0$";
	
	/**
	 * 正则表达式：正浮点数
	 */
	public static final String REGEX_POSITIVE_FLOAT = "^[1-9]\\d*\\.\\d*|0\\.\\d*[1-9]\\d*$";
	
	/**
	 * 正则表达式：负浮点数
	 */ 
	public static final String REGEX_NAGTIVE_FLOAT = "^-[1-9]\\d*\\.\\d*|-0\\.\\d*[1-9]\\d*$";
	
	/**
	 * 正则表达式：邮政编码
	 */ 
	public static final String REGEX_POSTCODE = "^[1-9]\\d{5}(?!\\d)$";
	
	/**
	 * 正则表达式：QQ号
	 */ 
	public static final String REGEX_QQ = "^[1-9][0-9]{4,}$";
	
	/**
	 * 正则表达式：座机区号+座机号码+分机号码
	 */ 
	public static final String REGEX_PHONE = "^(0[0-9]{2,3}\\-)?([2-9][0-9]{6,7})+(\\-[0-9]{1,4})?$";
	
	/**
	 * 校验用户名
	 * 
	 * @param username
	 * @return 校验通过返回true，否则返回false
	 */
	public static boolean isUsername(String username) {
		return Pattern.matches(REGEX_USERNAME, username);
	}

	/**
	 * 校验密码
	 * 
	 * @param password
	 * @return 校验通过返回true，否则返回false
	 */
	public static boolean isPassword(String password) {
		return Pattern.matches(REGEX_PASSWORD, password);
	}
	/**
	 * 校验支付密码
	 * 
	 * @param payPassword
	 * @return 校验通过返回true，否则返回false
	 */
	public static boolean isPayPassword(String payPassword) {
		return Pattern.matches(REGEX_PAYPASSWORD, payPassword);
	}

	/**
	 * 校验手机号
	 * 
	 * @param mobile
	 * @return 校验通过返回true，否则返回false
	 */
	public static boolean isMobile(String mobile) {
		return Pattern.matches(REGEX_MOBILE, mobile);
	}

	/**
	 * 校验邮箱
	 * 
	 * @param email
	 * @return 校验通过返回true，否则返回false
	 */
	public static boolean isEmail(String email) {
		return Pattern.matches(REGEX_EMAIL, email);
	}

	/**
	 * 校验汉字
	 * 
	 * @param chinese
	 * @return 校验通过返回true，否则返回false
	 */
	public static boolean isChinese(String chinese) {
		return Pattern.matches(REGEX_CHINESE, chinese);
	}

	/**
	 * 校验不包含汉字
	 *
	 * @param chinese
	 * @return boolean
	 * @author yangaodi
	 * @date 2021/7/21
	 */
	public static boolean noChineseCharacters(String chinese) {
		return Pattern.matches(REGEX_NOT_CHINESE, chinese);
	}

	/**
	 * 校验身份证
	 * 
	 * @param idCard
	 * @return 校验通过返回true，否则返回false
	 */
	public static boolean isIDCard(String idCard) {
		return Pattern.matches(REGEX_ID_CARD, idCard);
	}

	/**
	 * 校验URL
	 * 
	 * @param url
	 * @return 校验通过返回true，否则返回false
	 */
	public static boolean isURL(String url) {
		return Pattern.matches(REGEX_URL, url);
	}

	/**
	 * 校验IP地址
	 * 
	 * @param ip
	 * @return 校验通过返回true，否则返回false
	 */
	public static boolean isIP(String ip) {
		return Pattern.matches(REGEX_IP, ip);
	}
	
	/**
	 * 校验十六进制值
	 * 
	 * @param hex
	 * @return 校验通过返回true，否则返回false
	 */
	public static boolean isHex(String hex) {
		return Pattern.matches(REGEX_HEX, hex);
	}
	
	/**
	 * 校验年-月-日
	 * 
	 * @param date
	 * @return
	 */
	public static boolean isDate(String date) {
		return Pattern.matches(REGEX_DATE, date);
	}
	
	/**
	 * 校验正整数
	 * 
	 * @param integer
	 * @return
	 */
	public static boolean isPositiveInteger(String integer) {
		return Pattern.matches(REGEX_POSITIVE_INTEGER, integer);
	}
	
	/**
	 * 校验负整数
	 * 
	 * @param integer
	 * @return
	 */
	public static boolean isNegtiveInteger(String integer) {
		return Pattern.matches(REGEX_NAGTIVE_INTEGER, integer);
	}
	
	/**
	 * 校验非负整数
	 * 
	 * @param integer
	 * @return
	 */
	public static boolean isNotNegtiveInteger(String integer) {
		return Pattern.matches(REGEX_NOT_NAGTIVE_INTEGER, integer);
	}
	
	/**
	 * 校验非正整数
	 * 
	 * @param integer
	 * @return
	 */
	public static boolean isNotPositiveInteger(String integer) {
		return Pattern.matches(REGEX_NOT_POSITIVE_INTEGER, integer);
	}
	
	/**
	 * 校验正浮点数
	 * 
	 * @param float
	 * @return
	 */
	public static boolean isPositiveFloat(String f) {
		return Pattern.matches(REGEX_POSITIVE_FLOAT, f);
	}
	
	/**
	 * 校验负浮点数
	 * 
	 * @param float
	 * @return
	 */
	public static boolean isNegtiveFloat(String f) {
		return Pattern.matches(REGEX_NAGTIVE_FLOAT, f);
	}
	
	/**
	 * 校验邮政编码
	 * 
	 * @param postcode
	 * @return
	 */
	public static boolean isPostCode(String postcode) {
		return Pattern.matches(REGEX_POSTCODE, postcode);
	}
	
	/**
	 * 校验QQ
	 * 
	 * @param qq
	 * @return
	 */
	public static boolean isQq(String qq) {
		return Pattern.matches(REGEX_QQ, qq);
	}
	
	/**
	 * 校验座机
	 * 
	 * @param phone
	 * @return
	 */
	public static boolean isPhone(String phone) {
		return Pattern.matches(REGEX_PHONE, phone);
	}
	


}
