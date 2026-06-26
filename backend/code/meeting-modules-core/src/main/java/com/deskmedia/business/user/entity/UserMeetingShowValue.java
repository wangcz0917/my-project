package com.deskmedia.business.user.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_user_meeting_show_value")
public class UserMeetingShowValue extends BaseEntity {

    /**
     * 参会人员
     */
    @TableField("meeting_user_id")
    private String meetingUserId;

    /**
     * 会议
     */
    @TableField("meeting_id")
    private String meetingId;

    /**
     * 布局模板
     */
    @JSONField(name = "tempId")
    @TableField("template_id")
    private String templateId;

    /**
     * 布局明细
     */
    @JSONField(name = "tempDetailId")
    @TableField("template_detail_id")
    private String templateDetailId;

    /**
     * 参数值
     */
    @JSONField(name = "sValue")
    @TableField("value")
    private String value;

}
