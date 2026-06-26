package com.deskmedia.api.response;

import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.Optional;

@Data
public class NodeListResponse extends BaseResponse{


    /***
     * 终端ID
     */
    private String id;

    /***
     * 终端编号
     */
    private String nodeNo;

    /***
     * 终端Mac地址
     */
    private String mac;

    /***
     * 会议室终端ID
     */
    private String roomNodeId;


    /***
     * 终端类型，枚举值【终端类型】
     */
    private Integer nodeType;

    public static NodeListResponse entityTo(RoomNodeRel roomNodeRel){

        Node node = Optional.ofNullable(roomNodeRel.getNode()).orElseGet(Node::new);
        NodeListResponse response = new NodeListResponse();
        response.setId(node.getPkid());
        response.setRoomNodeId(roomNodeRel.getPkid());
        response.setNodeNo(node.getNodeNo());
        response.setNodeType(node.getNodeType());
        response.setMac(node.getMac());
        return response;
    }


}
