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
 * 消息阅读表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_message_read")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttMessageRead extends BaseEntity {

    /**
     *
     */
    @TableField("mqtt_message_id")
    @JSONField(name = "mqttMessageID")
    private String mqttMessageId;

    /**
     *
     */
    @TableField("receiver_mac")
    private String receiverMac;

    /**
     *
     */
    @TableField("is_read")
    private Boolean isRead;

    //消息接收者的别称
    @TableField(exist = false)
    private String receiverTempName;

    //消息接收者的别称
    @TableField(exist = false)
    private String receiverUserName;
}
