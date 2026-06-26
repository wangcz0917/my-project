package com.deskmedia.api.response;

import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import com.google.common.collect.Lists;
import lombok.Builder;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@Builder
public class WorkflowNodeResponse extends BaseResponse{
    private Date updateTime;
    private Integer workflowNodeAction;
    private Integer workflowNodeType;
    private Integer workflowNodeStatus;
    private String updater;
    private String workflowNodeUser;
    private WorkflowApprovalResponse workflowApprovalResponse;

    public static WorkflowNodeResponse entityTo(TblWorkflowNode tblWorkflowNode) {
        WorkflowNodeResponse workflowNodeResponse = WorkflowNodeResponse.builder()
                .updateTime(tblWorkflowNode.getUpdateTime())
                .workflowNodeAction(tblWorkflowNode.getWorkflowNodeAction())
                .workflowNodeType(tblWorkflowNode.getWorkflowNodeType())
                .workflowNodeStatus(tblWorkflowNode.getWorkflowNodeStatus())
                .workflowNodeType(tblWorkflowNode.getWorkflowNodeType())
                .updater(tblWorkflowNode.getUpdater())
                .workflowNodeUser(tblWorkflowNode.getWorkflowNodeUser())
                .workflowApprovalResponse(WorkflowApprovalResponse.entityTo(tblWorkflowNode.getTblWorkflowApproval()!=null?tblWorkflowNode.getTblWorkflowApproval():new TblWorkflowApproval()))
                .build();
        return workflowNodeResponse;
    }

    public static List<WorkflowNodeResponse> entityTo(List<TblWorkflowNode> workflowNodeList) {
        List<WorkflowNodeResponse> responses = Lists.newArrayList();
        workflowNodeList.forEach(l -> responses.add(entityTo(l)));
        return responses;
    }
}
