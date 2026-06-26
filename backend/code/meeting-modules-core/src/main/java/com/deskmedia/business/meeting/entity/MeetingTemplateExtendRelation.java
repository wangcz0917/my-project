package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

/**
 * 会议模板拓展信息关联
 * @author chenjc
 * @date 2024/1/15 11:05
 */
@Data
@FieldNameConstants
@TableName("tbl_meeting_template_extend_relation")
public class MeetingTemplateExtendRelation extends BaseEntity {

    @TableField("extend_field_group_id")
    private String extendFieldGroupId;

    @TableField("meeting_template_id")
    private String meetingTemplateId;

}
