package com.deskmedia.enumer;

/**
 * @author YLX
 * @date 2023/3/23-14:30
 */
public enum IMqttNodeStatusEnum {
    //1:在线；2:离线
    ONLINE(1,"在线"),
    OFFLINE(2,"离线");

    IMqttNodeStatusEnum(Integer code, String message) {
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