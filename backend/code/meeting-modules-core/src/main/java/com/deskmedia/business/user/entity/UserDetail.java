package com.deskmedia.business.user.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_user_detail")
public class UserDetail extends BaseEntity {


    /**
     * 用户id
     */
    @TableField("user_id")
    private String userId;


    /**
     * 钉钉userId
     */
    @TableField("ding_user_id")
    private String dingUserId;


    /**
     * 微信用户id
     */
    @TableField("wechat_user_id")
    private String wechatUserId;


    /**
     * 微信公众号OpenId
     */
    @TableField("wechat_public_open_id")
    private String wechatPublicOpenId;


    /**
     * 微信小程序OpenId
     */
    @TableField("wechat_mini_open_id")
    private String wechatMiniOpenId;


    /**
     * 微信开放平台UnionId
     */
    @TableField("wechat_union_id")
    private String wechatUnionId;


    /**
     * 企业微信用户id
     */
    @TableField("wecom_user_id")
    private String wecomUserId;


    /**
     * 离线登录按键设备扫描地址
     */
    @TableField("mac_check_click")
    private String macCheckClick;

    /**
     * 离线登录USB设备扫描地址
     */
    @TableField("mac_check_usb")
    private String macCheckUsb;

    /**
     * 用户语言
     * @see com.deskmedia.enumer.UserLanguageEnum
     */
    @TableField("user_language")
    private Integer userLanguage;



}
