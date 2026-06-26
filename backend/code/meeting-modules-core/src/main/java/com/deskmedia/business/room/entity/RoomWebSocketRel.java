package com.deskmedia.business.room.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_room_websocket_rel")
public class RoomWebSocketRel extends BaseEntity {

    /**
     * websocket配置id
     */
    @TableField("websocket_id")
    private String webSocketId;

    /**
     * 会议室id
     */
    @TableField("room_id")
    private String roomId;


}
