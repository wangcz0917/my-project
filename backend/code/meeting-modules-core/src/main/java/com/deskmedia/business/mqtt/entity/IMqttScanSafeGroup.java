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
 * Created on 2023/4/19.
 * 安全扫描分组表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_scansafe_group")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttScanSafeGroup extends BaseEntity {

    /**
     * 组名
     */
    @JSONField(name = "sName")
    @TableField("name")
    private String name;



    @TableField(exist = false)
    private IMqttScanSafe imqttScanSafe;


    @TableField(exist = false)
    private String wifiNames;


    @TableField(exist = false)
    private String bluetoothNames;
}
