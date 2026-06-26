package com.deskmedia.business.user.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_role_permiss_rel")
public class RolePermissRel extends BaseEntity {

    /**
     * 角色ID号
     */
    @TableField("role_id")
    private String roleId;

    /**
     * 权限ID号
     */
    @TableField("permiss_id")
    private String permissId;

    /**
     * 权限信息
     */
    @TableField(exist = false)
    private Permission permission;

}
