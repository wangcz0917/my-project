package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class NodeApplyRequest extends BaseRequest{

    /**
     * 终端Mac地址
     */
    @RequestField(describe = "终端Mac地址")
    private String nodeMac;

    /**+
     * 终端类型
     * @see com.deskmedia.enumer.NodeTypeEnum
     */
    @RequestField(describe = "终端类型")
    private Integer nodeType;

    /**+
     * 终端系统类型
     * @see com.deskmedia.enumer.NodeSystemEnum
     */
    @RequestField(describe = "终端系统类型")
    private Integer nodeSystemType;

    /**
     * 终端IP地址
     */
    @RequestField(describe = "终端IP地址")
    private String nodeIp;


    /**
     * 会议室编号 如果升降机会议室编号并且升降机已在租户下授权，则直接将升降机关联到会议室下
     */
    @RequestField(describe = "会议室编号")
    private String roomNo;


}
