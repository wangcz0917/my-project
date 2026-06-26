package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 菜单状态
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum MenuStatusEnum implements BaseEnum<String, Boolean> {

    notUse(false, "不可用"),
    available(true, "可用"),
    ;

    Boolean value;
    String name;

    MenuStatusEnum(Boolean value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Boolean getValue() {
        return value;
    }

    @Override
    public MenuStatusEnum setValue(Boolean value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MenuStatusEnum setName(String name) {
        this.name = name;
        return this;
    }
}
