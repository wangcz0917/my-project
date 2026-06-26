package com.deskmedia.business.tasktopic.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

/**
 * <p>
 * 任务议题与会议类型关联表
 * </p>
 *
 * @author lyk
 * @since 2024-01-11
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_task_topic_template_rel")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskTopicTemplateRel extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;



    /**
     * 任务议题id
     */
    @TableField("task_topic_id")
    private String taskTopicId;

    /**
     * 会议类型id
     */
    @TableField("template_id")
    private String templateId;


}
