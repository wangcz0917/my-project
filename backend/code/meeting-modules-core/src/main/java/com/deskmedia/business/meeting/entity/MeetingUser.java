package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.user.entity.User;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_meeting_user")
public class MeetingUser extends BaseEntity {

    /**
     * 会议
     */
    @TableField("meeting_id")
    private String meetingId;

    /**
     * 会议人员
     */
    @TableField("user_id")
    private String userId;

    /**
     * 参会人员类型：来源角色PKID
     */
    @TableField("participants_type")
    private String participantsType;


    @TableField(exist = false)
    private User user;

    public MeetingUser() {
    }

    public MeetingUser(String meetingId, String userId) {
        this.meetingId = meetingId;
        this.userId = userId;
    }

}
