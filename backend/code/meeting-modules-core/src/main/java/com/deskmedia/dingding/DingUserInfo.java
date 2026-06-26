package com.deskmedia.dingding;


import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class DingUserInfo {

    private String errcode;

    private String errmsg;


    private UserInfo result;

    @Data
    @Accessors(chain = true)
    public static class UserInfo {
        private String unionid;

        private String name;

        private String userid;
    }
}
