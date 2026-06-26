package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;


/**
 * 会议资料保存方式
 * @author chenjc
 * @date 2024/3/28 17:59
 */
public enum DatumSaveMethodEnum implements BaseEnum<String, String> {
    USER_NEW_FILE("NewFile", "个人新文件"),
    COVER_ORIGIN_FILE("OriginalFile", "覆盖源文件"),
    ;
    String value;
    String name;

    DatumSaveMethodEnum(String value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public DatumSaveMethodEnum setValue(String value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public DatumSaveMethodEnum setName(String name) {
        this.name = name;
        return this;
    }




}