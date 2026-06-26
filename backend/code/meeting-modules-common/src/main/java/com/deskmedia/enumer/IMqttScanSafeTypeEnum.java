package com.deskmedia.enumer;

/**
 * @author YLX
 * @date 2023/4/24-14:30
 */
public enum IMqttScanSafeTypeEnum {
    //1:电子围栏；2:WiFi
    BLUETOOTH(1,"电子围栏"),
    WIFI(2,"WiFi"),
    ;

    IMqttScanSafeTypeEnum(Integer code, String message) {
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