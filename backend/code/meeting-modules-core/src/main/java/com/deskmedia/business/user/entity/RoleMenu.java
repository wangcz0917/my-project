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
@TableName("tbl_role_menu")
public class RoleMenu extends BaseEntity {
    /**
     * 角色编号
     */
    @TableField("role_id")
    private String roleId;

    /**
     * 菜单编号
     */
    @TableField("menu_id")
    private String menuId;
}
