package com.deskmedia.vo;

import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.entity.NodeDetail;
import lombok.Data;

@Data
public class NodeVO {

    private String nodeId;
    private String nodeNo;

    private String eqNo;
    private String nodeIp;
    private String mac;
    private Integer nodeType;
    private Integer nodeStatus;
    private Integer systemType;
    private String mikeNo;
    private NodeDetailInfo nodeDetailInfo;


    @Data
    public static class NodeDetailInfo {
        private Integer signalType;
        private String live;
        private Integer vgaPort1;
        private Integer vgaPort2;
        private Integer nodePort;
    }

    public static NodeVO entityTo(Node node) {

        NodeVO nodeVO = new NodeVO();
        nodeVO.setNodeId(node.getPkid());
        nodeVO.setEqNo(node.getDeviceNo());
        nodeVO.setNodeIp(node.getNodeIp());
        nodeVO.setNodeNo(node.getNodeNo());
        nodeVO.setNodeStatus(node.getNodeStatus());
        nodeVO.setNodeType(node.getNodeType());
        nodeVO.setMac(node.getMac());
        nodeVO.setMikeNo(node.getMikeNo());
        nodeVO.setSystemType(node.getSystemType());
        return nodeVO;
    }

    public static NodeDetailInfo entityTo(NodeDetail nodeDetail) {

        NodeDetailInfo nodeDetailInfo = new NodeDetailInfo();
        nodeDetailInfo.setSignalType(nodeDetail.getSignalType());
        nodeDetailInfo.setLive(nodeDetail.getLive());
        nodeDetailInfo.setVgaPort1(nodeDetail.getVgaPort());
        nodeDetailInfo.setVgaPort2(nodeDetail.getVgaPort2());
        nodeDetailInfo.setNodePort(nodeDetail.getNodePort());
        return nodeDetailInfo;
    }
}