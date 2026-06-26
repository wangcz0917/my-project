package com.deskmedia.business.user.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_role_user")
public class RoleUser extends BaseEntity {

    /**
     * 角色编号
     */
    @TableField("role_id")
    private String roleId;

    /**
     * 用户编号
     */
    @TableField("user_id")
    private String userId;


}
