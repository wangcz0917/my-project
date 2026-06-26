package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class MeetingMdmControlListRequest extends BaseRequest{

    @RequestField(describe = "会议id")
    private String meetingId;

}
