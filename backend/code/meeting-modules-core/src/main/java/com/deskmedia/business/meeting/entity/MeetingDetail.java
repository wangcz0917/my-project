package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.enumer.MeetingPackageStatusEnum;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_meeting_detail")
public class MeetingDetail extends BaseEntity {


    /**
     * 会议id
     */
    @TableField("meeting_id")
    private String meetingId;



    /**
     * 大屏欢迎词，用于预开始会议大屏显示的内容
     */
    @TableField("big_screen_welcome")
    private String bigScreenWelcome;


    /**
     * 鸿蒙设置
     */
    @TableField("hem_setting_flag")
    private String hemSettingFlag;


    /**
     * 投屏码
     */
    @TableField("projection_screen_code")
    private String projectionScreenCode;

    /**
     * 会议选择的设备id，多个设备以逗号分隔
     */
    @TableField("public_node_ids")
    private String publicNodeIds;

    /**
     * 钉钉会议预约id
     */
    @TableField("ding_book_id")
    private String dingBookId;

    /**
     * 会议打包状态
     * @see MeetingPackageStatusEnum
     */
    @TableField("package_status")
    private Integer packageStatus;

}
