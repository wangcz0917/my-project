package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum ExtendFieldDataType implements BaseEnum<String, Integer> {

    string(1, "字符串"),
    integer(2, "整形"),
    decimal(3, "浮点型"),
    date(4, "时间类型"),
    datescope(5, "时间域"),
    textarea(6, "文本域"),
    booleans(7, "布尔型");

    Integer value;
    String name;

    ExtendFieldDataType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ExtendFieldDataType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ExtendFieldDataType setName(String name) {
        this.name = name;
        return this;
    }
}
