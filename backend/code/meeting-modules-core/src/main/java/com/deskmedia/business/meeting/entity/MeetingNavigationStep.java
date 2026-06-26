package com.deskmedia.business.meeting.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


/**
 * 会议步骤表
 */
@Data
@FieldNameConstants
@TableName("tbl_meeting_navigation_step")
public class MeetingNavigationStep extends BaseEntity {

    @JSONField(name = "meetingID")
    @TableField("meeting_id")
    private String meetingId;

    @TableField("navigation_setting_id")
    @JSONField(name = "navSettID")
    private String navigationSettingId;

    /**
     * 临时变量 (向导项编号)
     */
    @TableField(exist = false)
    private String navigationItemId;

}
