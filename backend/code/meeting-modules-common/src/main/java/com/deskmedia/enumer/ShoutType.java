package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 呼叫服务类型
 *
 * @Author:CHENJH
 * @Date:2018/10/24 11:01
 */
public enum ShoutType implements BaseEnum<String, Integer> {

    ZDY(1, "自定义"),
    WZ(2, "文字"),
    SX(3, "手写");

    Integer value;
    String name;

    ShoutType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ShoutType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ShoutType setName(String name) {
        this.name = name;
        return this;
    }
}
