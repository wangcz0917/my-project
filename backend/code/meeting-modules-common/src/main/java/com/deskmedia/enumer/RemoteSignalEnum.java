package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 远程信号枚举
 * @author chenjc
 * @date 2024/3/28 14:02
 */
public enum RemoteSignalEnum implements BaseEnum<String, Integer> {

    live(0, "流媒体"),
    udp(1, "udp"),
    rtmp(2, "rtmp"),
    webrtc(3, "webrtc"),

    ;

    public Integer value;
    public String name;

    RemoteSignalEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public RemoteSignalEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public RemoteSignalEnum setName(String name) {
        this.name = name;
        return this;
    }

}
