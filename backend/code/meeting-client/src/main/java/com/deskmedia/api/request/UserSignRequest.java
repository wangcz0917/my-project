package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserSignRequest extends BaseRequest{


    @RequestField(describe = "用户id")
    private String userId;
    @RequestField(describe = "会议id")
    private String meetingId;

    /**
     * 用户的手写签名格式为base64图片
     */
    private String signature;

}
