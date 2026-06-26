package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 发送短信信息类型
 * @author chenjiacheng
 * @since 2020/6/1 17:02
 */
public enum SendSmsType implements BaseEnum<String, Integer> {

    userLogin(1, "用户登录"),
    bindPhone(2, "绑定手机"),

    ;
    Integer value;
    String name;

    SendSmsType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public SendSmsType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public SendSmsType setName(String name) {
        this.name = name;
        return this;
    }


}
