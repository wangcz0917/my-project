package com.deskmedia.api;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.api.response.WorkApprovalListResponse;
import com.deskmedia.api.response.WorkflowNodeResponse;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.assignment.entity.TblAssignment;
import com.deskmedia.business.assignment.entity.TblAssignmentRelation;
import com.deskmedia.business.assignment.service.TblAssignmentRelationService;
import com.deskmedia.business.assignment.service.TblAssignmentService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.tasktopic.entity.TaskTopic;
import com.deskmedia.business.tasktopic.service.TaskTopicService;
import com.deskmedia.business.workflow.dto.TblWorkflowApprovalDTO;
import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import com.deskmedia.business.workflow.service.TblWorkflowApprovalService;
import com.deskmedia.business.workflow.service.TblWorkflowManageService;
import com.deskmedia.business.workflow.service.TblWorkflowNodeService;
import com.deskmedia.business.workflow.service.TblWorkflowRelationService;
import com.deskmedia.enumer.*;


import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("approval")
public class ApprovalApi extends BaseApi {

    @Autowired
    private TblWorkflowApprovalService tblWorkflowApprovalService;
    @Autowired
    private TblWorkflowRelationService tblWorkflowRelationService;
    @Autowired
    private TblWorkflowNodeService tblWorkflowNodeService;
    @Autowired
    private TblWorkflowManageService tblWorkflowManageService;
    @Autowired
    private TblAssignmentRelationService tblAssignmentRelationService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private TaskTopicService taskTopicService;
    @Autowired
    private TblAssignmentService tblAssignmentService;


    @PostMapping("/getWorkApprovalList")
    public ResultBean getAllCount(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo") == 0 ? 1 : params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize") == 0 ? 10 : params.getIntValue("pageSize");

