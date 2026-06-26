package com.deskmedia.enumer;

/**
 * @author YLX
 * @date 2023/3/23-14:30
 */
public enum IMqttAppTypeEnum {
    //0：预设应用；1:普通应用；2:必装应用；3:选装应用
    BASE(0,"预设应用"),
    NORMAL(1,"普通应用"),
    MUSTTO(2,"必装应用"),
    ISCAN(3,"选装应用"),
    FORBIDDEN(4,"禁用应用"),
    ;

    IMqttAppTypeEnum(Integer code, String message) {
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