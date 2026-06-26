package com.deskmedia.business.shout.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_shout_define")
public class ShoutDefine extends BaseEntity {

    @TableField("name")
    @JSONField(name = "dName")
    private String name;

    @TableField("type")
    @JSONField(name = "dType")
    private Integer type;

    @TableField("content")
    @JSONField(name = "dContent")
    private String content;

    @TableField("img")
    @JSONField(name = "dImg")
    private String img;

    @TableField("img_url")
    @JSONField(name = "imgUrl")
    private String imgUrl;

    @TableField("broadcast_name")
    @JSONField(name = "broadcastName")
    private String broadcastName;

    /**
     * 访问的ip地址
     */
    @TableField(exist = false)
    private String uploadUrl;





}
