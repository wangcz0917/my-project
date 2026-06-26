package com.deskmedia.business.system.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_serial_port_config")
public class SerialPortConfig extends BaseEntity {


    /**
     * 名称
     */
    @JSONField(name = "sName")
    @TableField("name")
    private String name;

    /**
     * 编号
     */
    @JSONField(name = "sNo")
    @TableField("no")
    private String no;

    /**
     * 串口类型：RS485=1,RS232=2
     */
    @JSONField(name = "spType")
    @TableField("type")
    private Integer type;

    /**
     * 用途：升降控制=1,矩阵=2中控=3,其他=4
     */
    @JSONField(name = "sUse")
    @TableField("uses")
    private Integer uses;

    /**
     * 串口号
     */
    @JSONField(name = "spCode")
    @TableField("port")
    private String port;



    /**
     * 波特率 - NEW
     */
    @TableField("baud_rate")
    private Integer baudRate;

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
    @JSONField(name = "sCustom")
    @TableField("custom")
    private String custom;


    /**
     * 扩展1
     */
    @TableField("ext1")
    private String ext1;

}
