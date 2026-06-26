package com.deskmedia.business.meeting.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_meeting_datum_access_limit")
public class MeetingDatumUserAccessLimit extends BaseEntity {

    @TableField("meeting_datum_id")
    private String meetingDatumId;

    @TableField("user_id")
    private String userId;

    @TableField("allow_operate")
    @JSONField(name = "allowOpt")
    private Integer allowOperate;



}
