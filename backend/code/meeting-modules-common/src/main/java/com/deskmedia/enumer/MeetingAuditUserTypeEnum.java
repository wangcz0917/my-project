package com.deskmedia.enumer;

/**
 * 会议室关联类型
 * @author: zhangs
 * @date: 2019/4/9 16:31
 */
public enum MeetingAuditUserTypeEnum {
    /** 角色 */
    JS(0,"角色"),
    /** 人员 */
    RY(1,"人员");
    MeetingAuditUserTypeEnum(Integer code, String message) {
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
