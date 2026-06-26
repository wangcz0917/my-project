package com.deskmedia.business.tasktopic.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


/**
 * @Description 任务议题与呈报部门关联的对象
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Data
@FieldNameConstants
@TableName("tbl_task_topic_dept")
public class TaskTopicDept extends BaseEntity {

    /**
     * 任务议题id
     */
    @TableField("task_topic_id")
    private String taskTopicId;

    /**
     * 部门id
     */
    @JSONField(name = "deptId")
    @TableField("dept_id")
    private String departmentId;

    /***
     * 呈报部门名称
     */
    @JSONField(name = "deptName")
    private String departmentName;

}
