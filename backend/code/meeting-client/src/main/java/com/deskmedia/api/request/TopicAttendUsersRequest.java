package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors
public class TopicAttendUsersRequest extends BaseRequest{

    @RequestField(describe = "议题id")
    private String topicId;
}
