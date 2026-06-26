package com.deskmedia.business.tasktopic.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Date;

/**
 * @Description
 * @Author YangAoDi 任务详情的对象
 * @Date 2022-02-17
 */
@Data
@FieldNameConstants
@TableName("tbl_task_topic_details")
public class TaskTopicDetails extends BaseEntity {

    /**
     * 任务详情名称
     */
    @TableField("task_details_name")
    private String taskDetailsName;

    /**
     * 任务议题id
     */
    @TableField("task_topic_id")
    private String taskTopicId;

    /**
     * 任务进度说明内容
     */
    @TableField("task_progress_content")
    private String taskProgressContent;

    /**
     * 任务详情内容
     */
    @TableField("task_details_content")
    private String taskDetailsContent;

    /**
     * 任务完成进度
     */
    @TableField("complete_schedule")
    private Double completeSchedule;

    /**
     * 完成进度情况说明
     */
    @TableField("complete_schedule_description")
    private String completeScheduleDescription;

    /**
     * 任务详情备注
     */
    @TableField("task_memo")
    private String taskMemo;

    /**
     * 任务详情状态
     */
    @TableField("status")
    private Integer status;

    /**
     * 执行人的用户id
     */
    @TableField("executor_user_id")
    private String executorUserId;

    /**
     * 任务截止时间
     */
    @TableField("task_abort_time")
    private Date taskAbortTime;

    /**
     * 操作的用户id
     */
    @TableField("fill_user_id")
    private String fillUserId;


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


}
