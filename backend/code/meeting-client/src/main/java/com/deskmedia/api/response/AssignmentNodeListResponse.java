package com.deskmedia.api.response;

import cn.hutool.core.collection.CollectionUtil;
import com.deskmedia.business.assignment.entity.TblAssignment;
import com.deskmedia.business.assignment.entity.TblAssignmentNode;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;
import com.google.common.collect.Lists;
import lombok.Builder;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class AssignmentNodeListResponse extends BaseResponse{
//    private String id;
//
//    private String assignmentId;
//    private String name;
//    private Integer status;
//    private String remark;
    private List<AssignmentNodeExecuteListResponse> assignmentNodeExecuteListResponses;
//    private Integer assignmentCompletionRate;
//    private String initiateUserName;
//    private String dutyUserName;
//    private String dutyUserId;
    private String topicName;
    private String topicId;

//    private Date createTime;
//    private String creator;
//    private Date updateTime;
//    private String updater;

    public static AssignmentNodeListResponse entityTo(TblAssignmentNode tblAssignmentNode){
        AssignmentNodeListResponse assignmentNodeListResponse = AssignmentNodeListResponse.builder()
                //.id(tblAssignmentNode.getPkid())
                //.assignmentId(tblAssignmentNode.getAssignmentId())
                //.name(tblAssignmentNode.getName())
                //.status(tblAssignmentNode.getStatus())
                //.remark(tblAssignmentNode.getRemark())
                .assignmentNodeExecuteListResponses(AssignmentNodeExecuteListResponse.entityTo(tblAssignmentNode.getTblAssignmentNodeExecuteList()))
                //.assignmentCompletionRate(tblAssignmentNode.getAssignmentCompletionRate())
                //.initiateUserName(tblAssignmentNode.getInitiateUserName())
                //.dutyUserName(tblAssignmentNode.getDutyUserName())
                //.dutyUserId(tblAssignmentNode.getDutyUserId())
                .topicName(tblAssignmentNode.getTopicName())
                .topicId(tblAssignmentNode.getTopicId())
                //.createTime(tblAssignmentNode.getCreateTime())
                //.creator(tblAssignmentNode.getCreator())
                //.updateTime(tblAssignmentNode.getUpdateTime())
                //.updater(tblAssignmentNode.getUpdater())
                .build();
        return assignmentNodeListResponse;
    }

    public static List<AssignmentNodeListResponse> entityTo(List<TblAssignmentNode> tblAssignmentNodes){
        List<AssignmentNodeListResponse> listResponses = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(tblAssignmentNodes)){
            for (TblAssignmentNode node : tblAssignmentNodes){
                listResponses.add(entityTo(node));
            }
        }
        return listResponses;
    }
}
