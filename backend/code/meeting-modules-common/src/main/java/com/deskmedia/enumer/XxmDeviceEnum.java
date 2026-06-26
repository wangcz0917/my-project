package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * Created on 2020/10/20.
 *
 * @author 叶振东
 */
public enum XxmDeviceEnum implements BaseEnum<String, Integer> {

    DEVICE("设备", 1),
    ELEVATOR("升降机", 2),
    STRAW("麦秆", 3),
    TABLE_PLATE("桌牌", 4);

    String name;
    Integer value;

    XxmDeviceEnum(String name, Integer value) {
        this.name = name;
        this.value = value;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public XxmDeviceEnum setName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public XxmDeviceEnum setValue(Integer value) {
        this.value = value;
        return this;
    }
}
