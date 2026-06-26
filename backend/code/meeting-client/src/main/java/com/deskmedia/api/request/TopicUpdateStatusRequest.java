package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class TopicUpdateStatusRequest extends BaseRequest{

    /**
     * 需要开始的议题id
     */
    @RequestField(describe = "议题id")
    private String topicId;

    /**
     * 议题状态
     * @see com.deskmedia.enumer.MeetingTopicStatus
     */
    @RequestField(describe = "议题状态")
    private Integer status;
}
