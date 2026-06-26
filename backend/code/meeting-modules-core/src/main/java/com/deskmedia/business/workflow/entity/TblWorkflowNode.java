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
 * 流程节点表
 * </p>
 *
 * @author lyk
 * @since 2023-11-10
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_workflow_node")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TblWorkflowNode extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 流程id
     */
    private String workflowId;

    /**
     * 流程节点名称
     */
    private String workflowNodeName;

    /**
     * 流程节点顺序
     */
    private Integer workflowNodeSequence;

    /**
     * 流程节点动作，0发起，1审批，2知会，3结束
     */
    private Integer workflowNodeAction;

    /**
     * 0 默认模板指定人员审批（当没有会议与议题时，感觉还是需要一个默认人员）
     * 1 默认参会人员范围选择指定人员或者议题参加人员指定人员
     * 2 发起人部门领导审批
     * 3 会议秘书审批（会议秘书权限的人审批）
     * 4 上级部门审批，根据上一个审批人的部门
     * 5 会议室管理员审批
     * 6 会议类型负责人审批
     *
     *
     */
    private Integer workflowNodeType;

    /**
     * 流程节点相关人员，绑定user_code
     */
    private String workflowNodeUser;

    /**
     * 流程节点状态，0待处理，1已处理
     */
    private Integer workflowNodeStatus;

    /**
     * 流程节点分支条件，流程节点分支条件，默认非密5-一般4-秘密3-机密2-绝密1
     */
    private Integer workflowNodeBranch;

    /**
     * 扩展1
     */
    private String ext1;

    /**
     * 扩展2
     */
    private String ext2;

    /**
     * 扩展3
     */
    private String ext3;

    @TableField(exist = false)
    private TblWorkflowApproval tblWorkflowApproval;
}
