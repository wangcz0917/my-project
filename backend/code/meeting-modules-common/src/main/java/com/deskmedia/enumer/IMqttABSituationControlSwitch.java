package com.deskmedia.enumer;

/**
 * @author YLX
 * @date 2023/4/15-14:30
 */
public enum IMqttABSituationControlSwitch {

    OFFEFFECTIV(-1, "已过期"),
    UNEFFECTIVE(0, "未生效"),
    EFFECTIVED(1, "已生效"),
    ;

    IMqttABSituationControlSwitch(Integer code, String message) {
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