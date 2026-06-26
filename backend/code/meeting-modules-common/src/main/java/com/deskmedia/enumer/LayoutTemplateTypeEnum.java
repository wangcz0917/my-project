package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 模板布局类型
 *
 * @Author:chenjh
 * @Date:2018/12/7 11:01
 */
public enum LayoutTemplateTypeEnum implements BaseEnum<String, Integer> {


    front (1, "前屏"),
    behind(2, "后屏"),
    big(3, "大屏"),
    ink(4, "墨水屏"),
    linux(5, "桌牌"),
    navigation(6,"导览屏"),
    wifi(13, "wifi墨水瓶"),
    wiredTablePlate(14, "有线墨水屏"),
    new_front(16, "新款前屏");


    Integer value;
    String name;

    LayoutTemplateTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public LayoutTemplateTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public LayoutTemplateTypeEnum setName(String name) {
        this.name = name;
        return this;
    }
}
