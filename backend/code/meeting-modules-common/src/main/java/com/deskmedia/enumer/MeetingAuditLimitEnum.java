package com.deskmedia.enumer;

/**
 * @description: 会议室预约开关枚举（是否审核）
 * @author: huangqiang
 * @date: 2019/4/17 13:21
 */
public enum MeetingAuditLimitEnum {
    /** 会议室预约关闭 */
    CLOSE(0,"会议室审核限制关闭"),
    /** 会议室预约开启 */
    OPEN(1,"会议室审核限制开启");

    MeetingAuditLimitEnum(Integer code, String message) {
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
