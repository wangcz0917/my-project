package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserCardLoginRequest extends BaseRequest{
    @RequestField(describe = "卡号")
    private String cardNumber;
}
