package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum RoleSourceEnum implements BaseEnum<String, Integer> {
    INTERNAL(1, "内置角色"),
    custom(2, "自定义角色"),
    ;

    Integer value;
    String name;

    RoleSourceEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public RoleSourceEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public RoleSourceEnum setName(String name) {
        this.name = name;
        return this;
    }
}
