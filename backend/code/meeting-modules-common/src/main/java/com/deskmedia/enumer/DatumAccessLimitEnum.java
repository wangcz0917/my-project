package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件访问限制
 */
public enum DatumAccessLimitEnum implements BaseEnum<String, Integer> {

    /**所有用户*/
    All_USER(1, "全部用户"),
    /**特定用户*/
    SPECIFY_USER(2, "特定用户"),
    /**个人文件*/
    NEW_FILE(3, "个人文件");

    private Integer value;
    private String name;


    DatumAccessLimitEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public DatumAccessLimitEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public DatumAccessLimitEnum setName(String name) {
        this.name = name;
        return this;
    }

    public static List<Map<String, Object>> queryAll() {

        List<Map<String, Object>> list = new ArrayList<>();

        for (ConfigEncoding t : ConfigEncoding.values()) {
            Map<String, Object> tempMap = new HashMap<>();
            tempMap.put("name", t.getName());
            tempMap.put("value", t.getValue());
            list.add(tempMap);
        }
        return list;
    }

}
