package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 源文件查看方式
 * @author chenjc
 * @date 2024/1/27 18:20
 */
public enum SourceViewMethodEnum implements BaseEnum<String, Integer> {

    CLOSE(0, "关闭源文件查看"),
    LOCAL_OPEN(1, "本地查看"),
    ONLINE_OPEN(2, "在线查看"),
    ;

    public Integer value;
    public String name;

    SourceViewMethodEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public SourceViewMethodEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public SourceViewMethodEnum setName(String name) {
        this.name = name;
        return this;
    }

}