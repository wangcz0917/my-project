package com.deskmedia.enumer.wx;
/**
 * 扫码进入公众号场景
 * @author: zhangs
 * @date: 2019/6/26 19:09
 **/
public enum ScanTypeEnum {

    ORDER_MEETING(5, "预约会议");

    ScanTypeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    private final Integer code;
    private final String message;

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
