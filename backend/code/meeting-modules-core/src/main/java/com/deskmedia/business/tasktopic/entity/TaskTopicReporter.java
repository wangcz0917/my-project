package com.deskmedia.business.tasktopic.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


/**
 * @Description 任务议题与传达或汇报人关联的对象
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Data
@FieldNameConstants
@TableName("tbl_task_topic_reporter")
public class TaskTopicReporter extends BaseEntity {

    /**
     * 任务议题id
     */
    @TableField("task_topic_id")
    private String taskTopicId;

    /**
     * 人员id
     */
    @TableField("user_id")
    private String userId;

    /***
     * 人员名称
     */
    @TableField(exist = false)
    private String nickName;

}
