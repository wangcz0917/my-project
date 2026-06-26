package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.user.entity.User;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_meeting_abstract")
public class MeetingAbstract extends BaseEntity {

    /**
     * 会议
     */
    @TableField("meeting_id")
    private String meetingId;

    /**
     * 会议摘要
     */
    @TableField("content")
    private String content;



}
