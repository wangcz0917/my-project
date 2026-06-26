package com.deskmedia.api.response;

import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class RoomNodeResponse extends BaseResponse{


    /***
     * 终端ID
     */
    private String id;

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


    public static RoomNodeResponse entityTo(RoomNodeRel roomNodeRel, Node node){
        RoomNodeResponse response = new RoomNodeResponse();
        response.setId(node.getPkid());
        response.setRoomNodeId(roomNodeRel.getPkid());
        response.setNodeType(node.getNodeType());
        response.setMac(node.getMac());
        return response;
    }


}
