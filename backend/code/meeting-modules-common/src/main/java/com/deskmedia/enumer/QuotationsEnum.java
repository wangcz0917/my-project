package com.deskmedia.enumer;

/**
 * 语录模块配置
 *
 * @author chen.x.m
 * @date 2019/8/24-10:36
 */
public enum QuotationsEnum {
    /** 默认显示推送时长 */
    TSSC(30, "默认显示推送时长");

    QuotationsEnum(Integer code, String message) {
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


