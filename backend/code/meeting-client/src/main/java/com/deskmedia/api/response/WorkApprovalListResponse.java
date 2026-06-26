package com.deskmedia.api.response;

import cn.hutool.core.collection.CollectionUtil;
import com.deskmedia.business.workflow.dto.TblWorkflowApprovalDTO;
import lombok.Builder;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@Data
@Builder
public class WorkApprovalListResponse extends BaseResponse{

    private String id;

    private String workflowId;

    private String workflowNodeId;

    private Integer workflowApprovalStatus;

    private String workflowApprovalOpinion;
//    private String approvalUser;
//    private String meetingName;

    private String relationName;

    private Integer workflowType;
//    private String meetingId;

    private String creatorName;

    private String relationId;
//    private Integer relationType;
//    private Date createTime;
//    private String creator;

    private Date updateTime;
//    private String updater;

    public static WorkApprovalListResponse entityTo(TblWorkflowApprovalDTO tblWorkflowApprovalDTO){
        WorkApprovalListResponse workApprovalListResponse = WorkApprovalListResponse.builder()
                .id(tblWorkflowApprovalDTO.getPkid())
                .workflowId(tblWorkflowApprovalDTO.getWorkflowId())
                .workflowNodeId(tblWorkflowApprovalDTO.getWorkflowNodeId())
                .workflowApprovalStatus(tblWorkflowApprovalDTO.getWorkflowApprovalStatus())
                .workflowApprovalOpinion(tblWorkflowApprovalDTO.getWorkflowApprovalOpinion())
                //.approvalUser(tblWorkflowApprovalDTO.getApprovalUser())
                //.meetingName(tblWorkflowApprovalDTO.getMeetingName())
                .relationName(tblWorkflowApprovalDTO.getRelationName())
                .workflowType(tblWorkflowApprovalDTO.getWorkflowType())
                //.meetingId(tblWorkflowApprovalDTO.getMeetingId())
                .creatorName(tblWorkflowApprovalDTO.getCreatorName())
                .relationId(tblWorkflowApprovalDTO.getRelationId())
                //.relationType(tblWorkflowApprovalDTO.getRelationType())
                //.createTime(tblWorkflowApprovalDTO.getCreateTime())
                //.creator(tblWorkflowApprovalDTO.getCreator())
                .updateTime(tblWorkflowApprovalDTO.getUpdateTime())
                //.updater(tblWorkflowApprovalDTO.getUpdater())
                .build();
        return workApprovalListResponse;
    }

    public static List<WorkApprovalListResponse> entityTo(List<TblWorkflowApprovalDTO> workflowApprovalDTOS){
        List<WorkApprovalListResponse> listResponses = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(workflowApprovalDTOS)){
            for (TblWorkflowApprovalDTO tblWorkflowApprovalDTO : workflowApprovalDTOS){
                listResponses.add(entityTo(tblWorkflowApprovalDTO));
            }
        }
        return listResponses;
    }
}
