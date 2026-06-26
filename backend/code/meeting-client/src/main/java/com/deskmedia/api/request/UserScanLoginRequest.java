package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserScanLoginRequest extends BaseRequest{

    @RequestField(describe = "终端id")
    private String nodeId;
    @RequestField(describe = "用户id")
    private String userId;
}
