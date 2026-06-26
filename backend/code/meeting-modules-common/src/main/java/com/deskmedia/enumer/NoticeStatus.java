package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 投票状态
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum NoticeStatus implements BaseEnum<String, Integer> {

    notSend(0, "未发送"),
    send(1, "已发送"),
    invalid(2, "已作废");

    Integer value;
    String name;

    NoticeStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public NoticeStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public NoticeStatus setName(String name) {
        this.name = name;
        return this;
    }
}
