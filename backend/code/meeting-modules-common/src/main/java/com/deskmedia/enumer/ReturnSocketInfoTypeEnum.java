package com.deskmedia.enumer;

/**
 * @author: zhangs
 * @date: 2019/5/6 11:49
 */
public enum ReturnSocketInfoTypeEnum {
    /** 图片 */
    TP(1,"图片"),
    WZ(2,"文字"),
    SP(3,"视频"),
    YP(4,"音频");

    ReturnSocketInfoTypeEnum(Integer code, String message) {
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
