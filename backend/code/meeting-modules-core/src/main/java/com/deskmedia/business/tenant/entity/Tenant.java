package com.deskmedia.business.tenant.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


/**
 * 租户机构表
 */
@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_tenant")
public class Tenant extends BaseEntity {

    /**
     * 默认租户id
     */
    public static final String DEFAULT_TENANT_ID = "00000000000000000000000000000001";


    /**
     * 租户名称
     */
    @TableField("name")
    private String name;


    /**
     * 租户终端信息
     */
    @TableField(exist = false)
    private TenantNode tenantNode;

    public Tenant() {
    }

    public Tenant(String pkid) {
        this.pkid = pkid;
    }
}