package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum VoteItemTypeEnum implements BaseEnum<String, Integer> {

    //默认项
    DEFAULT(1,"默认项"),
    //自定义
    CUSTOM(2,"自定义"),
    //评分
    SCORING(3,"评分"),

    ;
    private Integer value;
    private String name;

    VoteItemTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public VoteItemTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public VoteItemTypeEnum setName(String name) {
        this.name = name;
        return this;
    }
}
