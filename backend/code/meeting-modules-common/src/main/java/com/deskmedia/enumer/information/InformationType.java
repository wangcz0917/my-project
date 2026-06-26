package com.deskmedia.enumer.information;

/**
 * 信息发布-信息类型
 * @author chenjc
 * @date 2023/8/18 14:12
 */
public enum InformationType {

    text(1, "文案"),
    image(2, "图片"),
    video(3, "视频");
    int value;
    String describe;

    InformationType(int value, String describe) {
        this.value = value;
        this.describe = describe;
    }

    public int getValue() {
        return value;
    }
}
