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
 * Created on 2023/4/18.
 * 安全扫描表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_scansafe")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttScanSafe extends BaseEntity {

    /**
     * 组名
     */
    @JSONField(name = "sName")
    @TableField("name")
    private String name;

    /**
     * 密码
     */
    @JSONField(name = "sPassword")
    @TableField("password")
    private String password;


    /**
     * WiFi可输入多个（逗号分隔）
     */
    @TableField("macs")
    private String macs;

    /**
     * 类型1蓝牙2wifi
     */
    @JSONField(name = "sType")
    @TableField("type")
    private Integer type;

    /**
     * 版本号
     */
    @TableField("device_version")
    private String deviceVersion;




}
