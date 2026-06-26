package com.deskmedia.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 关于字符处理的工具类
 * @author chenjc
 * @date 18/6/2024 14:37
 */
public class CharacterUtil {

    /**
     * 去除中文字符前后的空格
     * @return java.lang.String
     * @author chenjc
     * @date 18/6/2024 14:37
     */
    public static String removeSpaces(String text) {
        // 匹配中文字符前后的空格
        Pattern pattern = Pattern.compile("\\s*([\\p{IsHan}])\\s*");
        Matcher matcher = pattern.matcher(text);
        // 替换匹配到的模式
        String result = matcher.replaceAll("$1");
        return result;
    }

}
