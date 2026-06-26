package com.deskmedia.enumer.job;

/**
 * 任务
 *
 * @author: zhangs
 * @date: 2019/5/15 15:50
 */
public enum TaskJobRelTypeEnum {
    /** 会议 */
    HY(1, "会议"),
    HF(2, "会服"),
    ZQHY(3, "周期会议"),
    GG(4, "广告"),
    TIMING(5, "定时"),
    CJ(6, "场景");


    private final Integer code;
    private final String message;

    TaskJobRelTypeEnum(Integer code, String message) {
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
