package com.deskmedia.enumer.job;

/**
 * @param
 * @description:
 * @author: huangqiang
 * @date: 2019/4/11 9:52
 */
public enum JobOperateEnum {
    /** 启动 */
    START(1, "启动"),
    /** 暂停 */
    PAUSE(2, "暂停"),
    /** 删除 */
    DELETE(3, "删除");

    private final Integer code;
    private final String message;

    JobOperateEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
