package com.deskmedia.dto;

import lombok.Data;

import java.util.Arrays;

@Data
public class NodeDataClassDTO {

    private String roomNodeId;
    private String nodeId;
    private String nodeNo;
    private String os;
    private String layoutDeviceStyle;
    private String layoutChairPoint;
    private String layoutDevicePoint;
    private String layoutChairStyle;

    public enum Os {
        INIT,ADD_,DEL_,EDIT_
    }

    public static Os getOsEnum(String val){
        return Arrays.stream(Os.values()).filter(e -> e.name().equals(val)).findAny().orElse(null);
    }

}
