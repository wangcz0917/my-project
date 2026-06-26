package com.deskmedia.utils;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author: huangqiang
 */
public class StringTools {
    /**
     * 将"1,2,3,4,5..."这种形式的字符串转成"'1','2','3','4'..."这种形式
     *
     * @param strs
     * @return
     * @Description:
     * @author wentaoxiang 2016年4月5日 下午5:03:36
     */
    public static String converString(String strs) {
        if (StringUtils.isNotBlank(strs)) {
            String[] idStrs = strs.trim().split(",");
            if (null != idStrs && idStrs.length > 0) {
                StringBuilder sbf = new StringBuilder("");
                for (String str : idStrs) {
                    if (StringUtils.isNotBlank(str)) {
                        sbf.append("'").append(str.trim()).append("'").append(",");
                    }
                }
                if (sbf.length() > 0) {
                    sbf = sbf.deleteCharAt(sbf.length() - 1);
                    return sbf.toString();
                }
            }
        }
        return "";
    }

    /**
     * 将"1,2,3,4,5..."这种形式的字符串转成"1,2,3,4..."这种形式
     *
     * @param strs
     * @return
     * @Description:
     * @author wentaoxiang 2016年4月5日 下午5:03:36
     */
    public static String converStringTwo(String strs) {
        if (StringUtils.isNotBlank(strs)) {
            String[] idStrs = strs.trim().split(",");
            if (null != idStrs && idStrs.length > 0) {
                StringBuilder sbf = new StringBuilder("");
                for (String str : idStrs) {
                    if (StringUtils.isNotBlank(str)) {
                        sbf.append(str.trim()).append(",");
                    }
                }
                if (sbf.length() > 0) {
                    sbf = sbf.deleteCharAt(sbf.length() - 1);
                    return sbf.toString();
                }
            }
        }
        return "";
    }

    /**
     * 将"1,2,3,4,5..."这种形式的字符串转成List<String> 集合
     *
     * @param strs
     * @return
     * @Description:
     * @author wentaoxiang 2016年4月5日 下午5:03:29
     */
    public static List<String> converStringToList(String strs) {
        if (StringUtils.isNotBlank(strs)) {
            String[] idStrs = strs.trim().split(",");
            if (null != idStrs && idStrs.length > 0) {
                List<String> strsList = new ArrayList<>();
                for (String str : idStrs) {
                    if (StringUtils.isNotBlank(str)) {
                        strsList.add(str.trim());
                    }
                }
                if (!strsList.isEmpty()) {
                    return strsList;
                }
            }
        }
        return Collections.emptyList();
    }

    /**
     * 将"1,2,3,4,5..."这种形式的字符串转成List<Integer> 集合
     *
     * @param strs
     * @return
     * @Description:
     * @author wentaoxiang 2016年4月5日 下午5:03:29
     */
    public static List<Integer> converStringToIntegerList(String strs) {
        if (StringUtils.isNotBlank(strs)) {
            String[] idStrs = strs.trim().split(",");
            if (null != idStrs && idStrs.length > 0) {
                List<Integer> strsList = new ArrayList<>();
                for (String str : idStrs) {
                    if (StringUtils.isNotBlank(str)) {
                        strsList.add(Integer.parseInt(str.trim()));
                    }
                }
                if (!strsList.isEmpty()) {
                    return strsList;
                }
            }
        }
        return Collections.emptyList();
    }

    /**
     * 将list 转换为 '1','2','3','4','5','6'
     * @param strlist
     * @return
     * @Description:
     * @author wangzequan 2016 上午11:21:27
     */
    public static String convertListToString(List<String> strlist) {
        StringBuilder sb = new StringBuilder();
        if (CollectionUtils.isNotEmpty(strlist)) {
            for (int i = 0; i < strlist.size(); i++) {
                if (i == 0) {
                    sb.append("'").append(strlist.get(i)).append("'");
                } else {
                    sb.append(",").append("'").append(strlist.get(i)).append("'");
                }
            }
        }
        return sb.toString();
    }

    /**
     * 字符串转List<T>
     * @param str
     * @return
     */
    public static <T>  List<T> convertString2List(String str){
        if(StringUtils.isNotEmpty(str)){
            String[] array = str.split(",");
            //转list
            List<Object> list = new ArrayList<>(array.length);
            Collections.addAll(list, array);
            return (List<T>) list;
        }else {
            return new ArrayList<>();
        }
    }
}
