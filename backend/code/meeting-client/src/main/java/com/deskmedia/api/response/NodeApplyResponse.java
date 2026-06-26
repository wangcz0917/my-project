package com.deskmedia.api.response;

import com.deskmedia.business.node.entity.Node;
import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class NodeApplyResponse extends BaseResponse{


    /***
     * 终端ID号(PKID)
     */
    private String id;


    /***
     * 终端Mac地址(Mac)
     */
    private String mac;




    public static NodeApplyResponse entityTo(Node node){
        NodeApplyResponse response = new NodeApplyResponse();
        response.setId(node.getPkid());
        response.setMac(node.getMac());
        return response;
    }


}
