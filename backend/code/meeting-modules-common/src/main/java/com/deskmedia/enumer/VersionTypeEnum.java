package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 项目版本类型枚举类
 *
 * @author yangaodi
 * @date 2021/7/5
 */
public enum VersionTypeEnum implements BaseEnum<String, Integer> {
    /**
     * 旗舰版
     */
    ULTIMATE(1, "旗舰版"),
    /**
     * 标准版
     */
    STANDARD(2, "标准版"),
    /**
     * PadV16版
     */
    PAD(3, "PadV16版");

    /**
     * 值
     */
    Integer value;
    /**
     * 名称
     */
    String name;

    VersionTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public VersionTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public VersionTypeEnum setName(String name) {
        this.name = name;
        return this;
    }
}
