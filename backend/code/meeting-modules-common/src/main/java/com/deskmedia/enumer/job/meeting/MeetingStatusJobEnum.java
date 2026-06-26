package com.deskmedia.enumer.job.meeting;

/**
 *  会议状态Job
 * @author: zhangs
 * @date: 2019/4/29 16:07
 */
public enum  MeetingStatusJobEnum {
    /** 结束 */
    JS(0, "结束"),
    /** 开始 */
    KS(1, "开始"),
    /** 添加 */
    ADD(2, "添加");


    private final Integer code;
    private final String message;

    MeetingStatusJobEnum(Integer code, String message) {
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
