package com.deskmedia.business.meeting.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_meeting_layout_template")
public class MeetingLayoutTemp extends BaseEntity {

    @JSONField(name = "tempId")
    @TableField("template_id")
    private String templateId;

    @TableField("meeting_id")
    private String meetingId;


    public MeetingLayoutTemp() {
    }

    public MeetingLayoutTemp(String templateId, String meetingId) {
        this.templateId = templateId;
        this.meetingId = meetingId;
    }

}
