package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 客户端主题
 */
public enum ThemeType implements BaseEnum<String, String> {

    BLUE("b", "蓝色"),
    CUSTOM("e", "自定义"),
    ENGLISHEDITION("d", "英文版"),
    JETBLACK("black", "曜石黑"),
    PARTYRED("red", "党政红"),
    PEOPLE("c", "人大"),
    RED("a", "红色"),
    SAPPHIRE("artblue", "科技蓝");

    String value;
    String name;

    ThemeType(String value, String name) {
        this.value = value;
        this.name = name;
    }


    @Override
    public String getValue() {
        return value;
    }

    @Override
    public ThemeType setValue(String value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ThemeType setName(String name) {
        this.name = name;
        return this;
    }

}
