package com.deskmedia.business.room.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_room_serial_port_rel")
public class RoomSerialPortRel extends BaseEntity {

    /**
     * 串口配置id
     */
    @JSONField(name = "spid")
    @TableField("serial_port_id")
    private String serialPortId;

    /**
     * room_id
     */
    @TableField("room_id")
    private String roomId;


}
