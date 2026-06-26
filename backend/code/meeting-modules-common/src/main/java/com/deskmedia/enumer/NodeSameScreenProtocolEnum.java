package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * 终端同屏协议
 * @return
 * @author chenjc
 * @date 2024/3/25 9:48
 */
public enum NodeSameScreenProtocolEnum implements BaseEnum<String, String> {

    WEBRTC("webrtc", "webrtc协议", 1),
    RTMP("rtmp", "rtmp协议", 2);

    String value;
    String name;

    /**
     * 协议优先级 值越小优先级越高
     */
    Integer sort = 99;

    NodeSameScreenProtocolEnum(String value, String name, Integer sort) {
        this.value = value;
        this.name = name;
        this.sort = sort;
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public NodeSameScreenProtocolEnum setValue(String value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public NodeSameScreenProtocolEnum setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getSort() {
        return sort;
    }
}
