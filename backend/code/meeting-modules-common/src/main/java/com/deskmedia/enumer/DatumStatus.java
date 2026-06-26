package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 资料库文件状态
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum DatumStatus implements BaseEnum<String, Integer> {

    normal(1, "正常"),
    archive(2, "归档"),
    disable(3, "禁用"),
    delete(4, "删除");

    Integer value;
    String name;

    DatumStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public DatumStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public DatumStatus setName(String name) {
        this.name = name;
        return this;
    }
}
