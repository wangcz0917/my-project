package com.deskmedia.enumer;

/**
 * @description: 电子围栏监控   0:开启，1：关闭，-1:关闭功能
 * @author: huangqiang
 * @date: 2019/4/17 13:21
 */
public enum MeetingBlueToothSwitchEnum {

    DISABLED(-1,"关闭功能"),

    OPEN(0,"开启"),

    CLOSE(1,"关闭");

    MeetingBlueToothSwitchEnum(Integer code, String message) {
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