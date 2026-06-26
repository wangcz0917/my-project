package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 格式类型状态
 *
 * @Author:chenjiacheng
 * @Date:2019年1月7日 14点47分
 */
public enum FileFormatStatus implements BaseEnum<String, Integer> {

    unused(0, "未使用"),
    normal(1, "启用"),
    disable(2, "禁用");

    Integer value;
    String name;

    FileFormatStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public FileFormatStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public FileFormatStatus setName(String name) {
        this.name = name;
        return this;
    }

    public static String getName(Integer value) {

        String name = "";

        switch (value) {

            case 0: {
                name = FileFormatStatus.unused.name;
                break;
            }

            case 1: {
                name = FileFormatStatus.normal.name;
                break;
            }
            case 2: {
                name = FileFormatStatus.disable.name;
                break;
            }
            default:
        }

        return name;

    }
}