        String workflowId = params.getString("workflowId");
        String workflowNodeId = params.getString("workflowNodeId");
        String approvalUser = params.getString("approvalUser");
        //超管可以看到所有
        // 当前登录人员id
        if (getCurrentUser() != null) {
            String userId = getCurrentUser().getPkid();
            if ("1".equals(userId)) {
                approvalUser = null;
            }
        }
        List<Integer> relationTypeList;
        List<Integer> workflowApprovalStatusList = params.getJSONArray("workflowApprovalStatusList").toJavaList(Integer.class);
        if (params.getJSONArray("relationType") != null) {
            if (CollectionUtil.isNotEmpty(params.getJSONArray("relationType").toJavaList(Integer.class))) {
                relationTypeList = params.getJSONArray("relationType").toJavaList(Integer.class);
            } else {
                relationTypeList = null;
            }
        } else {
            relationTypeList = null;
        }
        IPage<TblWorkflowApprovalDTO> page = new Page<>(pageNo, pageSize);
        List<TblWorkflowApprovalDTO> tblWorkflowApprovalList = tblWorkflowApprovalService.getWorkApprovalList(page, workflowId, workflowNodeId, approvalUser, workflowApprovalStatusList, relationTypeList);
        page.setRecords(tblWorkflowApprovalList).convert(WorkApprovalListResponse::entityTo);
        return ok(page);
    }

    @PostMapping("/modifyWorkApproval")
    public ResultBean modifyWorkApproval(@RequestBody JSONObject params) {
        String workflowId = params.getString("workflowId");
        String workflowNodeId = params.getString("workflowNodeId");
        String approvalUser = params.getString("approvalUser");
        String approvalId = params.getString("approvalId");
        String relationId = params.getString("relationId");
        Integer workflowApprovalStatus = params.getInteger("workflowApprovalStatus");
        String workflowApprovalOpinion = params.getString("workflowApprovalOpinion");
        TblWorkflowApproval tblWorkflowApproval = TblWorkflowApproval.builder()
                .workflowApprovalStatus(workflowApprovalStatus)
                .workflowApprovalOpinion(workflowApprovalOpinion)
                .build();
        boolean res = tblWorkflowApprovalService.update(tblWorkflowApproval, new LambdaQueryWrapperX<TblWorkflowApproval>()
                .eq(TblWorkflowApproval::getPkid, approvalId)
                .like(TblWorkflowApproval::getApprovalUser, approvalUser)
                .eq(TblWorkflowApproval::getWorkflowId, workflowId)
                .eq(TblWorkflowApproval::getWorkflowNodeId, workflowNodeId));
        {
            List<TblWorkflowRelation> tblWorkflowRelations = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                    .eq(TblWorkflowRelation::getWorkflowId, workflowId)
                    .eq(TblWorkflowRelation::getRelationId, relationId));
            if (CollectionUtil.isNotEmpty(tblWorkflowRelations)) {
                if (tblWorkflowRelations.size() > 1) {
                    tblWorkflowRelations = Collections.singletonList(tblWorkflowRelations.get(0));
                }
            }
            for (TblWorkflowRelation workflowRelation : tblWorkflowRelations) {
                //审核通过的节点处理逻辑
                TblWorkflowNode node = tblWorkflowNodeService.getById(workflowNodeId);
                if (workflowApprovalStatus.equals(0)) {
                    node.setWorkflowNodeStatus(WorkflowNodeStatusEnum.PROCESSED.getValue());
                    tblWorkflowNodeService.updateById(node);
                    List<TblWorkflowNode> tblWorkflowNodeList = tblWorkflowNodeService.selectWorkflowNodeByWorkflowId(workflowId).stream().filter(n -> n.getWorkflowNodeSequence() > node.getWorkflowNodeSequence()).collect(Collectors.toList());
                    for (TblWorkflowNode tblWorkflowNode : tblWorkflowNodeList) {
                        if (tblWorkflowNode.getWorkflowNodeAction().equals(WorkflowNodeActionEnum.APPROVE.getValue())) {
                            String approvalUsers = tblWorkflowNodeService.getById(tblWorkflowNode.getPkid()).getWorkflowNodeUser();
                            if (!approvalUsers.isEmpty()) {
                                JSONArray jsonArray = JSON.parseArray(approvalUsers);
                                if (!jsonArray.isEmpty()) {
                                    tblWorkflowManageService.getById(tblWorkflowNode.getWorkflowId());
                                    TblWorkflowApproval approval = TblWorkflowApproval.builder()
                                            .workflowNodeId(tblWorkflowNode.getPkid())
                                            .workflowId(tblWorkflowNode.getWorkflowId())
                                            .workflowApprovalStatus(WorkflowApprovalStatusEnum.PENDING.getValue())
                                            .approvalUser(approvalUsers)
                                            .build();
                                    tblWorkflowApprovalService.save(approval);
                                    if (workflowRelation.getRelationType().equals(WorkflowRelationTypeEnum.TOPIC_ID.getValue())) {

//                                        TblAssignmentRelation assignmentRelation = TblAssignmentRelation.builder()
//                                                .relationId(approvalId)
//                                                .relationType(AssignmentRelationTypeEnum.APPROVAL.getValue())
//                                                .build();
                                        List<TblAssignmentRelation> relationList = tblAssignmentRelationService.list(new LambdaQueryWrapperX<TblAssignmentRelation>()
                                                .eq(TblAssignmentRelation::getRelationId, approvalId)
                                                .eq(TblAssignmentRelation::getRelationType, AssignmentRelationTypeEnum.APPROVAL.getValue()));
                                        if (CollectionUtil.isNotEmpty(relationList)) {
                                            //添加任务与审批的关联
                                            TblAssignmentRelation relation = TblAssignmentRelation.builder()
                                                    .assignmentId(relationList.get(0).getAssignmentId())
                                                    .relationId(approval.getPkid())
                                                    .relationType(AssignmentRelationTypeEnum.APPROVAL.getValue())
                                                    .build();
                                            tblAssignmentRelationService.save(relation);
                                        }
                                    }
                                    break;
                                }
                            }
                        } else {
                            //其他按顺序全部处理
                            tblWorkflowNode.setWorkflowNodeStatus(WorkflowNodeStatusEnum.PROCESSED.getValue());
                            tblWorkflowNodeService.updateById(tblWorkflowNode);
                            //还需要通知
                            if (tblWorkflowNode.getWorkflowNodeAction().equals(WorkflowNodeActionEnum.FINISH.getValue())) {
                                if (workflowRelation.getRelationType().equals(WorkflowRelationTypeEnum.MEETING_ID.getValue())) {
                                    Meeting meeting = null;
                                    if (CollectionUtil.isNotEmpty(tblWorkflowRelations)) {
                                        meeting = meetingService.getMeeting(workflowRelation.getRelationId());
                                    }
                                    //修改会议状态为未开始
                                    if (meeting != null) {
                                        meeting.setStatus(0);
                                        meetingService.updateById(meeting);
                                    }
                                } else if (workflowRelation.getRelationType().equals(WorkflowRelationTypeEnum.TASK_TOPIC_ID.getValue())) {
                                    TaskTopic taskTopic = null;
                                    if (CollectionUtil.isNotEmpty(tblWorkflowRelations)) {
                                        taskTopic = taskTopicService.getById(workflowRelation.getRelationId());
                                    }
                                    //修改议题状态为通过
                                    if (taskTopic != null) {
                                        taskTopic.setStatus(TaskTopicStatusEnum.adopt.getValue());
                                        taskTopicService.updateById(taskTopic);
                                    }
                                } else if (workflowRelation.getRelationType().equals(WorkflowRelationTypeEnum.TOPIC_ID.getValue())) {
//                                    TblAssignmentRelation assignmentRelation = TblAssignmentRelation.builder()
//                                            .relationId(approvalId)
//                                            .relationType(AssignmentRelationTypeEnum.APPROVAL.getValue())
//                                            .build();
                                    List<TblAssignmentRelation> relationList = tblAssignmentRelationService.list(new LambdaQueryWrapperX<TblAssignmentRelation>()
                                            .eq(TblAssignmentRelation::getRelationId, approvalId)
                                            .eq(TblAssignmentRelation::getRelationType, AssignmentRelationTypeEnum.APPROVAL.getValue()));
                                    if (CollectionUtil.isNotEmpty(relationList)) {
                                        String assignmentId = relationList.get(0).getAssignmentId();
                                        TblAssignment tblAssignment = TblAssignment.builder()
                                                .status(AssignmentStatusEnum.UNCOMPLETED.getValue())
                                                .startTime(new Date())
                                                .build();
                                        tblAssignment.setPkid(assignmentId);
                                        tblAssignmentService.updateById(tblAssignment);
                                    }
                                }

                            }
                        }
                    }
                }
                //审核未通过
                else if (workflowApprovalStatus.equals(1)) {
                    if (workflowRelation.getRelationType().equals(WorkflowRelationTypeEnum.MEETING_ID.getValue())) {
                        Meeting meeting = null;
                        if (CollectionUtil.isNotEmpty(tblWorkflowRelations)) {
                            meeting = meetingService.getMeeting(workflowRelation.getRelationId());
                        }
                        //修改会议状态为审核拒绝
                        if (meeting != null) {
                            meeting.setStatus(10);
                            meetingService.updateById(meeting);
                        }
                    } else if (workflowRelation.getRelationType().equals(WorkflowRelationTypeEnum.TASK_TOPIC_ID.getValue())) {
                        TaskTopic taskTopic = null;
                        if (CollectionUtil.isNotEmpty(tblWorkflowRelations)) {
                            taskTopic = taskTopicService.getById(workflowRelation.getRelationId());
                        }
                        if (taskTopic != null) {
                            taskTopic.setStatus(TaskTopicStatusEnum.auditRefused.getValue());
                            taskTopicService.updateById(taskTopic);
                        }
                    } else if (workflowRelation.getRelationType().equals(WorkflowRelationTypeEnum.TOPIC_ID.getValue())) {

                    }
                    node.setWorkflowNodeStatus(WorkflowNodeStatusEnum.PROCESSED.getValue());
                    tblWorkflowNodeService.updateById(node);

                }
            }
        }

        return ok(res);
    }

    /**
     * 查询创建者的全部流程，不包括节点
     *
     * @param params
     * @return
     */
    @PostMapping("/getIsApprovalUser")
    public ResultBean getIsApprovalUser(@RequestBody JSONObject params) {
        String topicId = params.getString("topicId");
//        TblWorkflowRelation tblWorkflowRelation = TblWorkflowRelation.builder()
//                .relationId(topicId)
//                .build();
        List<TblWorkflowRelation> relations = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                .eq(TblWorkflowRelation::getRelationId, topicId));
        if (CollectionUtil.isNotEmpty(relations)) {
            List<TblWorkflowNode> nodes = tblWorkflowNodeService.selectWorkflowNodeByWorkflowId(relations.get(0).getWorkflowId());
            for (TblWorkflowNode node : nodes) {
                if (node.getWorkflowNodeType() != null) {
                    if (node.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.PARTICIPANT_SELECTION.getValue())) {
                        return new ResultBean(true);
                    }
                }
            }
        }
        return new ResultBean(false);
    }

    /**
     * 获取全部审批节点
     *
     * @param params
     * @return
     */
    @PostMapping("/getAllNodeList")
    public ResultBean getAllNodeList(@RequestBody JSONObject params) {
        String approvalId = params.getString("approvalId");
        String meetingId = params.getString("meetingId");
        if (approvalId != null) {
            TblWorkflowApproval tblWorkflowApproval = tblWorkflowApprovalService.getById(approvalId);
            String workflowId = tblWorkflowApproval.getWorkflowId();
            List<TblWorkflowNode> nodeList = tblWorkflowNodeService.selectWorkflowNodeAndApprovalByWorkflowId(workflowId);
            List<WorkflowNodeResponse> responseList = WorkflowNodeResponse.entityTo(nodeList);
            return ok(responseList);
        } else if (meetingId != null) {
//            TblWorkflowRelation tblWorkflowRelation = TblWorkflowRelation.builder()
//                    .relationId(meetingId)
//                    .build();
            List<TblWorkflowRelation> tblWorkflowRelations = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                    .eq(TblWorkflowRelation::getRelationId, meetingId));
            if (CollectionUtil.isNotEmpty(tblWorkflowRelations)) {
                String workflowId = tblWorkflowRelations.get(0).getWorkflowId();
                List<TblWorkflowNode> nodeList = tblWorkflowNodeService.selectWorkflowNodeAndApprovalByWorkflowId(workflowId);
                List<WorkflowNodeResponse> responseList = WorkflowNodeResponse.entityTo(nodeList);
                return ok(responseList);
            }
        }
        return new ResultBean();

    }

    @NotNull
    private ResultBean getResultBean(List<TblWorkflowNode> nodeList) {
        for (TblWorkflowNode node : nodeList) {
//            TblWorkflowApproval workflowApproval = TblWorkflowApproval.builder()
//                    .workflowNodeId(node.getPkid())
//                    .build();
            List<TblWorkflowApproval> tblWorkflowApprovals = tblWorkflowApprovalService.list(new LambdaQueryWrapperX<TblWorkflowApproval>()
                    .eq(TblWorkflowApproval::getWorkflowNodeId, node.getPkid()));
            if (CollectionUtil.isNotEmpty(tblWorkflowApprovals)) {
                node.setTblWorkflowApproval(tblWorkflowApprovals.get(0));
            }
        }
        return new ResultBean(nodeList);
    }
}
