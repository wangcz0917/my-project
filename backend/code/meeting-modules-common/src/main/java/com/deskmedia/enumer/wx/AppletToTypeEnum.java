package com.deskmedia.enumer.wx;

/**
 * 小程序跳转类型
 * @author: zhangs
 * @date: 2019/7/31 09:58
 */
public enum AppletToTypeEnum {
    /** 会议详情 */
    MEETING_DETAIL(1, "会议详情");

    AppletToTypeEnum(Integer code, String message) {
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
