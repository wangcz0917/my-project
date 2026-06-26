package com.deskmedia.business.auditlog.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;
import java.util.Date;

@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_login_log")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginLog extends BaseEntity implements Serializable, DatabaseAfterTransactionEvent.Mark {
    private static final long serialVersionUID = 1L;

    @TableField("user_id")
    private String userId;

    @TableField("username")
    private String username;

    @TableField("login_time")
    private Date loginTime;

    @TableField("ip_address")
    private String ipAddress;

    @TableField("mac_address")
    private String macAddress;

    @TableField("login_result")
    private Integer loginResult;

    @TableField("fail_reason")
    private String failReason;

    @TableField("user_agent")
    private String userAgent;

    @TableField("device_info")
    private String deviceInfo;
}
