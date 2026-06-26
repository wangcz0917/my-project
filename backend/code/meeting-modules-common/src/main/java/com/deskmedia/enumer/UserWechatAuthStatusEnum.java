package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 微信用户授权状态
 * @author: chenjiacheng
 * @date: 2019/12/9 14:18
 **/
public enum UserWechatAuthStatusEnum implements BaseEnum<String, Integer> {


    TEMPORARY(0, "临时"),
    WAIT_AUTH(1, "等待授权"),
    HAS_AUTH(2, "已授权"),
    REJECT(3, "驳回");

    Integer value;
    String name;

    UserWechatAuthStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public UserWechatAuthStatusEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UserWechatAuthStatusEnum setName(String name) {
        this.name = name;
        return this;
    }
}
