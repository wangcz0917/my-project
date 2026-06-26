package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class ShoutCancelRequest extends BaseRequest{

    @RequestField(describe = "呼叫服务id")
    private String shoutServerId;
}
