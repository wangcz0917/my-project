package com.deskmedia.mqtt;

import com.deskmedia.base.BaseEnum;

/**
 * mqtt消息种类
 *
 * @author yuanlingxiang
 * @date 2023/3/23
 */
public enum MQTTMessageKindsEnum implements BaseEnum<String, Integer> {
    /**
     * 命令
     */
    CODE(2001, "命令"),
    /**
     * 消息通知
     */
    MESSAGE(2002, "消息通知"),
    /**
     * 数据
     */
    DATA(2003, "数据");

    /**
     * 值
     */
    Integer value;
    /**
     * 名称
     */
    String name;

    MQTTMessageKindsEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public MQTTMessageKindsEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MQTTMessageKindsEnum setName(String name) {
        this.name = name;
        return this;
    }
}
