package com.deskmedia.business.meeting.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseTenantEntity;
import com.deskmedia.business.navigation.entity.NavigationSetting;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.List;


@Data
@FieldNameConstants
@TableName("tbl_meeting_template")
public class MeetingTemplate extends BaseTenantEntity {


    /**
     * 模板名称
     */
    @JSONField(name = "mName")
    @TableField("name")
    private String name;


    /**
     * 关联会议
     */
    @TableField("rel_meeting_id")
    private String relMeetingId;

    /**
     * 图标
     */
    @TableField("icon_path")
    private String iconPath;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;


    /**
     * 是否默认
     */
    @TableField("is_default")
    private Boolean isDefault;


    @TableField(exist = false)
    private Meeting meeting;

    /**
     * 访问的ip地址
     */
    @TableField(exist = false)
    private String uploadUrl;


    @TableField(exist = false)
    private Boolean isApprovalUsers;

    /**
     * 使用的会议向导
     */
    @TableField(exist = false)
    private String meetingNavigationId;

    /**
     * 向导配置
     */
    @TableField(exist = false)
    private List<NavigationSetting> navigationSettings;
}
