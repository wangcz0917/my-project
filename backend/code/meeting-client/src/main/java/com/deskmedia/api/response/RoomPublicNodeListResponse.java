package com.deskmedia.api.response;

import com.deskmedia.business.node.entity.PublicNode;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class RoomPublicNodeListResponse extends BaseResponse{

    private String id;
    private String nodeName;
    private String img;
    private String smallImg;


    public static RoomPublicNodeListResponse entityTo(PublicNode publicNode){
        RoomPublicNodeListResponse response = new RoomPublicNodeListResponse();
        response.setId(publicNode.getPkid());
        response.setNodeName(publicNode.getNodeName());
        response.setImg(publicNode.getImg());
        response.setSmallImg(publicNode.getSmallImg());
        return response;
    }


}
