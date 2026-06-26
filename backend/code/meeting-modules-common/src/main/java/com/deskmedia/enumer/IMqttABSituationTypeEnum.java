package com.deskmedia.enumer;

/**
 * @author YLX
 * @date 2023/4/15-14:30
 */
public enum IMqttABSituationTypeEnum {
    //普通场景
    NORMAL(1,"普通场景"),
    //特殊场景
    SPECIAL(2,"特殊场景"),
    ;

    IMqttABSituationTypeEnum(Integer code, String message) {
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