package com.deskmedia.api.response;

import com.deskmedia.business.node.entity.Node;
import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Set;

@Data
@Accessors(chain = true)
public class NodeAuthResponse extends BaseResponse{


    /***
     * 终端ID号
     */
    private String id;

    /***
     * 所属租户id
     */
    private String tenantId;

    /***
     * 终端Mac地址
     */
    private String mac;

    /***
     * 终端类型，枚举值【终端类型】
     */
    private Integer nodeType;

    /***
     * 授权该终端的会议室编号，多个用逗号隔开
     */
    private Set<String> roomNos;

    public static NodeAuthResponse entityTo(Node node){
        NodeAuthResponse response = new NodeAuthResponse();
        response.setId(node.getPkid());
        response.setNodeType(node.getNodeType());
        response.setMac(node.getMac());
        return response;
    }


}
