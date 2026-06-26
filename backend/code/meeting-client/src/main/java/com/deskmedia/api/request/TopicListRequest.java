package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class TopicListRequest extends BaseRequest{

    @RequestField(describe = "会议id")
    private String meetingId;

    /**
     * 用户id 该参数为空则获取所有议题，否则获取该用户参与的议题
     */
    @RequestField(describe = "用户id")
    private String userId;
}
