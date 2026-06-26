package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 用户状态
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum UserType implements BaseEnum<String, Integer> {

    superManager(1, "超级管理员"),
    systemManager(2, "系统管理员"),
    normal(4, "普通人员"),
    work(8, "工作人员"),
    clerk(16, "文秘人员"),
    XTGLY(32, "内部人员"),
    temp(64, "临时人员"),

    ;

    Integer value;
    String name;

    UserType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public UserType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UserType setName(String name) {
        this.name = name;
        return this;
    }
}
