package com.deskmedia.enumer;

/**
 * 智能设备种类
 * @author: zhangs
 * @date: 2019/4/19 15:38
 */
public enum RoomNodeCategoryEnum {
    /** 会控 */
    HK(1,"会控"),
    MP(2,"门牌"),
    YYP(3,"预约屏"),
    DLP(4,"导览屏"),
    HFP(5,"会服屏");

    RoomNodeCategoryEnum(Integer code, String message) {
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
