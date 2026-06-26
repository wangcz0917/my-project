package com.deskmedia.business.room.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_room_tcp_rel")
public class RoomTcpRel extends BaseEntity {

    /**
     * tcp配置id
     */
    @TableField("tcp_id")
    private String tcpId;

    /**
     * 会议室id
     */
    @TableField("room_id")
    private String roomId;

}
