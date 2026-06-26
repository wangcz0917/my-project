package com.deskmedia.enumer;

/**
 * @author YLX
 * @date 2023/3/23-14:30
 */
public enum IMqttMessageTypeEnum {
    //1:系统消息；2:普通消息
    SYSTEM(1,"系统消息"),
    NORMAL(2,"普通消息");

    IMqttMessageTypeEnum(Integer code, String message) {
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