package com.deskmedia.enumer;

/**
 * @author chen.x.m
 * @date 2019/9/24-20:44
 */
public enum DeviceStatusTypeEnum {
    //0 关机,1 开机,2 重启,3 待机, 4 唤醒
    SHUTDOWN(0,"关机"),
    BOOT(1,"开机"),
    RESTART(2,"重启"),
    STANDBY(3,"待机"),
    WAKE(4,"唤醒");

    DeviceStatusTypeEnum(Integer code, String message) {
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
