package com.deskmedia.enumer.wx;

public enum TemplateMsgEnum {
    /** 开始会议 */
    START(1,"开始会议"),
    CHNANGE(2,"变更会议"),
    CANCEL(3,"取消会议");

    TemplateMsgEnum(Integer code, String message) {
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
