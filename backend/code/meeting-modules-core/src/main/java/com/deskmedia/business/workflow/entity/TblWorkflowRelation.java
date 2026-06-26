package com.deskmedia.business.workflow.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

/**
 * <p>
 * 流程关联表
 * </p>
 *
 * @author lyk
 * @since 2023-12-04
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_workflow_relation")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TblWorkflowRelation extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 关联类型 0会议id 1会议模版id 2任务id 3 会议纪要id 4议题id 5任务议题id
     */
    private Integer relationType;

    /**
     * 流程id
     */
    private String workflowId;

    /**
     * 关联id
     */
    private String relationId;

    /**
     * 流程类型
     */
    @TableField(exist = false)
    private String workflowType;


}
