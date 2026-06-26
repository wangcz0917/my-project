package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * TCP配置类型
 * @author chenjc
 * @date 2024-10-14 17:23
 */
public enum ConfigType implements BaseEnum<String, Integer> {

    network_to_serial_port(1, "网转串"),
    service(2, "服务"),
    other(3,"其他"),

    ;
    Integer value;
    String name;

    ConfigType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ConfigType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ConfigType setName(String name) {
        this.name = name;
        return this;
    }


}
