package com.deskmedia.business.user.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


/**
 * 角色会议室表
 */
@Data
@FieldNameConstants
@TableName("tbl_role_room_rel")
public class RoleRoomRel extends BaseEntity {

    /**
     * 角色id
     */
    @TableField("role_id")
    private String roleId;

    /**
     * 角色查看的会议室id
     */
    @TableField("room_ids")
    private String roomIds;

    /**
     * 用户id
     */
    @TableField("user_id")
    private String userId;


}
