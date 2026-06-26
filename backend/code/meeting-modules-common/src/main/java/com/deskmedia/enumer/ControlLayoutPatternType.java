package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 布局方案项类型
 * @Author:chenjiacheng
 * @Date:2018/12/11 11:45
 */
public enum ControlLayoutPatternType implements BaseEnum<String, Integer> {

    device(1,"设备模型"),
    user(2,"人员模型"),
    seat(3,"座位模型");

    Integer value;
    String name;

    ControlLayoutPatternType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ControlLayoutPatternType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ControlLayoutPatternType setName(String name) {
        this.name = name;
        return this;
    }

    public static List<Map<String, Object>> queryAll() {

        List<Map<String, Object>> list = new ArrayList<>();

        for (ConfigEncoding t : ConfigEncoding.values()) {
            Map<String, Object> tempMap = new HashMap<>();
            tempMap.put("name", t.getName());
            tempMap.put("value",t.getValue());
            list.add(tempMap);
        }
        return list;
    }


}
