package com.deskmedia.business.notice.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.user.entity.User;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;

@Data
@FieldNameConstants
@TableName("tbl_notice")
public class Notice extends BaseEntity {


    /**
     * 所属会议：可为空 = 针对所有的会议
     */
    @TableField("meeting_id")
    private String meetingId;

    /**
     * 所属会议：可为空 = 针对所有的会议
     */
    @TableField("topic_id")
    private String topicId;

    /**
     * 通知标题
     */
    @JSONField(name = "nTitle")
    @TableField("title")
    private String title;

    /**
     * 通知状态：未发送=0,已发送=1,已作废=2
     */
    @JSONField(name = "nStatus")
    @TableField("status")
    private Integer status;

    /**
     * 通知接受人员类型：全体会议人员=1,自选参会人员=2,侯会室=3,茶水间=4
     */
    @TableField("receiver_type")
    private Integer receiverType;

    /**
     * 通知内容
     */
    @JSONField(name = "nContent")
    @TableField("content")
    private String content;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;


    /**
     * 通知类型 0：会议通知，1：预约待审核，2：预约通过，3：预约拒绝
     */
    @TableField("type")
    private Integer type;

    /**
     * 扩展1
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 扩展2
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 扩展3
     */
    @TableField("ext3")
    private String ext3;



    @TableField(exist = false)
    private Boolean isRead;


    @TableField(exist = false)
    private Meeting meeting;


    //通知接收人
    @TableField(exist = false)
    private List<User> noticeReceiveUsers = new ArrayList<>();
    //通知接收信息
    @TableField(exist = false)
    private List<NoticeSendee> noticeSendees = new ArrayList<>();

}
