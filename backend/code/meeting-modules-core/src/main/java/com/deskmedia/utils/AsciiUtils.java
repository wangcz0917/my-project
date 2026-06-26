package com.deskmedia.utils;


import org.apache.commons.lang3.StringUtils;

/**
 * Created with IntelliJ IDEA.
 * Description: Ascii工具类
 * @Author:chenjiacheng
 * @Date:2018/12/6 17:27
 */
public class AsciiUtils {


    /**
     * Created with IntelliJ IDEA.
     * Description: 将字符串转为Ascii编码的字符串
     * @Author:chenjiacheng
     * @Date:2018/12/6 17:28
     */
    public static String getAscii(String source){

        if(StringUtils.isEmpty(source)){
            return new String();
        }

        StringBuilder result = new StringBuilder();

        byte[] bytes = source.getBytes();

        for (byte aByte : bytes) {

            result.append((char)aByte);
        }

        return result.toString();
    }

}
