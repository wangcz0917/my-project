package com.deskmedia.business.other.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@FieldNameConstants
@TableName("tbl_task_job")
public class TaskJob extends BaseEntity {

    public TaskJob(){}
    public TaskJob(String relId,String taskId,Integer relType,Integer taskType){
        this.setRelId(relId);
        this.setRelType(relType);
        this.setTaskId(taskId);
        this.setTaskType(taskType);
    }
    /**
     * 关联id
     */
    @TableField("rel_id")
    private String relId;

    /**
     * 任务调度id
     */
    @TableField("task_id")
    private String taskId;

    /**
     * 关联类型
     */
    @TableField("rel_type")
    private Integer relType;

    /**
     * 任务类型
     */
    @TableField("task_type")
    private Integer taskType;

}
