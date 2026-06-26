package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 翻页方式
 * @author chenjc
 * @date 2024/1/27 18:20
 */
public enum PageTurnMethodEnum implements BaseEnum<String, Integer> {

    CONTINUOUS_PAGE(1, "连续翻页"),
    SIGNLE_PAGE(2, "单独翻页"),
    ;

    public Integer value;
    public String name;

    PageTurnMethodEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public PageTurnMethodEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public PageTurnMethodEnum setName(String name) {
        this.name = name;
        return this;
    }

}

