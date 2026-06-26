package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 设备状态
 *
 * @Author:yuanlx
 * @Date:2022/11/9 18:01
 */
public enum EquMonitoringStatus implements BaseEnum<String, Integer> {

    offline(0, "离线"),
    inline(1, "在线");

    Integer value;
    String name;

    EquMonitoringStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public EquMonitoringStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public EquMonitoringStatus setName(String name) {
        this.name = name;
        return this;
    }
}
