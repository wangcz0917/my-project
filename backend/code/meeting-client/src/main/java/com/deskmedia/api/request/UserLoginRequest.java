package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserLoginRequest extends BaseRequest{

    /**
     * 用户名密码登录-用户名
     */
    @RequestField(describe = "用户名")
    private String userCode;

    /**
     * 用户名密码登录-密码 MD5加密后的用户密码
     */
    @RequestField(describe = "密码")
    private String password;


    /**
     * ID卡登录-ID卡号
     */
    @RequestField(describe = "ID卡号")
    private String cardNumber;


    /**
     * 用户id登录-用户id
     */
    @RequestField(describe = "用户id")
    private String userId;
}
