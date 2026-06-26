package com.deskmedia.enumer;

/**
 * 操作类型
 */
public enum OperationTypeEnum {
    /** 后台 */
    ADMIN(1,"后台"),
    /** 设备 */
    DEVICE(2,"设备"),
    /** 微信 */
    WECHAT(3,"微信");

    OperationTypeEnum(Integer code, String message) {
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
