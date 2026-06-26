package com.deskmedia.enumer;

/**
 * @description: 结束时删除离线文件   0:保留，1：删除，-1:关闭功能
 * @author: huangqiang
 * @date: 2019/4/17 13:21
 */
public enum MeetingIsMeetingDatumDeleteEnum {

    DISABLED(-1,"关闭功能"),

    HOLD(0,"保留"),

    DELETE(1,"删除");

    MeetingIsMeetingDatumDeleteEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    private Integer code;
    private String message;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}