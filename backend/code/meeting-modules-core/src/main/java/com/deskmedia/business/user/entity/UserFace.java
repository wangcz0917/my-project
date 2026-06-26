package com.deskmedia.business.user.entity;

import lombok.Data;
import lombok.experimental.FieldNameConstants;

@Data
@FieldNameConstants
public class UserFace {

    /**
     * 用户id
     */
    private String pkid;

    /**
     * 人脸特征值
     */
    private String faceCodeLux;

}
