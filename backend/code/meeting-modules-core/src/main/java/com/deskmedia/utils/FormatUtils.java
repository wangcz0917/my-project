package com.deskmedia.utils;

import org.springframework.util.StringUtils;

/**
 * @author 叶振东
 * @date 2019/9/3
 */
public class FormatUtils {

    /**
     * 格式化密级
     * @param encryptLevel
     * @return java.lang.Integer
     * @author yezhendong
     * @date 2019/9/3
     */
    public static Integer formatEncryptLevel(Integer encryptLevel){
        return encryptLevel != null && encryptLevel >= 1 && encryptLevel <=5 ? encryptLevel : 5;
    }

    /**
     * 格式化会议名称，一个反斜杠就去掉，两个反斜杠代表反斜杠
     * @param meetingName
     * @return java.lang.String
     * @author yezhendong
     * @date 2020/8/3
     */
    public static String formatMeetingName(String meetingName) {
        if (StringUtils.isEmpty(meetingName) || !meetingName.contains("\\")){
            return meetingName;
        }
        int i = 0;
        StringBuilder sb = new StringBuilder();
        while (i < meetingName.length() - 1) {
            if (meetingName.charAt(i) == '\\') {
                if (meetingName.charAt(i + 1) == '\\') {
                    sb.append("\\");
                    i++;
                }
            } else {
                sb.append(meetingName.charAt(i));
            }
            i++;
        }
        return sb.append(meetingName.charAt(i)).toString();
    }

    public static String numberToChinese(Integer number) {
        final String num[] = {"零", "一", "二", "三", "四", "五", "六", "七", "八", "九"};
        final String unit[] = {"", "十", "百", "千", "万", "十", "百", "千", "亿", "十", "百", "千"};
        StringBuilder sb = new StringBuilder();
        int count = 0;
        while (number > 0) {
            sb.append(unit[count]);
            sb.append(num[number % 10]);
            number = number / 10;
            count++;
        }
        return sb.reverse().toString().replaceAll("零[千百十]", "零").replaceAll("零+万", "万")
                .replaceAll("零+亿", "亿").replaceAll("亿万", "亿零")
                .replaceAll("零+", "零").replaceAll("零$", "").replaceAll("^一十$", "十");
    }

}
