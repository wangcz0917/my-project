package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 响应状态码
 *
 */
public enum ResponseCode implements BaseEnum<String, Integer> {


    ;

    Integer value;
    String name;

    ResponseCode(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ResponseCode setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ResponseCode setName(String name) {
        this.name = name;
        return this;
    }
}
