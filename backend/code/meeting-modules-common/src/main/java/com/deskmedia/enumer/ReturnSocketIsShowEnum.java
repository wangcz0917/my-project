package com.deskmedia.enumer;

/**
 * @author: zhangs
 * @date: 2019/5/6 11:50
 */
public enum ReturnSocketIsShowEnum {
    /** 取消显示 */
    QXXS(0,"取消显示"),
    XS(1,"显示");

    ReturnSocketIsShowEnum(Integer code, String message) {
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
