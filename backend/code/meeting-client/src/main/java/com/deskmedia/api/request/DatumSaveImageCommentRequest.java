package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class DatumSaveImageCommentRequest extends BaseRequest{

    @RequestField(describe = "用户id")
    private String userId;
    @RequestField(describe = "会议资料id")
    private String meetingDatumId;
    private String imageBase64;

}
