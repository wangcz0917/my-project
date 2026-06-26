package com.deskmedia.enumer;

/**
 *会议室人员关联类型
 * @author: zhangs
 * @date: 2019/4/9 16:34
 */
public enum MeetingAuditParticipantsTypeEnum {
    /** 负责人 */
    FZR(0,"负责人"),
    /** 预约 */
    YY(1,"预约");
    MeetingAuditParticipantsTypeEnum(Integer code, String message) {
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
