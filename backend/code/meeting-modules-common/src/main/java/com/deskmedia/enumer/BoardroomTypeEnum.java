package com.deskmedia.enumer;

/**
 * @Author zoubo
 * @Date 14:58 2019/4/17
 */
public enum BoardroomTypeEnum {
    /** 普通 */
    PT(1,"普通会议"),
    /** 无纸化 */
    WZH(2,"智能会议"),
    /** 多媒体 */
    DMT(3,"多媒体会议");

    BoardroomTypeEnum(Integer code, String message) {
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
