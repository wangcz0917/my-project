package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseTenantEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

/**
 * (TblMeetingMinutesTemplate)实体类
 *
 * @author chenjh
 * @since 2024-12-09 11:02:56
 */
@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_meeting_minutes_template")
public class MeetingMinutesTemplate  extends BaseTenantEntity {

    /**
         * 模板内容
         */
    @TableField("template_content")
    private String templateContent;
    /**
         * 模板名称
         */
    @TableField("template_name")
    private String templateName;
    /**
         * 模板缩略图
         */
    @TableField("template_img")
    private String templateImg;
    /**
         * 是否默认
         */
    @TableField("is_default")
    private Boolean isDefault;

    @TableField("ext1")
    private String ext1;
    @TableField("ext2")
    private String ext2;
    @TableField("ext3")
    private String ext3;



}

