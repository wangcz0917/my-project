package com.deskmedia.business.assignment.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.assignment.entity.*;
import com.deskmedia.business.assignment.mapper.TblAssignmentMapper;
import com.deskmedia.business.assignment.service.*;
import com.deskmedia.business.tasktopic.entity.TaskTopic;
import com.deskmedia.business.tasktopic.entity.TaskTopicTemplateRel;
import com.deskmedia.business.tasktopic.service.TaskTopicService;
import com.deskmedia.business.tasktopic.service.TaskTopicTemplateRelService;
import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import com.deskmedia.business.workflow.entity.TblWorkflowManage;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import com.deskmedia.business.workflow.service.TblWorkflowApprovalService;
import com.deskmedia.business.workflow.service.TblWorkflowManageService;
import com.deskmedia.business.workflow.service.TblWorkflowNodeService;
import com.deskmedia.business.workflow.service.TblWorkflowRelationService;
import com.deskmedia.dto.TaskTopicDTO;
import com.deskmedia.enumer.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 任务主表 服务实现类
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Service
public class TblAssignmentServiceImpl extends BaseServiceImpl<TblAssignmentMapper, TblAssignment> implements TblAssignmentService {

    @Autowired
    private TblAssignmentMapper tblAssignmentMapper;
    @Autowired
    private TblAssignmentNodeService tblAssignmentNodeService;
    @Autowired
    private TblAssignmentRelationService tblAssignmentRelationService;
    @Autowired
    private TblAssignmentNodeExecuteService tblAssignmentNodeExecuteService;
    @Autowired
    private TblWorkflowRelationService tblWorkflowRelationService;
    @Autowired
    private TblWorkflowApprovalService tblWorkflowApprovalService;
    @Autowired
    private TblWorkflowNodeService tblWorkflowNodeService;
    @Autowired
    private TblWorkflowManageService tblWorkflowManageService;
    @Autowired
    private TblAssignmentNodeExecuteRecordService tblAssignmentNodeExecuteRecordService;
    @Autowired
    private TaskTopicService taskTopicService;
    @Autowired
    private TaskTopicTemplateRelService taskTopicTemplateRelService;

    @Override
    public List<TblAssignment> queryListByIds(String[] ids) {
        return tblAssignmentMapper.queryTblAssignmentByIds(ids);
    }

    @Override
    public List<TblAssignment> queryListByTblAssignment(TblAssignment tblAssignment) {
        return tblAssignmentMapper.queryListByTblAssignment(tblAssignment);
    }

    @Override
    public IPage<TblAssignment> queryPageByTblAssignment(IPage<TblAssignment> page, TblAssignment tblAssignment) {
        return tblAssignmentMapper.queryPageByTblAssignment(page, tblAssignment);
    }

