package com.deskmedia.api.response;

import cn.hutool.core.collection.CollectionUtil;
import com.deskmedia.business.assignment.entity.TblAssignment;
import com.google.common.collect.Lists;
import lombok.Builder;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Builder
@Data
public class AssignmentListResponse extends BaseResponse{

    private String id;
    private String title;
//    private Integer type;
//    private Integer status;
    private String description;
    private Integer completionRate;
//    private String initiateUserId;
//    private String dutyUserId;
//    private Date startTime;
    private Date finishTime;
    private Date realFinishTime;
//    private String creatorName;
//    private String executeUserId;
    private String initiateUserName;
    private String dutyUserName;
//    private Integer assignmentRelationType;
//    private Integer notStatus;
//    private String keyword;
//    private List<String> executeUserName;

    private Date createTime;
//    private String creator;
//    private Date updateTime;
//    private String updater;

    public static AssignmentListResponse entityTo(TblAssignment tblAssignment) {
        AssignmentListResponse assignmentListResponse = AssignmentListResponse.builder()
                .id(tblAssignment.getPkid())
                .title(tblAssignment.getTitle())
                .completionRate(tblAssignment.getCompletionRate())
                .finishTime(tblAssignment.getFinishTime())
                .realFinishTime(tblAssignment.getRealFinishTime())
                .initiateUserName(tblAssignment.getInitiateUserName())
                .dutyUserName(tblAssignment.getDutyUserName())
                .createTime(tblAssignment.getCreateTime())
                .description(tblAssignment.getDescription())
                .build();
        return assignmentListResponse;
    }

    public static List<AssignmentListResponse> entityTo(List<TblAssignment> tblAssignments) {
        List<AssignmentListResponse> responses = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(tblAssignments)) {
            for (TblAssignment tblAssignment : tblAssignments){
                responses.add(entityTo(tblAssignment));
            }
        }
        return responses;
    }
}
