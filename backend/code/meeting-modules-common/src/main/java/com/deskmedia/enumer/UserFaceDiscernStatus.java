package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 人脸识别照状态
 * @author chenjc
 * @date 22/7/2024 11:39
 */
public enum UserFaceDiscernStatus implements BaseEnum<String, Integer> {

    not_uploaded(1, "未上传"),
    verifying_failed(2, "检验失败"),
    verifying_success(3, "检验成功"),

    ;

    Integer value;
    String name;

    UserFaceDiscernStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public UserFaceDiscernStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UserFaceDiscernStatus setName(String name) {
        this.name = name;
        return this;
    }
}