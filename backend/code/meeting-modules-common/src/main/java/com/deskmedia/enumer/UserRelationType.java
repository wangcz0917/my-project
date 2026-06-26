package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 用户关联类型：0=微信 2钉钉
 * @author chenjiacheng
 * @since 2020/6/1 17:02
 */
public enum UserRelationType implements BaseEnum<String, Integer> {

    wechat(0, "微信"),
    dingding(1, "钉钉");

    private Integer value;
    private String name;

    UserRelationType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public UserRelationType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UserRelationType setName(String name) {
        this.name = name;
        return this;
    }


}
