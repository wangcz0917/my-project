package com.deskmedia.business.tasktopic.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.List;

/**
 * @Description 任务议题对象
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Data
@FieldNameConstants
@TableName("tbl_task_topic")
public class TaskTopic extends BaseEntity{

    /**
     * 任务议题名称
     */
    @TableField("topic_name")
    private String topicName;

    /**
     * 任务议题内容
     */
    @TableField("topic_content")
    private String topicContent;

    /**
     * 议题所属会议类型
     */
    @TableField("meeting_type")
    private Integer meetingType;

    /**
     * 任务议题状态
     */
    @TableField("status")
    private Integer status;

    /**
     * 发起的用户id
     */
    @TableField("originator_user_id")
    private String originatorUserId;

    /**
     * 操作的用户id
     */
    @TableField("fill_user_id")
    private String fillUserId;



    /**
     * 任务议题审批备注
     */
    @TableField("approval_remarks")
    private String approvalRemarks;

    /**
     * 扩展字段1
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 扩展字段2
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 扩展字段3
     */
    @TableField("ext3")
    private String ext3;





    /***
     * 汇报人名称
     */
    @TableField(exist = false)
    private String reporterName;


    /***
     * 列席人员名称
     */
    @TableField(exist = false)
    private String seatsuser;

    /***
     * 呈报部门名称
     */
    @TableField(exist = false)
    private List<String> taskTopicDeptIds;

    /***
     * 任务完成状况
     */
    @TableField(exist = false)
    private String completedTaskNum;

    /***
     * 任务议题下的文件
     */
    @TableField(exist = false)
    private List<TaskTopicDatum> taskTopicDatum;

    /***
     * 汇报人id
     */
    @TableField(exist = false)
    private String reporterId;

    /***
     * 列席人员id
     */
    @TableField(exist = false)
    private List<String> taskTopicSeatsUserIds;

    /**
     * 发起的用户名称
     */
    @TableField(exist = false)
    private String originatorUserName;

    public TaskTopic() {
    }

}
