package com.deskmedia.business.user.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseTenantEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.List;

@Data
@FieldNameConstants
@TableName("tbl_role")
public class Role extends BaseEntity {



    /**
     * 默认角色id
     */
    public static final String DEFAULT_ROLE_ID = "00000000000000000000000000000001";

    /**
     * 租户id
     */
    @TableField("tenant_id")
    private String tenantId;

    /**
     * 外部系统key
     */
    @TableField("external_key")
    private String externalKey;

    /**
     * 角色名称
     */
    @JSONField(name = "rName")
    @TableField("name")
    private String name;

    /**
     * 角色唯一标识
     */
    @TableField("code")
    private String code;

    /**
     * 角色来源1:内置，2:自定义, 内置角色即初始角色，不允许修改角色标识，
     */
    @TableField("source")
    private Integer source;

    /**
     * 角色类型：后台角色=1,前端角色=2
     */
    @JSONField(name = "rType")
    @TableField("type")
    private Integer type;

    /**
     * 默认角色
     */
    @TableField("is_default")
    private Boolean isDefault;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 注释
     */
    @TableField("remark")
    private String remark;

    /**
     * 扩展
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 扩展
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 角色权限关联列表
     */
    @TableField(exist = false)
    List<RoleMenu> roleMenuList;

}
