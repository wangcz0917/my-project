package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 用户语言类型枚举
 * @author chenjc
 * @date 2025-03-18 15:27
 */
public enum UserLanguageEnum implements BaseEnum<String, Integer> {

    chinese(1, "中文"),
    english(2, "英文");

    private Integer value;
    private String name;

    UserLanguageEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public UserLanguageEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UserLanguageEnum setName(String name) {
        this.name = name;
        return this;
    }

    public static String getNameByCode(Integer value) {
        for (UserLanguageEnum item : UserLanguageEnum.values()) {
            if (item.getValue().equals(value)) {
                return item.getName();
            }
        }
        return null;
    }

}
