package com.deskmedia.utils;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

public final class IType {
	public static String getStr(Object obj) {
		return getStr(obj, null);
	}

	public static String getStr(Object obj, String defaultValue) {
		if (obj == null) return defaultValue;
		else if (obj instanceof String) return (String) obj;
		else return obj.toString();
	}

	public static Integer getInt(Object obj) {
		return getInt(obj, null);
	}

	public static Integer getInt(Object obj, Integer defaultValue) {
		if (obj == null) return defaultValue;
		else if (obj instanceof Number) return ((Number) obj).intValue();
		return Integer.parseInt(getStr(obj));
	}

	public static Double getDouble(Object obj) {
		return getDouble(obj, null);
	}

	public static Double getDouble(Object obj, Double defaultValue) {
		if (obj == null) return defaultValue;
		else if (obj instanceof Number) return ((Number) obj).doubleValue();
		else if (obj instanceof BigDecimal) return ((BigDecimal) obj).doubleValue();
		else return Double.parseDouble(getStr(obj));
	}

	public static BigDecimal getBigDecimal(Object obj) {
		return getBigDecimal(obj, null);
	}

	public static BigDecimal getBigDecimal(Object obj, BigDecimal defaultValue) {
		if (obj == null) return defaultValue;
		else if (obj instanceof BigDecimal) return (BigDecimal) obj;
		else return new BigDecimal(obj.toString());
	}

	public static Long getLong(Object obj) {
		return getLong(obj, null);
	}

	public static Long getLong(Object obj, Long defaultValue) {
		if (obj == null) return defaultValue;
		else if (obj instanceof Number) return ((Number) obj).longValue();
		else return Long.parseLong(getStr(obj));
	}

	public static Boolean getBoolean(String value) {
		return getBoolean(value, null);
	}

	public static Boolean getBoolean(String value, Boolean defaultValue) {
		if (value == null || "".equals(value.trim())) return defaultValue;
		value = value.trim().toLowerCase();
		if ("1".equals(value) || "true".equals(value)) return Boolean.TRUE;
		else if ("0".equals(value) || "false".equals(value)) return Boolean.FALSE;
		else return Boolean.FALSE;
	}


	public static Timestamp getTimestamp(Date d, Timestamp defaultValue) {
		return d == null ? defaultValue : new Timestamp(d.getTime());
	}

	public static Timestamp getTimestamp(Date d) {
		return getTimestamp(d, null);
	}

}
