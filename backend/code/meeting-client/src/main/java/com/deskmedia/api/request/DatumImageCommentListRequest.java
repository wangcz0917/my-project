package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.Set;

@Data
public class DatumImageCommentListRequest extends BaseRequest{

    @RequestField(describe = "会议id")
    private String meetingId;
    @RequestField(describe = "用户id")
    private String userId;
    @RequestField(describe = "图片批注id")
    private Set<String> imageCommentIds;

}
