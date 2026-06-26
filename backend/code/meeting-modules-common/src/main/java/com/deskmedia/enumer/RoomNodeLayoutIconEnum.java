package com.deskmedia.enumer;

/**
 * 中控布局元素图标枚举
 * @author chenjc
 * @date 17/7/2024 14:47
 */
public enum RoomNodeLayoutIconEnum {


    layoutNode(Type.device, "layoutNode", "升降机"),
    layoutScreen(Type.device, "layoutScreen", "大屏"),
    layoutPad(Type.device, "layoutPad", "平板"),
    layoutDoorplate(Type.device, "layoutDoorplate", "门牌"),
    layoutTelevision(Type.device, "layoutTelevision", "电视机"),
    layoutTableCard(Type.device, "0", "桌牌"),
    layoutMicrophone(Type.device, "layoutMicrophone", "升降麦秆"),
    layoutInk(Type.device, "layoutInk", "墨水瓶"),
    layoutFirmware(Type.device, "layoutFirmware", "固件"),
    layoutVoicePickup(Type.device, "layoutVoicePickup", "拾音终端"),
    layoutWaitScreen(Type.device, "layoutWaitScreen", "侯会屏"),
    layoutMobile(Type.device, "layoutMobile", "手机端"),

    layoutChair(Type.chair, "layoutChair", "椅子"),
    layoutChairLeft(Type.chair, "layoutChairLeft", "椅子-左"),
    layoutChairRight(Type.chair, "layoutChairRight", "椅子-右"),
    layoutChairBack(Type.chair, "layoutChairBack", "椅子-背面"),

    ;



    private final Type type;
    private final String style;
    private final String describe;
    private Boolean isDefault = false;


    RoomNodeLayoutIconEnum(Type type, String style, String describe) {
        this.type = type;
        this.style = style;
        this.describe = describe;
    }

    RoomNodeLayoutIconEnum(Type type, String style, String describe, Boolean isDefault) {
        this.type = type;
        this.style = style;
        this.describe = describe;
        this.isDefault = isDefault;
    }


    public Type getType() {
        return type;
    }

    public String getStyle() {
        return style;
    }

    public String getDescribe() {
        return describe;
    }

    public Boolean getDefault() {
        return isDefault;
    }

    /**
     * 中控布局图标-类型枚举
     */
    public enum Type {
        device, chair
    }


}
