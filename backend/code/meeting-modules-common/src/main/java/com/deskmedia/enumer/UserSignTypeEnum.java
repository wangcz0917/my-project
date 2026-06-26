package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 人员签到类型枚举类
 *
 * @author yangaodi
 * @date 2022/4/13
 */
public enum UserSignTypeEnum implements BaseEnum<String, Integer> {
    /**
     * 未签到
     */
    Absent(0, "未签到"),
    /**
     * 已签到
     */
    SignIn(1, "已签到"),
    /**
     * 请假中
     */
    AskOff(2, "请假中");

    /**
     * 值
     */
    Integer value;
    /**
     * 名称
     */
    String name;

    UserSignTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public UserSignTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UserSignTypeEnum setName(String name) {
        this.name = name;
        return this;
    }
}
