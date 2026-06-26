package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors
public class UserAttendTopicsRequest extends BaseRequest{

    @RequestField(describe = "会议id")
    private String meetingId;
    @RequestField(describe = "用户id")
    private String userId;
}
