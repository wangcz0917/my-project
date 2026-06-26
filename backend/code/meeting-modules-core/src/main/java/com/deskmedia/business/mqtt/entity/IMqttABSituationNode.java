package com.deskmedia.business.mqtt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


/**
 * Created on 2023/4/12.
 * 场景终端表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_absituation_node")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttABSituationNode extends BaseEntity {

    /**
     * 场景id
     */
    @TableField("situation_id")
    private String situationId;

    /**
     *
     */
    @TableField("node_id")
    private String nodeId;

    /**
     *
     */
    @TableField("sort")
    private Integer sort;


    @TableField(exist = false)
    private String tempName;
}
