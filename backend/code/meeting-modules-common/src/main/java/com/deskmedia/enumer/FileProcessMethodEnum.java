package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 文件处理方式 1：转PDF，2：转图片，4：转HTML，8：转小图
 * @author chenjc
 * @date 2024/1/24 10:26
 */
public enum FileProcessMethodEnum implements BaseEnum<String, Integer> {

    NOT_PROCESS(0, "不处理"),
    CONVERT_PDF(1, "转PDF"),
    CONVERT_SLICING(2, "转图片"),
    CONVERT_HTML(4, "转HTML"),
    CONVERT_SMALL_PICTURE(8, "转小图");

    Integer value;
    String name;

    FileProcessMethodEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public FileProcessMethodEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public FileProcessMethodEnum setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * 给定的累加值是否包含指定的枚举
     * @param methodEnum
     * @param sumValue
     * @return
     */
    public static boolean contain(FileProcessMethodEnum methodEnum, Integer sumValue){
        if(sumValue == null){
            return false;
        }
        return (methodEnum.value & sumValue) == methodEnum.value;
    }


}