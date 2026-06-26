package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class UpdateAndRegisterRequest extends BaseRequest{

    /**
     * 用户名
     */
    @RequestField(describe = "用户名")
    private String userName;

    @RequestField(describe = "用户id")
    private String userId;

    /**
     * 句子唯一值
     */
    @RequestField(describe = "句子唯一值")
    private String[] sentencesMarks;

    @RequestField(describe = "段落id")
    private String paragraphId;

    /*是否注册声纹*/
    @RequestField(describe = "是否注册声纹")
    private boolean isRegister;


}
