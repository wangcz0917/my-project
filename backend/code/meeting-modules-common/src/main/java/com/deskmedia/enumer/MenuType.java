package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 菜单类型
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum MenuType implements BaseEnum<String, Integer> {


    normal(1, "正常"),
    custom(2, "自定义"),
    system(3, "系统模块");

    Integer value;
    String name;

    MenuType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public MenuType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MenuType setName(String name) {
        this.name = name;
        return this;
    }
}
