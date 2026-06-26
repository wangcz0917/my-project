package com.deskmedia.enumer;

/**
 * 操作会议的途径
 * @author: huangqiang
 * @date: 2019/4/9 14:13
 */
public enum MeetingOperationWarEnum {
    /** 后台操作 */
    MANAGE(1001,"后台操作"),
    /** 会控操作 */
    CHARGE(1002,"会控操作"),
    /** 门牌操作 */
    ADDRESSES(1003,"门牌操作"),
    /** 微信操作 */
    WECHAT(1004,"微信操作"),
    /** 预约屏操作 */
    ORDER(1005,"预约屏操作");

    MeetingOperationWarEnum(Integer code, String message) {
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
