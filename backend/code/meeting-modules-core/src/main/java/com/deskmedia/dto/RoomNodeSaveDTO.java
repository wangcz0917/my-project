package com.deskmedia.dto;


import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 会议室终端保存对象
 * @author chenjc
 * @date 2023/11/16 11:29
 */
@Data
@Accessors(chain = true)
public class RoomNodeSaveDTO {

    private String roomNodeId;
    private String roomNo;
    private Integer sort;
    private Integer channel;
    private String layoutNodeStyle;
    private String layoutChairStyle;
    private String relevanceRoomNodeId;
    private String frontTemplateId;
    private Boolean isEnable;
    private NodeSaveDTO nodeInfo;




}
