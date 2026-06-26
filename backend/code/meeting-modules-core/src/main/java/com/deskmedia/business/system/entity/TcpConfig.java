package com.deskmedia.business.system.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_tcp_config")
public class TcpConfig extends BaseEntity {


    /**
     * 名称
     */
    @JSONField(name = "tName")
    @TableField("name")
    private String name;

    /**
     * 编号
     */
    @JSONField(name = "tNo")
    @TableField("no")
    private String no;


    /**
     * 用途：升降控制=1,调度服务=2中控=3,其他=4
     */
    @JSONField(name = "tUse")
    @TableField("uses")
    private Integer uses;

    /**
     * 对象 - NEW：Client=1,Server=2,其他=3
     */
    @JSONField(name = "TType")
    @TableField("type")
    private Integer type;

    /**
     * IP地址
     */
    @JSONField(name = "tip")
    @TableField("ip")
    private String ip;


    /**
     * 端口号
     */
    @JSONField(name = "tPort")
    @TableField("port")
    private Integer port;

    /**
     * 编码格式：DEFAULT=0,HEX=1,UTF8=2,GB2312=3,GBK=4
     */
    @JSONField(name = "wEncoding")
    @TableField("encoding")
    private Integer encoding;

    /**
     * 是否默认
     */
    @TableField("is_default")
    private Integer isDefault;

    /**
     * 是否启用
     */
    @TableField("is_enable")
    private Integer isEnable;

    /**
     * 自定义
     */
    @JSONField(name = "tCustom")
    @TableField("custom")
    private String custom;

    /**
     * 配置中的项数据，用于储存字符串数据
     */
    @TableField("config_data")
    private String configData;

    /**
     * 扩展1
     */
    @TableField("ext1")
    private String ext1;






}
