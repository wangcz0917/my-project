package com.deskmedia.enumer.job;

/**
 * 任务
 *
 * @author: zhangs
 * @date: 2019/5/15 15:50
 */
public enum TaskJobTaskTypeEnum {
    /** 会议开始 */
    HYKS(1, "会议开始"),
    HYJS(2, "会议结束"),
    ZQHY(3, "周期会议"),
    GGTS(4, "广告推送"),
    GGCH(5, "广告撤回"),
    SHUTDOWN(6, "关机"),
    START(7, "开机"),
    HYJSTX(8, "会议结束提醒");

    private final Integer code;
    private final String message;

    TaskJobTaskTypeEnum(Integer code, String message) {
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
