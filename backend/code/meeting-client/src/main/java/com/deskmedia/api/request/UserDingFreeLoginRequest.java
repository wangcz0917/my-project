package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserDingFreeLoginRequest extends BaseRequest{

    /**
     * 租户id
     */
    @RequestField(describe = "租户id")
    private String tenantId;

    /**
     * 免登code
     */
    @RequestField(describe = "免登code")
    private String code;
}
