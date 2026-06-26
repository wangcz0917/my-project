package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 发送邮箱信息类型
 * @author chenjiacheng
 * @since 2020/6/1 17:02
 */
public enum SendEmailType implements BaseEnum<String, Integer> {

    bindEmail(1, "绑定邮箱"),
    meetingNotice(2, "会议通知"),

    ;
    Integer value;
    String name;

    SendEmailType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public SendEmailType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public SendEmailType setName(String name) {
        this.name = name;
        return this;
    }


}
