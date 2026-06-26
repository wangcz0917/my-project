package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum MeetingTypeEnum implements BaseEnum<String, Integer> {

    //普通会议
    ORDINARY(1,"普通会议"),
    //模板会议
    TEMPLATE(2,"模板会议");

    private Integer value;
    private String name;

    MeetingTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public MeetingTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MeetingTypeEnum setName(String name) {
        this.name = name;
        return this;
    }
}
