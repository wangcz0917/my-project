package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class NoticeReadAllRequest extends BaseRequest{

    @RequestField(describe = "用户id")
    private String userId;

    /**
     * 会议id为0表示全部会议下的通知
     */
    @RequestField(describe = "会议id")
    private String meetingId;
}
