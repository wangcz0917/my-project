package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

import java.util.Arrays;
import java.util.List;

public enum NodeTypeEnum implements BaseEnum<String, Integer> {

    elevator(1, "升降机", NodeSystemEnum.WINDOWS, true, RoomNodeLayoutIconEnum.layoutNode, true),
    bigScreen(2, "大屏", NodeSystemEnum.WINDOWS,false, RoomNodeLayoutIconEnum.layoutScreen, true),
    pad(3, "PAD", NodeSystemEnum.ANDROID,true, RoomNodeLayoutIconEnum.layoutPad, true),
    doorPlate(4, "门牌", NodeSystemEnum.ANDROID,false, RoomNodeLayoutIconEnum.layoutDoorplate, true),
    television(5, "电视机", NodeSystemEnum.OTHER,false, RoomNodeLayoutIconEnum.layoutTelevision, false),
    tablePlate(6, "桌牌", NodeSystemEnum.OTHER,false, RoomNodeLayoutIconEnum.layoutTableCard, true),
    liftTablePlate(7, "升降桌牌", NodeSystemEnum.OTHER,false, RoomNodeLayoutIconEnum.layoutTableCard, true),
    liftStraw(8, "升降麦杆", NodeSystemEnum.OTHER,false, RoomNodeLayoutIconEnum.layoutMicrophone, true),
    inkScreen(9, "墨水屏", NodeSystemEnum.OTHER,false, RoomNodeLayoutIconEnum.layoutInk, true),
    linuxTablePlate(10, "linux桌牌", NodeSystemEnum.LINUX,false, RoomNodeLayoutIconEnum.layoutTableCard, true),
    guide(11, "导览屏", NodeSystemEnum.ANDROID,false, RoomNodeLayoutIconEnum.layoutNode, true),
    huikong(12, "会控", NodeSystemEnum.OTHER,false, RoomNodeLayoutIconEnum.layoutNode, true),
    wifiTablePlate(13, "WiFi墨水屏", NodeSystemEnum.OTHER,true, RoomNodeLayoutIconEnum.layoutInk, true),
    waitScreen(14, "侯会屏", NodeSystemEnum.ANDROID,false, RoomNodeLayoutIconEnum.layoutWaitScreen, true),
    wiredTablePlate(17, "有线墨水屏", NodeSystemEnum.OTHER,false, RoomNodeLayoutIconEnum.layoutInk, true),
    newTablePlate(18, "新款桌牌", NodeSystemEnum.OTHER,false, RoomNodeLayoutIconEnum.layoutTableCard, true),
    voicePickup(19, "拾音终端", NodeSystemEnum.OTHER,false, RoomNodeLayoutIconEnum.layoutVoicePickup, true),
    mobile(20, "手机端", NodeSystemEnum.OTHER,false, RoomNodeLayoutIconEnum.layoutMobile, true),
    ;


    Integer value;
    String name;

    /**
     * 这些类型的终端在会议室内取消授权后会直接删除
     */
    public static List<NodeTypeEnum> ONLY_IN_ROOM_NODE_TYPES = Arrays.asList(tablePlate, liftTablePlate, linuxTablePlate, wifiTablePlate, liftStraw, newTablePlate);

    /**
     * 默认操作系统
     */
    NodeSystemEnum defaultSystem;

    /**
     * 是否有椅子
     */
    Boolean hasChair;

    /**
     * 是否需要授权
     */
    Boolean needPermit;

    /**
     * 布局图标
     */
    RoomNodeLayoutIconEnum roomNodeLayoutIconEnum;


    NodeTypeEnum(Integer value, String name, NodeSystemEnum defaultSystem, Boolean hasChair, RoomNodeLayoutIconEnum roomNodeLayoutIconEnum, Boolean needPermit) {
        this.value = value;
        this.name = name;
        this.defaultSystem = defaultSystem;
        this.hasChair = hasChair;
        this.roomNodeLayoutIconEnum = roomNodeLayoutIconEnum;
        this.needPermit = needPermit;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public NodeTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public NodeTypeEnum setName(String name) {
        this.name = name;
        return this;
    }

    public NodeSystemEnum getDefaultSystem() {
        return defaultSystem;
    }

    public Boolean getHasChair() {
        return hasChair;
    }

    public Boolean getNeedPermit() {
        return needPermit;
    }

    public RoomNodeLayoutIconEnum getLayoutElementIconEnum() {
        return roomNodeLayoutIconEnum;
    }

    public static String getTypeStr(Integer key) {
        for(NodeTypeEnum e: values()){
            if(e.getValue() == key){
                return e.getName();
            }
        }
        return "";
    }

    public static NodeTypeEnum getType(Integer key) {
        for(NodeTypeEnum e: values()){
            if(e.getValue() == key){
                return e;
            }
        }
        return null;
    }
}
