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
 * 应用表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_app")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttApp extends BaseEntity {



    /**
     * 名称
     */
    @JSONField(name = "aName")
    @TableField("name")
    private String name;

    /**
     * 详情
     */
    @JSONField(name = "xq")
    @TableField("detail")
    private String detail;

    /**
     * 图标路径
     */
    @TableField("icon_path")
    private String iconPath;

    /**
     * 包名
     */
    @TableField("package_name")
    private String packageName;

    /**
     * 链接
     */
    @JSONField(name = "aPath")
    @TableField("path")
    private String path;



    /**
     * 类型：1:普通应用；2:必装应用；3:选装应用
     */
    @JSONField(name = "aType")
    @TableField("type")
    private Integer type;

    /**
     * 快速启动：0否1是
     */
    @TableField("fast_run")
    private Integer fastRun;

    /**
     *
     */
    @TableField("file_size")
    private Long fileSize;

    /**
     * 版本名
     */
    @TableField("version_name")
    private String versionName;

    /**
     * 版本号
     */
    @TableField("version_code")
    private String versionCode;




}
