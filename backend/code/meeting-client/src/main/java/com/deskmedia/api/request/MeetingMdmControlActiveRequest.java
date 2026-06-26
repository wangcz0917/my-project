package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class MeetingMdmControlActiveRequest extends BaseRequest{

    @RequestField(describe = "会议id")
    private String meetingId;

    /**
     * 控制组id
     */
    @RequestField(describe = "控制组id")
    private String collectId;

    /**
     * 是否激活
     */
    @RequestField(describe = "是否激活")
    private Boolean active;
}
