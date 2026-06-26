package com.deskmedia.enumer;

/**
 * 智能设备状态
 * @author: zhangs
 * @date: 2019/5/5 14:19
 */
public enum RoomNodeStatusEnum {
    /** 未允许 */
    WYX(0,"未允许"),
    QY(1,"启用"),
    JY(2,"禁用");

    RoomNodeStatusEnum(Integer code, String message) {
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