    @Override
    public ResultBean addTblAssignment(JSONObject params) {
        if (params.isEmpty()) {
            return new ResultBean();
        }
        Integer relationType = params.getInteger("relationType");
        String relationId = params.getString("relationId");
        String title = params.getString("title");
        Integer type = params.getInteger("type");
        String description = params.getString("description");
        Integer completionRate = params.getInteger("completionRate");
        String initiateUserId = params.getString("initiateUserId");
        String dutyUserId = params.getString("dutyUserId");
        Date finishTime = params.getDate("finishTime");
        if (dutyUserId == null) {
            dutyUserId = initiateUserId;
        }
        Date startTime = params.getDate("startTime");
        List<String> execUserId = params.getJSONArray("execUserIds").toJavaList(String.class);

        TblAssignment tblAssignment = TblAssignment.builder()
                .title(title)
                .type(type)
                .status(AssignmentStatusEnum.UNCOMPLETED.getValue())
                .description(description)
                .completionRate(completionRate)
                .initiateUserId(initiateUserId)
                .dutyUserId(dutyUserId)
                .startTime(startTime)
                .finishTime(finishTime)
                .build();
        boolean res = this.save(tblAssignment);
        if ((relationType != null) && (relationId != null)) {
            TblAssignmentRelation tblAssignmentRelation = TblAssignmentRelation.builder()
                    .assignmentId(tblAssignment.getPkid())
                    .relationId(relationId)
                    .relationType(relationType)
                    .build();
            tblAssignmentRelationService.save(tblAssignmentRelation);
        }
        List<TblAssignmentNode> assignmentNodeList = new ArrayList<>();
        for (String userId : execUserId) {
            TblAssignmentNode tblAssignmentNode = TblAssignmentNode.builder()
                    .assignmentId(tblAssignment.getPkid())
                    .status(0)
                    .build();
            assignmentNodeList.add(tblAssignmentNode);
            tblAssignmentNodeService.save(tblAssignmentNode);
            TblAssignmentNodeExecute tblAssignmentNodeExecute = TblAssignmentNodeExecute.builder()
                    .executeUserId(userId)
                    .assignmentNodeId(tblAssignmentNode.getPkid())
                    .completeStatus(2)
                    .build();
            tblAssignmentNodeExecuteService.save(tblAssignmentNodeExecute);
        }

        //任务类型
        if (relationType.equals(2)) {
//            TblWorkflowRelation tblWorkflowRelation = TblWorkflowRelation.builder()
//                    .relationId(relationId)
//                    .relationType(WorkflowRelationTypeEnum.TOPIC_ID.getValue())
//                    .build();
            List<TblWorkflowRelation> relations = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                    .eq(TblWorkflowRelation::getRelationId, relationId)
                    .eq(TblWorkflowRelation::getRelationType, WorkflowRelationTypeEnum.TOPIC_ID.getValue()));
            if (!relations.isEmpty()) {
                String workflowId = relations.get(0).getWorkflowId();
                workflowId = copyAllWorkflow(workflowId, relations.get(0));
                List<TblWorkflowNode> workflowNodes = tblWorkflowNodeService.selectWorkflowNodeByWorkflowId(workflowId);
                tblWorkflowNodeService.setAllAssigmentApprovalUser(workflowNodes, params);
                for (TblWorkflowNode tblWorkflowNode : workflowNodes) {
                    if (tblWorkflowNode.getWorkflowNodeAction().equals(WorkflowNodeActionEnum.APPROVE.getValue())) {
                        String approvalUsers = tblWorkflowNodeService.getById(tblWorkflowNode.getPkid()).getWorkflowNodeUser();
                        if (!approvalUsers.isEmpty()) {
                            JSONArray jsonArray = JSON.parseArray(approvalUsers);
                            if (!jsonArray.isEmpty()) {
                                TblWorkflowApproval tblWorkflowApproval = TblWorkflowApproval.builder()
                                        .workflowId(workflowId)
                                        .workflowNodeId(tblWorkflowNode.getPkid())
                                        .workflowApprovalStatus(WorkflowApprovalStatusEnum.PENDING.getValue())
                                        .approvalUser(approvalUsers)
                                        .build();
                                tblWorkflowApprovalService.save(tblWorkflowApproval);
                                //添加任务与审批的关联
                                TblAssignmentRelation relation = TblAssignmentRelation.builder()
                                        .assignmentId(tblAssignment.getPkid())
                                        .relationId(tblWorkflowApproval.getPkid())
                                        .relationType(AssignmentRelationTypeEnum.APPROVAL.getValue())
                                        .build();
                                tblAssignmentRelationService.save(relation);
                                tblAssignment.setStatus(AssignmentStatusEnum.PENDING_APPROVAL.getValue());
                                this.updateById(tblAssignment);
                                break;
                            }
                        }
                    }
                }
            }
        }
        if (relationType.equals(6)) {
            TaskTopic taskTopic = taskTopicService.getById(relationId);
            if (!taskTopic.getStatus().equals(TaskTopicStatusEnum.audit.getValue())) {
//                TaskTopicTemplateRel taskTopicTemplateRel = TaskTopicTemplateRel.builder()
//                        .taskTopicId(taskTopic.getPkid())
//                        .build();
                List<TaskTopicTemplateRel> topicTemplateRels = taskTopicTemplateRelService.list(new LambdaQueryWrapperX<TaskTopicTemplateRel>()
                        .eq(TaskTopicTemplateRel::getTaskTopicId, taskTopic.getPkid()));
                TaskTopicDTO param = new TaskTopicDTO();
                param.setMeetingTemplateId(topicTemplateRels.get(0).getTemplateId());
                boolean isApproval = createAllFlow(taskTopic, topicTemplateRels.get(0).getTemplateId(), param);
                if (isApproval) {
                    taskTopic.setStatus(TaskTopicStatusEnum.audit.getValue());
                    taskTopicService.updateById(taskTopic);
                }
            }
        }
        return new ResultBean(res);
    }

    @Override
    public TblAssignment queryTblAssignmentById(String id) {
        return tblAssignmentMapper.queryTblAssignmentById(id);
    }

    private String copyAllWorkflow(String workflowId, TblWorkflowRelation relation) {
        TblWorkflowManage tblWorkflowManage = tblWorkflowManageService.getById(workflowId);
//        TblWorkflowNode tblWorkflowNode = TblWorkflowNode.builder()
//                .workflowId(workflowId)
//                .build();
        tblWorkflowManage.setPkid(null);
        tblWorkflowManageService.save(tblWorkflowManage);
        relation.setPkid(null);
        relation.setWorkflowId(tblWorkflowManage.getPkid());
        tblWorkflowRelationService.save(relation);
        List<TblWorkflowNode> workflowNodes = tblWorkflowNodeService.list(new LambdaQueryWrapper<TblWorkflowNode>()
                .eq(TblWorkflowNode::getWorkflowId, workflowId));
        for (TblWorkflowNode node : workflowNodes) {
            node.setPkid(null);
            node.setWorkflowId(tblWorkflowManage.getPkid());
            tblWorkflowNodeService.save(node);
        }

        return tblWorkflowManage.getPkid();
    }


    @Override
    public void delete(Set<String> ids) {

        if (CollUtil.isEmpty(ids)) {
            return;
        }

        super.removeByIds(ids);
//        tblAssignmentRelationService.deleteByFieldValues(TblAssignmentRelation.Fields.assignmentId, ids);
        tblAssignmentRelationService.remove(new LambdaQueryWrapperX<TblAssignmentRelation>()
                .in(TblAssignmentRelation::getAssignmentId, ids));
//        List<TblAssignmentNode> assignmentNodeList = tblAssignmentNodeService.findByFieldValues(TblAssignmentNode.Fields.assignmentId, ids);
        List<TblAssignmentNode> assignmentNodeList = tblAssignmentNodeService.list(new LambdaQueryWrapperX<TblAssignmentNode>()
                .in(TblAssignmentNode::getAssignmentId, ids));
        Set<String> tblAssignmentNodeIds = assignmentNodeList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
//        tblAssignmentNodeService.deleteByIds(TblAssignmentNode.class, tblAssignmentNodeIds);
        tblAssignmentNodeService.removeByIds(tblAssignmentNodeIds);

//        List<TblAssignmentNodeExecute> assignmentNodeExecuteList = tblAssignmentNodeExecuteService.findByFieldValues(TblAssignmentNodeExecute.Fields.assignmentNodeId, tblAssignmentNodeIds);
        List<TblAssignmentNodeExecute> assignmentNodeExecuteList = tblAssignmentNodeExecuteService.list(new LambdaQueryWrapperX<TblAssignmentNodeExecute>()
                .inIfPresent(TblAssignmentNodeExecute::getAssignmentNodeId, tblAssignmentNodeIds));
        Set<String> assignmentNodeExecuteIds = assignmentNodeExecuteList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
//        tblAssignmentNodeExecuteService.deleteByIds(TblAssignmentNodeExecute.class, assignmentNodeExecuteIds);
        tblAssignmentNodeExecuteService.removeByIds(assignmentNodeExecuteIds);

//        tblAssignmentNodeExecuteRecordService.deleteByFieldValues(TblAssignmentNodeExecuteRecord.Fields.nodeExecuteId, assignmentNodeExecuteIds);
        tblAssignmentNodeExecuteRecordService.remove(new LambdaQueryWrapperX<TblAssignmentNodeExecuteRecord>()
                .inIfPresent(TblAssignmentNodeExecuteRecord::getNodeExecuteId, assignmentNodeExecuteIds));
    }

    private boolean createAllFlow(TaskTopic taskTopic, String meetingTemplateId, TaskTopicDTO params) {
        boolean status = false;
//        TblWorkflowRelation tblWorkflowRelation = TblWorkflowRelation.builder()
//                .relationType(WorkflowRelationTypeEnum.MEETING_TEMPLATE_ID.getValue())
//                .relationId(meetingTemplateId)
//                .build();
        List<TblWorkflowRelation> list = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                .eq(TblWorkflowRelation::getRelationType, WorkflowRelationTypeEnum.MEETING_TEMPLATE_ID.getValue())
                .eq(TblWorkflowRelation::getRelationId, meetingTemplateId));
        if (CollectionUtil.isNotEmpty(list)) {
            String workflowId;
            for (TblWorkflowRelation relation : list) {
                TblWorkflowManage tblWorkflowManage = tblWorkflowManageService.getById(relation.getWorkflowId());
                if (tblWorkflowManage.getWorkflowType().equals(WorkflowTypeEnum.REVIEW_PROCESS.getValue())) {
//                    TblWorkflowNode tblWorkflowNode = TblWorkflowNode.builder()
//                            .workflowId(tblWorkflowManage.getPkid())
//                            .build();
                    List<TblWorkflowNode> workflowNodes = tblWorkflowNodeService.list(new LambdaQueryWrapperX<TblWorkflowNode>()
                            .eq(TblWorkflowNode::getWorkflowId, tblWorkflowManage.getPkid()));
                    tblWorkflowManage.setPkid(null);
                    tblWorkflowManage.setCreateTime(null);
                    tblWorkflowManage.setUpdateTime(null);
                    tblWorkflowManage.setIsWorkflowTemplate(false);
                    workflowId = tblWorkflowManageService.insertAllWorkflowRelation(tblWorkflowManage, workflowNodes);
                    workflowNodes = tblWorkflowNodeService.selectWorkflowNodeByWorkflowId(workflowId);
                    tblWorkflowNodeService.setAllMeetTopicApprovalUser(workflowNodes, taskTopic, params);
                    for (TblWorkflowNode node : workflowNodes) {
                        if (node.getWorkflowNodeAction().equals(WorkflowNodeActionEnum.APPROVE.getValue())) {
                            String approvalUsers = tblWorkflowNodeService.getById(node.getPkid()).getWorkflowNodeUser();
                            if (!approvalUsers.isEmpty()) {
                                JSONArray jsonArray = JSON.parseArray(approvalUsers);
                                if (!jsonArray.isEmpty()) {
                                    TblWorkflowApproval approval = TblWorkflowApproval.builder()
                                            .workflowId(workflowId)
                                            .workflowNodeId(node.getPkid())
                                            .workflowApprovalStatus(WorkflowApprovalStatusEnum.PENDING.getValue())
                                            .approvalUser(approvalUsers)
                                            .build();
//                                    tblWorkflowApprovalService.saveSelect(approval);
                                    tblWorkflowApprovalService.save(approval);
                                    status = true;
                                    break;
                                }
                            }
                        }
                    }

                    if (tblWorkflowManage.getWorkflowType().equals(WorkflowTypeEnum.REVIEW_PROCESS.getValue())) {
                        TblWorkflowRelation workflowRelation = TblWorkflowRelation.builder()
                                .workflowId(workflowId)
                                .relationId(taskTopic.getPkid())
                                .relationType(WorkflowRelationTypeEnum.TASK_TOPIC_ID.getValue())
                                .build();
                        tblWorkflowRelationService.save(workflowRelation);
                    }
                }
            }
        }
        return status;
    }

}
