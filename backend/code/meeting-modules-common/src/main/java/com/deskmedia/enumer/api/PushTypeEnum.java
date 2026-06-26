package com.deskmedia.enumer.api;

/**
 * 推送类型
 * @author: zhangs
 * @date: 2019/8/12 11:48
 */
public enum PushTypeEnum {
    /** 用户添加 */
    USER_ADD(1,"用户添加"),
    USER_UPDATE(2,"用户更新"),
    USER_DEl(3,"用户删除"),
    POSITION_ADD(4,"职位添加"),
    POSITION_UPDATE(5,"职位更新"),
    POSITION_DEL(6,"职位删除"),
    DEPARTMENT_ADD(7,"部门添加"),
    DEPARTMENT_UPDATE(8,"部门更新"),
    DEPARTMENT_DEL(9,"部门删除"),
    MEETING_ADD(10,"会议添加"),
    MEETING_UPDATE(11,"会议更新"),
    MEETING_START(12,"会议开始"),
    MEETING_STOP(13,"会议结束"),
    MEETING_CANCEL(14,"会议取消"),
    DATUM_ADD(15,"资料添加"),
    DATUM_DEL(16,"资料删除"),
    DATUM_UPDATE(17,"资料修改");

    PushTypeEnum(Integer code, String message) {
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
