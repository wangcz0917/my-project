package com.deskmedia.business.other.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.util.Date;
import java.util.List;

@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_timing_task")
public class TimingTask extends BaseEntity {

    /**
     * 任务名称
     */
    @TableField("task_name")
    private String taskName;

    /**
     * 任务时间
     */
    @TableField("task_time")
    private Date taskTime;

    /**
     * 是否周期
     **/
    @TableField("is_cycle")
    private Integer isCycle;

    /**
     * 任务周期
     */
    @TableField("task_cycle")
    private String taskCycle;

    /**
     * 任务cron
     */
    @TableField("task_cron")
    private String taskCron;

    /**
     * 任务类型 1开机 2关机
     */
    @TableField("task_type")
    private Integer taskType;

    /**
     * 状态 1启用 0禁用
     **/
    @TableField("task_type")
    private Integer status;

    /**
     * 定时设备
     */
    @TableField(exist = false)
    private List<TimingNode> timingNodeList;

}
