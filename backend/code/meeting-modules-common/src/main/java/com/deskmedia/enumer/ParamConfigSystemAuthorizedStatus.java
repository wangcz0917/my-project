package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * 参数配置授权状态
 * @author chenjc
 * @date 2025-05-14 16:17
 */
public enum ParamConfigSystemAuthorizedStatus implements BaseEnum<String, Integer> {


    normal(1, "正常"),
    authorizing(2, "授权中"),
    unauthorized(3, "未授权");


    Integer value;
    String name;

    ParamConfigSystemAuthorizedStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ParamConfigSystemAuthorizedStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ParamConfigSystemAuthorizedStatus setName(String name) {
        this.name = name;
        return this;
    }
    public static String getStatusStr(Integer key) {
        for(ParamConfigSystemAuthorizedStatus e: values()){
            if(e.getValue().equals(key)){
                return e.getName();
            }
        }
        return "";
    }

    public static String getNameByValue(int value) {
        for (ParamConfigSystemAuthorizedStatus status : ParamConfigSystemAuthorizedStatus.values()) {
            if (status.getValue() == value) {
                return status.getName();
            }
        }
        return null;
    }
}
