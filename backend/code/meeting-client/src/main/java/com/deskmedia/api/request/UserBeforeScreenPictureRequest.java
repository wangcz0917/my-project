package com.deskmedia.api.request;

import com.alibaba.fastjson.annotation.JSONField;
import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.lang.annotation.Native;

@Data
public class UserBeforeScreenPictureRequest extends BaseRequest{

    public static final String DEFAULT_IMAGE_TYPE = "BMP";

    /**
     * 前屏图片类型
     */
    @RequestField(describe = "前屏图片类型")
    private String imageType;

    /**
     * 终端mac地址
     */
    @RequestField(describe = "终端mac地址")
    private String nodeMac;
}
