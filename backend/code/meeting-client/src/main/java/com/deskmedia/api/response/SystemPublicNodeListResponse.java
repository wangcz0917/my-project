package com.deskmedia.api.response;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.business.node.entity.PublicNode;
import lombok.Data;

@Data
public class SystemPublicNodeListResponse {
    private String id;
    private String img;
    private String smallImg;
    private String nodeName;
    private Integer sort;

    public static SystemPublicNodeListResponse entityTo(PublicNode publicNode) {
        SystemPublicNodeListResponse response = new SystemPublicNodeListResponse();
        response.setId(publicNode.getPkid());
        response.setImg(publicNode.getImg());
        response.setSmallImg(publicNode.getSmallImg());
        response.setNodeName(publicNode.getNodeName());
        response.setSort(publicNode.getSort());
        return response;
    }

    public static void main(String[] args) {
        SystemPublicNodeListResponse systemPublicNodeListResponse = new SystemPublicNodeListResponse();
        systemPublicNodeListResponse.setId("1");
        systemPublicNodeListResponse.setImg("1");
        systemPublicNodeListResponse.setSmallImg("1");
        systemPublicNodeListResponse.setNodeName("1");
        systemPublicNodeListResponse.setSort(1);
        System.out.println(JSONObject.toJSONString(systemPublicNodeListResponse));
    }
}

