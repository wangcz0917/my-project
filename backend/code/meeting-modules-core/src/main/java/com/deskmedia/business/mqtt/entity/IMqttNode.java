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
 * mqtt连接表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_node")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttNode extends BaseEntity {

    /**
     * 终端连接id
     */
    @TableField("client_id")
    private String clientId;

    /**
     * 状态
     */
    @JSONField(name = "nStatus")
    @TableField("status")
    private Integer status;

}
