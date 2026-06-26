package com.deskmedia.business.assignment.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 任务主表
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_assignment")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TblAssignment extends BaseEntity implements Serializable, DatabaseAfterTransactionEvent.Mark {

    private static final long serialVersionUID = 1L;

    /**
     * 任务标题
     */
    @TableField("title")
    private String title;

    /**
     * 任务类型 1：普通任务，2：自定义任务
     */
    @TableField("type")
    private Integer type;

    /**
     * 任务状态 0：待审批，1：未完成，2：已完成
     */
    @TableField("status")
    private Integer status;

    /**
     * 任务描述
     */
    @TableField("description")
    private String description;

    /**
     * 完成进度
     */
    @TableField("completion_rate")
    private Integer completionRate;

    /**
     * 任务发起人
     */
    @TableField("initiate_user_id")
    private String initiateUserId;

    /**
     * 任务负责人
     */
    @TableField("duty_user_id")
    private String dutyUserId;

    /**
     * 任务开始时间，值为任务审核通过时间
     */
    @TableField("start_time")
    private Date startTime;

    /**
     * 任务完成时间，值为发起任务时填写的时间
     */
    @TableField("finish_time")
    private Date finishTime;

    /**
     * 任务实际完成时间，值为发起人确认完成时间
     */
    @TableField("real_finish_time")
    private Date realFinishTime;

    @TableField(exist = false)
    private String creatorName;

    @TableField(exist = false)
    private String executeUserId;

    @TableField(exist = false)
    private String initiateUserName;

    @TableField(exist = false)
    private String dutyUserName;

    @TableField(exist = false)
    private Integer assignmentRelationType;

    @TableField(exist = false)
    private Integer notStatus;

    @TableField(exist = false)
    private String keyword;

    @TableField(exist = false)
    private List<String> executeUserName;

}
