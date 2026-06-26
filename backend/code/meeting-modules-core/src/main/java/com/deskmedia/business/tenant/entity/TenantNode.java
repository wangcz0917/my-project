package com.deskmedia.business.tenant.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.node.entity.Node;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.Tolerate;


/**
 * 租户机构表终端表
 */
@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_tenant_node")
@Builder
public class TenantNode extends BaseEntity {

    /**
     * 租户ID
     */
    @TableField("tenant_id")
    private String tenantId;

    /**
     * 终端ID
     */
    @TableField("node_id")
    private String nodeId;

    /**
     * 终端许可状态
     */
    @TableField("permit_status")
    private Boolean permitStatus;

    /**+
     * 终端信息
     */
    @TableField(exist = false)
    private Node node;

    @Tolerate
    public TenantNode() {
    }
}
