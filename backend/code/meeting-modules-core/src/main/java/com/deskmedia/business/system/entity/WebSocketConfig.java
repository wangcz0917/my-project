package com.deskmedia.business.system.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_websocket_config")
public class WebSocketConfig extends BaseEntity {

    /**
     * 名称
     */
    @JSONField(name = "wName")
    @TableField("websocket_name")
    private String websocketName;

    /**
     * 编号
     */
    @JSONField(name = "wNo")
    @TableField("websocket_no")
    private String websocketNo;

    /**
     * 用途：业务通=1,其他=4
     */
    @JSONField(name = "wUse")
    @TableField("websocket_use")
    private Integer websocketUse;

    /**
     * 服务端地址
     */
    @JSONField(name = "wAddress")
    @TableField("address")
    private String address;


    /**
     * 内部ip地址
     */
    @TableField("internal_address")
    private String internalAddress;

    /**
     * 编码格式：DEFAULT=0,HEX=1,UTF8=2,GB2312=3,GBK=4
     */
    @JSONField(name = "wEncoding")
    @TableField("encoding")
    private Integer encoding;

    /**
     * 是否开启内部ip地址
     */
    @TableField("is_open_internal_address")
    private Integer isOpenInternalAddress;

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
     * https地址
     */
    @TableField("https_address")
    private String httpsAddress;

    /**
     * 是否开启https地址
     */
    @TableField("is_open_https_address")
    private Integer isOpenHttpsAddress;

    /**
     * 扩展1
     */
    @TableField("ext1")
    private String ext1;


}
