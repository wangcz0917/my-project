package com.deskmedia.business.workflow.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

/**
 * <p>
 * 流程节点审批表
 * </p>
 *
 * @author lyk
 * @since 2023-11-10
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_workflow_approval")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TblWorkflowApproval extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 流程id
     */
    private String workflowId;

    /**
     * 流程节点id
     */
    private String workflowNodeId;

    /**
     * 流程审批状态,0通过，1拒绝，2等待
     */
    private Integer workflowApprovalStatus;

    /**
     * 审批意见
     */
    private String workflowApprovalOpinion;

    /**
     * 审批人
     */
    private String approvalUser;



}
