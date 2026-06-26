package com.deskmedia.business.room.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_room_ap_rel")
public class RoomApRel extends BaseEntity {

    /**
     * 基站id
     */
    @TableField("ap_id")
    private String apId;

    /**
     * 会议室id
     */
    @TableField("room_id")
    private String roomId;

}
