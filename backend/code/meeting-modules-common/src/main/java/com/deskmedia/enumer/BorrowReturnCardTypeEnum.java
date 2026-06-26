package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum BorrowReturnCardTypeEnum implements BaseEnum<String, Integer> {

    equipment(1, "终端设备"),
    user(2, "人员"),
    ;


    Integer value;
    String name;

    BorrowReturnCardTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public BorrowReturnCardTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public BorrowReturnCardTypeEnum setName(String name) {
        this.name = name;
        return this;
    }

    public static List<Map<String, Object>> getMap(){
        List<Map<String, Object>> list = new ArrayList<>();
        for(BorrowReturnCardTypeEnum e: values()){
            Map<String, Object> map = new HashMap<>();
            map.put("type", e.getValue());
            map.put("typeName", e.getName());
            list.add(map);
        }
        return list;
    }

    public static String getTypeStr(Integer key) {
        for(BorrowReturnCardTypeEnum e: values()){
            if(e.getValue().equals(key)){
                return e.getName();
            }
        }
        return "";
    }

    public static BorrowReturnCardTypeEnum getType(Integer key) {
        for(BorrowReturnCardTypeEnum e: values()){
            if(e.getValue().equals(key)){
                return e;
            }
        }
        return null;
    }
}
