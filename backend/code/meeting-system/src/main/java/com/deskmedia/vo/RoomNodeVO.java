package com.deskmedia.vo;

import lombok.Data;

@Data
public class RoomNodeVO {

    private String roomNodeId;
    private Integer channel;
    private Integer nodePort;
    private String layoutNodeStyle;
    private String layoutChairStyle;

    private FrontTemplateInfo frontTemplateInfo;
    private RelevanceRoomNodeInfo relevanceRoomNodeInfo;

    @Data
    public static class FrontTemplateInfo{
        private String id;
        private String tempName;
    }


    @Data
    public static class RelevanceRoomNodeInfo {
        private String roomNodeId;
        private String nodeId;
        private String nodeNo;
    }

}