package com.deskmedia.api.response;

import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.entity.NodeDetail;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class RoomNodeDetailResponse extends BaseResponse{

    private String id;
    private String roomNodeId;
    private String nodeNo;
    private String deviceNo;
    private String mac;
    private Integer nodeType;

    private NodeDetailInfo nodeDetailInfo;
    private Object padInfo;
    private Object doorplateInfo;

    @Data
    private static class NodeDetailInfo{

        private String live;
        private Integer vgaPort;
        private Integer vgaPort2;
        private Integer signalType;
    }

    public static RoomNodeDetailResponse entityTo(Node node){


        RoomNodeDetailResponse response = new RoomNodeDetailResponse();
        response.setId(node.getPkid());
        response.setDeviceNo(node.getDeviceNo());
        response.setNodeNo(node.getNodeNo());
        response.setNodeType(node.getNodeType());
        response.setMac(node.getMac());
        return response;
    }


    public static NodeDetailInfo entityTo(NodeDetail nodeDetail) {

        if(nodeDetail == null){
            return null;
        }

        NodeDetailInfo response = new NodeDetailInfo();
        response.setLive(nodeDetail.getLive());
        response.setVgaPort(nodeDetail.getVgaPort());
        response.setVgaPort2(nodeDetail.getVgaPort2());
        response.setSignalType(nodeDetail.getSignalType());
        return response;
    }
}
