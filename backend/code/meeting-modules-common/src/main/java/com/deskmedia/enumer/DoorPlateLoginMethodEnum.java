package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 门牌登录方式
 * @author chenjc
 * @date 2025-01-04 09:39
 */
public enum DoorPlateLoginMethodEnum implements BaseEnum<String, Integer> {

    face_login(1, "人脸登录"),
    phone_scan_code_login(2, "手机扫码登录"),
    pass_login(4, "客户端"),
    card_login(8, "客户端"),
    ;


    Integer value;
    String name;

    DoorPlateLoginMethodEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public DoorPlateLoginMethodEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public DoorPlateLoginMethodEnum setName(String name) {
        this.name = name;
        return this;
    }
}