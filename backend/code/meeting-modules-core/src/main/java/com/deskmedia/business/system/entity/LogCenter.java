package com.deskmedia.business.system.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseTenantEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_log_center")
public class LogCenter extends BaseTenantEntity {

    /**
     * 日志事件
     */
    @TableField("log_event_id")
    private Integer logEvent;


    /**
     * 日志等级：1信息 2 警告 3报错 4致使错误 5调试
     */
    @TableField("log_level")
    private Integer logLevel;

    /**
     * 日志简介
     */
    @TableField("log_title")
    private String logTitle;

    /**
     * 日志描述
     */
    @TableField("log_memo")
    private String logMemo;

    /**
     * 日志数据（可选)
     */
    @TableField("log_data")
    private String logData;

    /**
     * 操作用户
     */
    @TableField("operate_user_id")
    @JSONField(name = "optUser")
    private String operateUserId;

    /**
     * 操作终端IP
     */
    @TableField("host_ip")
    private String hostIp;

    /**
     * 来源系统
     */
    @TableField("system_id")
    @JSONField(name = "sysId")
    private String systemId;

    /**
     * 来源模块
     */
    @TableField("source_module")
    private String sourceModule;



    /**
     * 操作用户集团编码
     */
    @TableField("serial_number")
    private String serialNumber;

    /**
     * 是否备份标识
     */
    @TableField("backup_flag")
    private Boolean backupFlag;

    @TableField(exist = false)
    private String eventName;

    @TableField(exist = false)
    private String moudlerName;

    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private byte[] LogDataBytes;


}
