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
 * 文件表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_file")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttFile extends BaseEntity {

    /**
     *
     */
    @TableField("situation_id")
    private String situationId;

    /**
     * 名称
     */
    @JSONField(name = "fName")
    @TableField("name")
    private String name;

    /**
     * 文件路径
     */
    @TableField("file_path")
    private String filePath;

    /**
     *
     */
    @TableField("file_size")
    private Long fileSize;



}
