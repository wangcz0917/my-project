package com.deskmedia.api.response;

import cn.hutool.core.collection.CollectionUtil;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;
import com.google.common.collect.Lists;
import lombok.Builder;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Builder
@Data
public class AssignmentNodeExecuteListNewResponse extends BaseResponse{

    private String id;

    private String assignmentNodeId;
    private String executeUserId;
    private String executeFromId;
    private Integer completeStatus;

    private Integer complateRate;
    private String completeRemark;

    private String executeUserName;
    private String assignmentStartTime;
    private String assignmentDescription;
    private List<AssignmentNodeExecuteRecordListResponse> assignmentNodeExecuteRecordListResponses;

    private String company;

    private String userRank;
    private Date createTime;
    private String creator;
    private Date updateTime;
    private String updater;

    public static AssignmentNodeExecuteListNewResponse entityTo(TblAssignmentNodeExecute tblAssignmentNodeExecute){
        AssignmentNodeExecuteListNewResponse response = AssignmentNodeExecuteListNewResponse.builder()
                .id(tblAssignmentNodeExecute.getPkid())
                .assignmentNodeId(tblAssignmentNodeExecute.getAssignmentNodeId())
                .executeUserId(tblAssignmentNodeExecute.getExecuteUserId())
                .executeFromId(tblAssignmentNodeExecute.getExecuteFromId())
                .completeStatus(tblAssignmentNodeExecute.getCompleteStatus())
                .complateRate(tblAssignmentNodeExecute.getComplateRate())
                .completeRemark(tblAssignmentNodeExecute.getCompleteRemark())
                .executeUserName(tblAssignmentNodeExecute.getExecuteUserName())
                .assignmentStartTime(tblAssignmentNodeExecute.getAssignmentStartTime())
                .assignmentDescription(tblAssignmentNodeExecute.getAssignmentDescription())
                .assignmentNodeExecuteRecordListResponses(AssignmentNodeExecuteRecordListResponse.entityTo(tblAssignmentNodeExecute.getTblAssignmentNodeExecuteRecordList()))
                .company(tblAssignmentNodeExecute.getCompany())
                .userRank(tblAssignmentNodeExecute.getUserRank())
                .createTime(tblAssignmentNodeExecute.getCreateTime())
                .creator(tblAssignmentNodeExecute.getCreator())
                .updateTime(tblAssignmentNodeExecute.getUpdateTime())
                .updater(tblAssignmentNodeExecute.getUpdater())
                .build();
        return response;
    }

    public static List<AssignmentNodeExecuteListNewResponse> entityTo(List<TblAssignmentNodeExecute> tblAssignmentNodeExecuteList){
        List<AssignmentNodeExecuteListNewResponse> responseList = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(tblAssignmentNodeExecuteList)){
            for (TblAssignmentNodeExecute nodeExecute : tblAssignmentNodeExecuteList){
                responseList.add(entityTo(nodeExecute));
            }
        }
        return responseList;
    }

}
