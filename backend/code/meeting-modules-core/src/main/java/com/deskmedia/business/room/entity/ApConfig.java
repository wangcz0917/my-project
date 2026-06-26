package com.deskmedia.business.room.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Date;

@Data
@FieldNameConstants
@TableName("tbl_ap_config")
public class ApConfig extends BaseEntity {
    /**
     * 基站ID
     */
    @TableField("router_id")
    private Integer routerId;

    /**
     * 基站IP
     */
    @TableField("router_ip")
    private String routerIp;

    /**
     * 基站状态
     */
    @TableField("state")
    private Integer state;

    /**
     * 墨水屏数量
     */
    @TableField("tag_quanty")
    private Integer tagQuanty;

    /**
     * 基站最后心跳时间
     */
    @TableField("last_heartbeat_time")
    private Date lastHeartbeatTime;

    /**
     * 基站频率
     */
    @TableField("freq")
    private String freq;

    /**
     * 软件版本号
     */
    @TableField("software_version")
    private String softwareVersion;

    /**
     * 硬件版本号
     */
    @TableField("hardware_version")
    private String hardwareVersion;



}
