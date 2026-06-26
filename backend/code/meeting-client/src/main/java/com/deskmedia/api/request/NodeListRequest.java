package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class NodeListRequest extends BaseRequest{
    @RequestField(describe = "会议室编号")
    private String roomNo;
}
