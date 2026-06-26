package com.deskmedia.business.user.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;


@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_user_face_discern")
public class UserFaceDiscern extends BaseEntity implements Comparable<UserFaceDiscern> {

    /**
     * 人脸缓存key
     */
    public static final String CACHE_MAP_KEY = "user_face_map";

    /**
     * 默认人脸照片保存后缀
     */
    public static final String DEFAULT_FACE_IMG_SUFFIX = "jpg";


    /***
     * 用户的识别照片最大数量
     */
    public static final int FACE_DISCERN_MAX = 1;


    /**
     * 用户ID
     */
    @TableField("user_id")
    private String userId;

    /**
     * 照片
     */
    @TableField("img_path")
    private String imgPath;

    /**
     * 人脸识别token
     */
    @TableField("face_token")
    private String faceToken;

    /**
     * 状态
     *
     * @see com.deskmedia.enumer.UserFaceDiscernStatus
     */
    @TableField("status")
    private Integer status;


    /**
     * 临时属性-人脸识别照的绝对路径
     */
    @TableField(exist = false)
    private String absoluteImgPath;

    /**
     * 临时属性-用户通过人脸识别登陆时，当前人脸与用户的相似度
     */
    @TableField(exist = false)
    private BigDecimal comparablePassRate;

    @Override
    public int compareTo(@NotNull UserFaceDiscern o) {
        return this.comparablePassRate.compareTo(o.comparablePassRate);
    }

}
