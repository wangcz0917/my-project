package com.deskmedia.api.request;


import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class NodeSameScreenRequest extends BaseRequest{


    /**
     * 会议id
     */
    @RequestField(describe = "会议id")
    private String meetingId;

    /**
     * 发送方终端id
     */
    @RequestField(describe = "发送方终端id")
    private String sendNodeId;

    /**
     * 指定接收同屏的终端id
     */
    @RequestField(describe = "指定接收同屏的终端id")
    private List<String> receiveNodeIds;

}
