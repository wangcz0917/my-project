package com.deskmedia.enumer.module;

import com.deskmedia.base.BaseEnum;
import com.deskmedia.enumer.RoleSourceEnum;

public enum MenuTypeEnum implements BaseEnum<String, Integer> {
    CATALOG(1, "目录"),
    MENU(2, "菜单"),
    BUTTON(3, "按钮");

    private Integer value;
    private String name;

    MenuTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public MenuTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MenuTypeEnum setName(String name) {
        this.name = name;
        return this;
    }
}
