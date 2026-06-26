package com.deskmedia.business.mqtt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


/**
 * Created on 2023/4/25.
 * 场景安全扫描表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_absituation_scansafe")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttABSituationScanSafe extends BaseEntity {

    /**
     * 场景id
     */
    @TableField("situation_id")
    private String situationId;

    /**
     * 安全扫描id
     */
    @TableField("scan_safe_id")
    private String scanSafeId;

    /**
     *
     */
    @TableField("sort")
    private Integer sort;

    @TableField(exist = false)
    private IMqttScanSafe imqttScanSafe;
}
