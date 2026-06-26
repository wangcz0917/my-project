package com.deskmedia.enumer;

/**
 * @description: 会议室审核限制枚举
 * @author: huangqiang
 * @date: 2019/4/17 13:21
 */
public enum MeetingSecrecyEnum {
    /** 未保密 */
    NO(0,"未保密"),
    /** 保密 */
    YES(1,"保密");

    MeetingSecrecyEnum(Integer code, String message) {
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