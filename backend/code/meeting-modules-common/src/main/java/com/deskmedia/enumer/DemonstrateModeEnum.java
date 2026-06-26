package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 演示模式枚举
 * @date 2024/1/27 18:19
 */
public enum DemonstrateModeEnum implements BaseEnum<String, Integer> {

    open_model(1, "开启模式"),
    close_model(2, "关闭模式"),
    ;

    public Integer value;
    public String name;

    DemonstrateModeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public DemonstrateModeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public DemonstrateModeEnum setName(String name) {
        this.name = name;
        return this;
    }

}
