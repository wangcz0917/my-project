package com.deskmedia.business.mqtt.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


/**
 * Created on 2023/3/23.
 * 消息表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_message")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttMessage extends BaseEntity {


    /**
     * 标题
     */
    @JSONField(name = "mTitle")
    @TableField("title")
    private String title;

    /**
     * 内容
     */
    @JSONField(name = "mContent")
    @TableField("content")
    private String content;



    /**
     * 消息所属场景id
     */
    @TableField("situation_id")
    private String situationId;

    /**
     * 消息所属会议室
     */
    @TableField("room_no")
    private String roomNo;

    /**
     * 消息所属人员分组
     */
    @TableField("user_group_id")
    private String userGroupId;

    /**
     * 类型
     */
    @JSONField(name = "mType")
    @TableField("type")
    private Integer type;

    @TableField(exist = false)
    private Boolean messageIsRead;
}
