package com.deskmedia.business.mqtt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


/**
 * Created on 2023/4/19.
 * 安全扫描分组关联表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_scansafe_group_rel")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttScanSafeGroupRel extends BaseEntity {

    /**
     * 分组id
     */
    @TableField("group_id")
    private String groupId;

    /**
     *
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
