package com.deskmedia.enumer;

/**
 * @author YLX
 * @date 2023/4/15-14:30
 */
public enum IMqttABSituationStatusEnum {

    UNTFINISH(0, "未完成"),
    FINISHED(1, "已完成"),
    DISABLED(2, "禁用中"),
    ;

    IMqttABSituationStatusEnum(Integer code, String message) {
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