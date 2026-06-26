package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.Set;

@Data
public class VoteListRequest extends BaseRequest{
    @RequestField(describe = "会议id")
    private String meetingId;
    @RequestField(describe = "议题id")
    private Set<String> topicIds;
    @RequestField(describe = "用户id")
    private String userId;
}
