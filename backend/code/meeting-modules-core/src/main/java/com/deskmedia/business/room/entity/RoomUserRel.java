package com.deskmedia.business.room.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_room_user_rel")
public class RoomUserRel extends BaseEntity {

    /**
     * 会议室编号
     */
    @TableField("room_no")
    private String roomNo;

    /**
     * 人员id
     */
    @TableField("user_id")
    private String userId;
}
