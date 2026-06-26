package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 登录失败错误码枚举
 */
public enum LoginFailCodeEnum implements BaseEnum<String, Integer> {

    USER_NOT_EXIST(10001, "用户不存在"),
    USER_INCORRECT(10002, "用户名或密码错误"),
    USER_DISABLE(10003, "用户被禁用"),
    USER_LOCK(10004, "用户被锁定"),
    USER_NOT_AUTHORIZING(10005, "用户授权中"),
    USER_NOT_AUTHORIZED(10006, "用户未授权"),
    USER_DEVICE_DENY(10007, "用户使用不允许的设备登录"),
    ;

    Integer value;
    String name;

    LoginFailCodeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public LoginFailCodeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public LoginFailCodeEnum setName(String name) {
        this.name = name;
        return this;
    }

}
