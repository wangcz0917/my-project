package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum BorrowReturnRegisterStatusEnum implements BaseEnum<String, Integer> {

    inborrow(1, "借用中"),
    inreturn(2, "已归还"),
    ;


    Integer value;
    String name;

    BorrowReturnRegisterStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public BorrowReturnRegisterStatusEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public BorrowReturnRegisterStatusEnum setName(String name) {
        this.name = name;
        return this;
    }

    public static List<Map<String, Object>> getMap(){
        List<Map<String, Object>> list = new ArrayList<>();
        for(BorrowReturnRegisterStatusEnum e: values()){
            Map<String, Object> map = new HashMap<>();
            map.put("type", e.getValue());
            map.put("typeName", e.getName());
            list.add(map);
        }
        return list;
    }

    public static String getStatusStr(Integer key) {
        for(BorrowReturnRegisterStatusEnum e: values()){
            if(e.getValue().equals(key)){
                return e.getName();
            }
        }
        return "";
    }

    public static BorrowReturnRegisterStatusEnum getType(Integer key) {
        for(BorrowReturnRegisterStatusEnum e: values()){
            if(e.getValue().equals(key)){
                return e;
            }
        }
        return null;
    }
}
