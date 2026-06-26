package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 批注文件保存方式
 * @author chenjiacheng
 * @since 2020/5/11 9:49
 */
public enum DatumSaveWay implements BaseEnum<String, String> {

    ORIGINAL_FILE("OriginalFile","覆盖源文件"),
    NEW_FILE("NewFile","产生新文件");

    String value;
    String name;

    DatumSaveWay(String value, String name) {
        this.value = value;
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public DatumSaveWay setValue(String value) {
        this.value = value;
        return this;
    }

    public String getName() {
        return name;
    }

    public DatumSaveWay setName(String name) {
        this.name = name;
        return this;
    }

}
