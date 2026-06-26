package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 *
 * websocket 注册类型
 * @Author chenjiacheng
 * @Date 2019/9/3 11:04
 */
public enum ClientType implements BaseEnum<String, Integer> {

    CLIENT(0, "客户端"),
    SYSTEM(1, "后台系统"),
    ELEVATOR(2, "升降机"),
    PAD(3, "PAD"),
    ELEVATOR_BIG_SCREEN(4, "升降机大屏"),
    PAD_BIG_SCREEN(5, "PAD大屏"),
    WAIT_ROOM(6, "侯会室"),
    TEA_ROOM(7, "茶水间"),
    DOORPLATE(8, "门牌"),
    PAD_CONTROL(9, "PAD中控"),
    TELEVISION(10,"电视"),
    GUIDE(11, "导览屏"),
    HG_DEVICE(12,"会控屏"),
    ASR_SERVICE(13, "实时语音识别服务"),
    WAIT_SCREEN(NodeTypeEnum.waitScreen.getValue(), "侯会屏"),
    ;

    Integer value;
    String name;

    ClientType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ClientType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ClientType setName(String name) {
        this.name = name;
        return this;
    }
}
