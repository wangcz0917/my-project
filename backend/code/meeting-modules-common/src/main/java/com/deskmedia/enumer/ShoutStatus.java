package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * @author 叶振东
 * @date 2019/9/5
 */
public enum ShoutStatus implements BaseEnum<String, Integer> {
    UNPROCESSED(0, "未处理"),
    PROCESSED(1, "已处理");

    Integer value;
    String name;

    ShoutStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ShoutStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ShoutStatus setName(String name) {
        this.name = name;
        return this;
    }
}
