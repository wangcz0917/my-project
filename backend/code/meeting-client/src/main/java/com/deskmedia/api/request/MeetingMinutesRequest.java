package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class MeetingMinutesRequest extends BaseRequest{

    @RequestField(describe = "会议id")
    private String meetingId;

    /**
     * 会议纪要内容
     */
    @RequestField(describe = "会议纪要内容")
    private String minutesContent;
    /**
     * 会议纪要名称
     */
    @RequestField(describe = "会议纪要名称")
    private String minutesName;
    /**
     * 会议纪要内容
     */
    @RequestField(describe = "会议纪要内容")
    private String pkid;
    /**
     * 模板id
     */
    @RequestField(describe = "模板id")
    private String templateId;
}
