package com.deskmedia.api.response;

import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import lombok.Builder;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
@Builder
public class WorkflowApprovalResponse extends BaseResponse{
    private Integer workflowApprovalStatus;
    private String workflowApprovalOpinion;

    public static WorkflowApprovalResponse entityTo(TblWorkflowApproval tblWorkflowApproval){
        WorkflowApprovalResponse workflowApprovalResponse = WorkflowApprovalResponse.builder()
                .workflowApprovalOpinion(tblWorkflowApproval.getWorkflowApprovalOpinion())
                .workflowApprovalStatus(tblWorkflowApproval.getWorkflowApprovalStatus())
                .build();
        return workflowApprovalResponse;
    }
}
