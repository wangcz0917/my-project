package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class MeetingUpdateStatusRequest extends BaseRequest{

    /**
     * 需要开始的会议id
     */
    @RequestField(describe = "需要开始的会议id")
    private String meetingId;

    /**
     * 会议状态
     * @see com.deskmedia.enumer.MeetingStatus
     */
    @RequestField(describe = "会议状态")
    private Integer status;
}
