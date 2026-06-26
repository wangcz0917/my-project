package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseTenantEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

/**
 * (TblMeetingMinutes)实体类
 *
 * @author chenjh
 * @since 2024-12-09 11:02:45
 */
@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_meeting_minutes")
public class MeetingMinutes  extends BaseTenantEntity {


    /**
     * 议题Id
     */
     @TableField("topic_id")
    private String topicId;
    /**
     * 会议id
     */
     @TableField("meeting_id")
    private String meetingId;
    /**
     * 用户id
     */
     @TableField("user_id")
    private String userId;
    /**
     * 用户id
     */
     @TableField("template_id")
    private String templateId;
    /**
     * 会议纪要内容
     */
     @TableField("minutes_content")
    private String minutesContent;

     @TableField("ext1")
    private String ext1;
     @TableField("ext2")
    private String ext2;
     @TableField("ext3")
    private String ext3;



    @TableField(exist = false)
    private String nickname;



}

