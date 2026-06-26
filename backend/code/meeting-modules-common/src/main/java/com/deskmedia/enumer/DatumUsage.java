package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 资料库文件使用方式（权限）
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum DatumUsage implements BaseEnum<String, Integer> {

    common(1, "公共"),
    privated(2, "私有"),
    meeting(4, "会议");

    Integer value;
    String name;

    DatumUsage(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public DatumUsage setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public DatumUsage setName(String name) {
        this.name = name;
        return this;
    }
}
