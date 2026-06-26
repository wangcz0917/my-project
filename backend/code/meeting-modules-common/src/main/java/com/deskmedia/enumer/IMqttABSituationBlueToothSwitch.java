package com.deskmedia.enumer;

/**
 * @author YLX
 * @date 2023/4/15-14:30
 */
public enum IMqttABSituationBlueToothSwitch {

    DISABLED(-1,"关闭功能"),
    OPEN(0,"开启"),
    CLOSE(1,"关闭")
    ;

    IMqttABSituationBlueToothSwitch(Integer code, String message) {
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