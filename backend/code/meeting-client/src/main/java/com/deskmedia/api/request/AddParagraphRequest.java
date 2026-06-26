package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class AddParagraphRequest extends BaseRequest{
    
    @RequestField(describe = "会议id")
    private String meetingId;
    @RequestField(describe = "段落id")
    private String preParagraphId;
    @RequestField(describe = "用户id")
    private String userId;
    @RequestField(describe = "内容")
    private String text;


}
