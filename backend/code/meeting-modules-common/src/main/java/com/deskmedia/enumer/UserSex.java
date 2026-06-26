package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * 用户性别枚举
 * @Author chenjiacheng
 * @Date 2019/9/5 13:26
 */
public enum UserSex implements BaseEnum<String, Integer> {

    secret(0, "保密"),
    man(1, "男"),
    woman(2, "女");

    Integer value;
    String name;

    UserSex(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public UserSex setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UserSex setName(String name) {
        this.name = name;
        return this;
    }

    public static String getNameByCode(Integer value) {
        for (UserSex e : values()) {
            if (e.getValue().equals(value)) {
                return e.getName();
            }
        }
        return UserSex.secret.getName();
    }
}
