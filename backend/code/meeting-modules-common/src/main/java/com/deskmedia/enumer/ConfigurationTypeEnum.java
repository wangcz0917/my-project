package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 配置类型枚举类
 *
 * @author yangaodi
 * @date 2022/4/11
 */
public enum ConfigurationTypeEnum implements BaseEnum<String, Integer> {
    /**
     * 平常值，不需要转换直接使用的
     */
    Ordinary(0, "平常值"),
    /**
     * 对象值字符串值，需要转换才能使用的
     */
    Object(1, "对象值");

    /**
     * 值
     */
    Integer value;
    /**
     * 名称
     */
    String name;

    ConfigurationTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ConfigurationTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ConfigurationTypeEnum setName(String name) {
        this.name = name;
        return this;
    }
}
