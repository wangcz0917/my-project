package com.deskmedia.api.request;

import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserFaceDiscernRequest extends BaseRequest{

    /**+
     * 客户端捕捉的人脸照片 base64格式
     */
    private String faceImage;

}
