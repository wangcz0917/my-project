package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 设备控制类型
 * @Author:chenjiacheng
 * @Date:2018/12/3 16:03
 */
public enum ConfigUse implements BaseEnum<String, Integer> {

    rise(1, "升降机升降控制"),
    table(2, "桌牌升降控制"),
    straw(3,"麦秆控制"),
    schedule(4,"调度服务"),
    start(5,"开机控制"),
    central(6, "中控"),
    matrix(7, "矩阵控制"),
    table_service(8, "桌牌服务"),
    /**
     * 发言主机
     */
    speakHost(9, "发言主机"),
    /**
     * iot按键板
     */
    iotKeyboard (10, "iot按键板"),
    screenMike(11,"升降器和麦秆合并升降控制"),
    other(99, "其他");

    Integer value;
    String name;

    ConfigUse(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ConfigUse setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ConfigUse setName(String name) {
        this.name = name;
        return this;
    }

    public static ConfigUse getConfigUse(Integer key) {

        ConfigUse type;

        switch (key) {
            case 1:
                type = ConfigUse.rise;
                break;
            case 2:
                type = ConfigUse.table;
                break;
            case 3:
                type = ConfigUse.straw;
                break;
            case 4:
                type = ConfigUse.schedule;
                break;
            case 5:
                type = ConfigUse.start;
                break;
            case 6:
                type = ConfigUse.central;
                break;
            case 99:
                type = ConfigUse.other;
                break;
            default:type = null;
        }

        return type;
    }

    public static List<Map<String, Object>> getAll() {

        List<Map<String, Object>> list = new ArrayList<>();
        for (ConfigUse t : ConfigUse.values()) {
            Map<String, Object> tempMap = new HashMap<String, Object>();
            tempMap.put("name", t.getName());
            tempMap.put("value",t.getValue());
            list.add(tempMap);
        }

        return list;
    }



}
