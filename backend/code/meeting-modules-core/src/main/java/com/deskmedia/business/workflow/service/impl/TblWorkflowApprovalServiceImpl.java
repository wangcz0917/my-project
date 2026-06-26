package com.deskmedia.business.workflow.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.assignment.entity.TblAssignment;
import com.deskmedia.business.assignment.entity.TblAssignmentRelation;
import com.deskmedia.business.assignment.service.TblAssignmentRelationService;
import com.deskmedia.business.assignment.service.TblAssignmentService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.tasktopic.entity.TaskTopic;
import com.deskmedia.business.tasktopic.service.TaskTopicService;
import com.deskmedia.business.workflow.dto.TblWorkflowApprovalDTO;
import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import com.deskmedia.business.workflow.mapper.TblWorkflowApprovalMapper;
import com.deskmedia.business.workflow.service.TblWorkflowApprovalService;
import com.deskmedia.business.workflow.service.TblWorkflowManageService;
import com.deskmedia.business.workflow.service.TblWorkflowNodeService;
import com.deskmedia.business.workflow.service.TblWorkflowRelationService;
import com.deskmedia.enumer.*;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TblWorkflowApprovalServiceImpl extends BaseServiceImpl<TblWorkflowApprovalMapper, TblWorkflowApproval> implements TblWorkflowApprovalService {

    @Autowired
    private TblWorkflowApprovalMapper tblWorkflowApprovalMapper;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private TaskTopicService taskTopicService;
    @Autowired
    private TblAssignmentRelationService tblAssignmentRelationService;
    @Autowired
    private TblAssignmentService tblAssignmentService;
    @Autowired
    private TblWorkflowNodeService tblWorkflowNodeService;
    @Autowired
    private TblWorkflowRelationService tblWorkflowRelationService;
    @Autowired
    private TblWorkflowManageService tblWorkflowManageService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;


    public List<TblWorkflowApprovalDTO> getWorkApprovalListByAll(String workflowId, String workflowNodeId, String approvalUser, Integer workflowApprovalStatus) {
        return tblWorkflowApprovalMapper.selectWorkflowApprovalByAll(workflowId, workflowNodeId, approvalUser, workflowApprovalStatus);
    }

    public IPage<TblWorkflowApprovalDTO> getWorkApprovalList(IPage<TblWorkflowApprovalDTO> page, String workflowId, String workflowNodeId, String approvalUser, Integer workflowApprovalStatus, List<Integer> relationType) {

        IPage<TblWorkflowApprovalDTO> workflowApprovalDTOS = tblWorkflowApprovalMapper.selectWorkflowApproval(page, workflowId, workflowNodeId, approvalUser, workflowApprovalStatus, relationType);
        workflowApprovalDTOS.setRecords(getTblWorkflowApprovalDTOS(workflowApprovalDTOS.getRecords()));
        return workflowApprovalDTOS;
    }

    @Override
    public List<TblWorkflowApprovalDTO> getWorkApprovalList(IPage<TblWorkflowApprovalDTO> page, String workflowId, String workflowNodeId, String approvalUser, List<Integer> workflowApprovalStatusList, List<Integer> relationType) {
        List<TblWorkflowApprovalDTO> workflowApprovalDTOS = tblWorkflowApprovalMapper.selectWorkflowApprovalList(page, workflowId, workflowNodeId, approvalUser, workflowApprovalStatusList, relationType);
        return getTblWorkflowApprovalDTOS(workflowApprovalDTOS);
    }

    @NotNull
    private List<TblWorkflowApprovalDTO> getTblWorkflowApprovalDTOS(List<TblWorkflowApprovalDTO> workflowApprovalDTOS) {
        for (TblWorkflowApprovalDTO dto : workflowApprovalDTOS) {
            if (dto.getRelationType() != null) {
                if (dto.getRelationType().equals(0)) {
                    Meeting meeting = meetingService.getById(dto.getRelationId());
                    if (meeting != null) {
                        dto.setRelationName(meeting.getMeetingName());
                    }
                } else if (dto.getRelationType().equals(4)) {
                    String topicId = null;
//                    TblAssignmentRelation tblAssignmentRelation = TblAssignmentRelation.builder()
//                            .relationType(AssignmentRelationTypeEnum.APPROVAL.getValue())
//                            .relationId(dto.getPkid())
//                            .build();
                    List<TblAssignmentRelation> relations = tblAssignmentRelationService.list(new LambdaQueryWrapperX<TblAssignmentRelation>()
                            .eq(TblAssignmentRelation::getRelationType, AssignmentRelationTypeEnum.APPROVAL.getValue())
                            .eq(TblAssignmentRelation::getRelationId, dto.getPkid()));
                    TblAssignment tblAssignment = null;
                    if (CollectionUtil.isNotEmpty(relations)) {
                        String assignmentId = relations.get(0).getAssignmentId();
                        tblAssignment = tblAssignmentService.getById(assignmentId);

//                        TblAssignmentRelation relation = TblAssignmentRelation.builder()
//                                .relationType(AssignmentRelationTypeEnum.TOPIC.getValue())
//                                .assignmentId(assignmentId)
//                                .build();
                        relations = tblAssignmentRelationService.list(new LambdaQueryWrapperX<TblAssignmentRelation>()
                                .eq(TblAssignmentRelation::getRelationType, AssignmentRelationTypeEnum.TOPIC.getValue())
                                .eq(TblAssignmentRelation::getAssignmentId, assignmentId));
                        if (CollectionUtil.isNotEmpty(relations)) {
                            topicId = relations.get(0).getRelationId();
                            dto.setRelationId(topicId);
                        }
                    }
                    if (topicId == null) {
                        topicId = dto.getRelationId();
                    }
                    MeetingTopic meetingTopic = meetingTopicService.getById(topicId);
                    if (meetingTopic != null) {
//                        dto.setRelationName(meetingTopic.getTitle());
//                    }else {
                        dto.setRelationName(Optional.ofNullable(tblAssignment).map(TblAssignment::getTitle).orElse(null));
                    }
                } else if (dto.getRelationType().equals(5)) {
                    TaskTopic topic = taskTopicService.getById(dto.getRelationId());
                    if (topic != null) {
                        dto.setRelationName(topic.getTopicName());
                    }
                }
            } else {

            }
        }
        return workflowApprovalDTOS;
    }


    @Override
    public void modifyWorkApproval(JSONObject params) {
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
//        Example example = new Example(TblWorkflowApproval.class);
//        example.and().andEqualTo("pkid", approvalId);
//        example.and().andLike("approvalUser", "%" + approvalUser + "%");
//        example.and().andEqualTo("workflowId", workflowId);
//        example.and().andEqualTo("workflowNodeId", workflowNodeId);
//        Integer res = super.updateByExample(tblWorkflowApproval, example);
        super.update(tblWorkflowApproval, new LambdaQueryWrapperX<TblWorkflowApproval>()
                .eq(TblWorkflowApproval::getPkid, approvalId)
                .eq(TblWorkflowApproval::getWorkflowId, workflowId)
                .eq(TblWorkflowApproval::getWorkflowNodeId, workflowNodeId)
                .like(TblWorkflowApproval::getApprovalUser, approvalUser));
        {
            //会议类型审批通过的情况
//            TblWorkflowRelation tblWorkflowRelation = TblWorkflowRelation.builder()
//                    .workflowId(workflowId)
//                    .relationId(relationId)
//                    .build();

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
                    if (workflowRelation.getRelationType().equals(0)){
                        Meeting meeting = meetingService.getById(workflowRelation.getRelationId());
                        Integer encryptLevel = meeting.getEncryptLevel();
                        String businessId = meeting.getTenantId();
                        String isEnableMeetingSecretLevel = "0";
                        Set<String> set = new HashSet<>();
                        set.add("SYSTEM_LEVEL_SWITCH");
                        List<ParamConfigSystem> paramConfigSystemList = paramConfigSystemService.findList(set);

                        if (CollectionUtil.isNotEmpty(paramConfigSystemList)){
                            if (paramConfigSystemList.get(0).getConfigValue().equals("true")){
                                isEnableMeetingSecretLevel = "1";
                            }
                        }
                        if (CollectionUtil.isNotEmpty(tblWorkflowNodeList) && !"0".equals(isEnableMeetingSecretLevel) && encryptLevel != null) {
                            boolean hasDuplicates = tblWorkflowNodeList.stream()
                                    .collect(Collectors.groupingBy(TblWorkflowNode::getWorkflowNodeSequence))
                                    .values()
                                    .stream()
                                    .anyMatch(list -> list.size() > 1);
                            if (hasDuplicates){
                                tblWorkflowNodeList = tblWorkflowNodeList.stream()
                                        .filter(tblWorkflowNode -> !tblWorkflowNode.getWorkflowNodeAction().equals(1) || tblWorkflowNode.getWorkflowNodeBranch().equals(encryptLevel))
                                        .collect(Collectors.toList());
                            }
                        }else {
                            tblWorkflowNodeList = tblWorkflowNodeList.stream()
                                    .filter(tblWorkflowNode -> !tblWorkflowNode.getWorkflowNodeAction().equals(1) || tblWorkflowNode.getWorkflowNodeBranch().equals(5))
                                    .collect(Collectors.toList());
                        }
                    }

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
                                    super.save(approval);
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
                                    TblAssignmentRelation assignmentRelation = TblAssignmentRelation.builder()
                                            .relationId(approvalId)
                                            .relationType(AssignmentRelationTypeEnum.APPROVAL.getValue())
                                            .build();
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
    }

    @Override
    public Integer countApproval(String workflowId, String workflowNodeId, String approvalUser, Integer workflowApprovalStatus, Integer relationType) {
        return tblWorkflowApprovalMapper.countApproval(workflowId, workflowNodeId, approvalUser, workflowApprovalStatus, relationType);
    }
}
