package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum ExtendFieldUseType implements BaseEnum<String, Integer> {

    meeting(1, "会议"),
    topic(2, "议题"),
    ;

    private Integer value;
    private String name;

    ExtendFieldUseType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ExtendFieldUseType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ExtendFieldUseType setName(String name) {
        this.name = name;
        return this;
    }
}
