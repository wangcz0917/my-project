package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 远程信号类型
 * @author chenjc
 * @date 13/8/2024 10:52
 */
public enum RemoteSignalTypeEnum implements BaseEnum<String, Integer> {

    live(0,"流媒体"),

    udp(1,"UDP"),

    rtmp(2,"RTMP"),

    webrtc(3,"WEBRTC"),

    ;

    private Integer value;
    private String name;

    RemoteSignalTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public RemoteSignalTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public RemoteSignalTypeEnum setName(String name) {
        this.name = name;
        return this;
    }

}