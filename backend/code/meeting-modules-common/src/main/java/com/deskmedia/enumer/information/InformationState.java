package com.deskmedia.enumer.information;

/**
 * 信息发布-信息状态
 * @author chenjc
 * @date 2023/8/18 14:12
 */
public enum InformationState {

    stop(1, "发布"),
    publish(2, "停止");
    int value;
    String describe;

    InformationState(int value, String describe) {
        this.value = value;
        this.describe = describe;
    }

    public int getValue() {
        return value;
    }
}
