package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserLeaveRequest extends BaseRequest{

    /**
     * 用户id
     */
    @RequestField(describe = "用户id")
    private String userId;

    /**
     * 会议id
     */
    @RequestField(describe = "会议id")
    private String meetingId;

    /**
     * 终端id 从指定终端上离座
     */
    @RequestField(describe = "终端id")
    private String nodeId;
}
