package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserEditRequest extends BaseRequest{


    /**
     * 用户id
     */
    @RequestField(describe = "用户id")
    private String userId;
    /**
     * 用户输入的原密码
     */
    @RequestField(describe = "用户输入的原密码")
    private String oldPassword;
    /**
     * 用户输入的新密码，该参数不为空时必须验证原密码是否正确
     */
    @RequestField(describe = "用户输入的新密码")
    private String newPassword;
    /**
     * 用户上传的头像格式为base64图片
     */
    private String avatar;
    /**
     * 用户名称
     */
    @RequestField(describe = "用户名称")
    private String userName;
    /**
     * 用户昵称
     */
    @RequestField(describe = "用户昵称")
    private String nickname;
    /**
     * 手机号
     */
    @RequestField(describe = "手机号")
    private String phone;
    /**
     * 邮箱
     */
    @RequestField(describe = "邮箱")
    private String email;

    /**
     * 短信验证码
     */
    @RequestField(describe = "短信验证码")
    private String smsVerifyCode;

    /**
     * 邮箱验证码
     */
    @RequestField(describe = "邮箱验证码")
    private String emailVerifyCode;

    /**
     * 用户语言
     */
    @RequestField(describe = "用户语言")
    private Integer userLanguage;
}
