package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

import java.util.*;

/**
 * Created with IntelliJ IDEA.
 * Description: TCP设备控制编码
 * @Author:chenjiacheng
 * @Date:2018/12/3 16:03
 */
public enum ConfigEncoding implements BaseEnum<String, Integer> {


    DEFAULT(0, "DEFAULT"),
    HEX(1, "HEX"),
    UTF8(2, "UTF8"),
    GB2312(3, "GB2312"),
    GBK(4, "GBK"),
    ASCII(5, "ASCII");

    Integer value;
    String name;

    ConfigEncoding(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ConfigEncoding setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ConfigEncoding setName(String name) {
        this.name = name;
        return this;
    }

    public static List<Map<String, Object>> queryAll() {

        List<Map<String, Object>> list = new ArrayList<>();

        for (ConfigEncoding t : ConfigEncoding.values()) {
            Map<String, Object> tempMap = new HashMap<String, Object>();
            tempMap.put("name", t.getName());
            tempMap.put("value",t.getValue());
            list.add(tempMap);
        }

        return list;
    }

    public static String getNameByValue(Integer value){
        return Arrays.stream(ConfigEncoding.values()).filter((v) -> v.getValue() == value).findFirst().get().getName();
    }


}
