package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum BorrowReturnCardStatusEnum implements BaseEnum<String, Integer> {

    unused(0, "未激活"),
    normal(1, "正常"),
    stop(2, "停用"),
    error(3, "异常"),
    ;


    Integer value;
    String name;

    BorrowReturnCardStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public BorrowReturnCardStatusEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public BorrowReturnCardStatusEnum setName(String name) {
        this.name = name;
        return this;
    }

    public static List<Map<String, Object>> getMap(){
        List<Map<String, Object>> list = new ArrayList<>();
        for(BorrowReturnCardStatusEnum e: values()){
            Map<String, Object> map = new HashMap<>();
            map.put("type", e.getValue());
            map.put("typeName", e.getName());
            list.add(map);
        }
        return list;
    }

    public static String getStatusStr(Integer key) {
        for(BorrowReturnCardStatusEnum e: values()){
            if(e.getValue().equals(key)){
                return e.getName();
            }
        }
        return "";
    }

    public static BorrowReturnCardStatusEnum getType(Integer key) {
        for(BorrowReturnCardStatusEnum e: values()){
            if(e.getValue().equals(key)){
                return e;
            }
        }
        return null;
    }
}
