package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 角色类型
 * @Author:chenjiacheng
 * @Date:2018/11/21 15:18
 */
public enum RoleType implements BaseEnum<String, Integer> {

    /**
     * 系统管理，后端角色后台管理员三元权限
     */
    system(1, "系统管理"),
    /**
     * 前端管理，前端角色用于客户端人员设置权限
     */
    customer(2, "前端管理"),
    /**
     * 业务管理，普通角色用于参会人员设置权限
     */
    common(3, "业务管理");

    Integer value;
    String name;

    RoleType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public RoleType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public RoleType setName(String name) {
        this.name = name;
        return this;
    }
}
