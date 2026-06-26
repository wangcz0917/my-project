package com.deskmedia.business.workflow.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.tasktopic.entity.TaskTopic;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import com.deskmedia.dto.TaskTopicDTO;

import java.util.List;

public interface TblWorkflowNodeService extends BaseService<TblWorkflowNode> {
    public Integer batchUpdateWorkflowNode(List<TblWorkflowNode> list);

    public List<TblWorkflowNode> selectWorkflowNodeByWorkflowId(String workflowId);

    public List<TblWorkflowNode> selectWorkflowNodeAndApprovalByWorkflowId(String workflowId);

    public List<String> getMeetingApprovalUserIds(TblWorkflowNode tblWorkflowNode, JSONObject params, Meeting meeting);

    public List<String> getAssigmentApprovalUserIds(TblWorkflowNode tblWorkflowNode, JSONObject params);

    public List<String> getMeetTopicApprovalUserIds(TblWorkflowNode tblWorkflowNode, TaskTopic taskTopic, TaskTopicDTO params);

    public List<String> getApprovalUserIds(TblWorkflowNode tblWorkflowNode, JSONObject params);

    public void setAllMeetingApprovalUser(List<TblWorkflowNode> workflowNodes, JSONObject params, Meeting meeting);

    public void setAllAssigmentApprovalUser(List<TblWorkflowNode> workflowNodes, JSONObject params);

    public void setAllMeetTopicApprovalUser(List<TblWorkflowNode> workflowNodes, TaskTopic taskTopic, TaskTopicDTO params);
}

