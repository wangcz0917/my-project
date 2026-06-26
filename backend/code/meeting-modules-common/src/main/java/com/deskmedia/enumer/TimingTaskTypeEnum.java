package com.deskmedia.enumer;

/**
 * 定时任务类型
 * @author: zhangs
 * @date: 2019/4/23 16:56
 */
public enum TimingTaskTypeEnum {
    /** 开机 */
    START(1),
    /** 关机 */
    SHUTDOWN(2);

    TimingTaskTypeEnum(Integer code) {
        this.code = code;
    }
    private final Integer code;

    public Integer getCode() {
        return code;
    }
}
