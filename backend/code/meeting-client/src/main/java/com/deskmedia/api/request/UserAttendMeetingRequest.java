package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserAttendMeetingRequest extends BaseRequest{


    @RequestField(describe = "用户id")
    private String userId;
    @RequestField(describe = "会议id")
    private String meetingId;
    @RequestField(describe = "角色id")
    private String roleId;


}
