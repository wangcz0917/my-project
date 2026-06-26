package com.deskmedia.business.room.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;



/**
 * 会议室会议
 * @author yhb
 * @date 2019/5/6
 */
@Data
@Accessors(chain = true)
@FieldNameConstants
@TableName("tbl_room_meeting")
public class RoomMeeting extends BaseEntity {

    /**
     * 会议室编号
     */
    @TableField("room_no")
    private String roomNo;

    /**
     * 会议Id号
     */
    @TableField("meeting_id")
    @JSONField(name = "meetingID")
    private String meetingId;


    /**
     * 是否主会议室
     */
    @TableField("is_primary")
    private Boolean isPrimary;


    public RoomMeeting() {
    }

    public RoomMeeting(String roomNo, String meetingId) {
        this.roomNo = roomNo;
        this.meetingId = meetingId;
    }
}
