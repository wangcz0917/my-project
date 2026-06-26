package com.deskmedia.enumer;

/**
 * 人员选择器id类型
 * @author: zhangs
 * @date: 2019/4/28 10:04
 */
public enum UserSelectorTypeEnum {
    /** 角色 */
    ROLE("0", "角色"),
    USER("1", "人员"),
    DEPT("2", "部门");

    UserSelectorTypeEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }

    private String code;
    private String message;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
