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
@TableName("tbl_operation_log")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OperationLog extends BaseEntity implements Serializable, DatabaseAfterTransactionEvent.Mark{
    private static final long serialVersionUID = 1L;

    @TableField("user_id")
    private String userId;

    @TableField("username")
    private String username;

    @TableField("operation_time")
    private Date operationTime;

    @TableField("operation_type")
    private String operationType;

    @TableField("operation_module")
    private String operationModule;

    @TableField("operation_content")
    private String operationContent;

    @TableField("operation_result")
    private Integer operationResult;

    @TableField("ip_address")
    private String ipAddress;

    @TableField("mac_address")
    private String macAddress;

    @TableField("request_method")
    private String requestMethod;

    @TableField("request_params")
    private String requestParams;

    @TableField("is_backed_up")
    private Integer isBackedUp;
}
