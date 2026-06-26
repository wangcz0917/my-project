package com.deskmedia.business.workflow.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import com.deskmedia.business.workflow.entity.TblWorkflowManage;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import com.deskmedia.business.workflow.mapper.TblWorkflowRelationMapper;
import com.deskmedia.business.workflow.service.TblWorkflowApprovalService;
import com.deskmedia.business.workflow.service.TblWorkflowManageService;
import com.deskmedia.business.workflow.service.TblWorkflowNodeService;
import com.deskmedia.business.workflow.service.TblWorkflowRelationService;
import com.deskmedia.enumer.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 流程关联表 服务实现类
 * </p>
 *
 * @author lyk
 * @since 2023-12-04
 */
@Service
public class TblWorkflowRelationServiceImpl extends BaseServiceImpl<TblWorkflowRelationMapper, TblWorkflowRelation> implements TblWorkflowRelationService {

    @Autowired
    private TblWorkflowRelationMapper tblWorkflowRelationMapper;
    @Autowired
    private TblWorkflowManageService tblWorkflowManageService;
    @Autowired
    private TblWorkflowNodeService tblWorkflowNodeService;
    @Autowired
    private TblWorkflowApprovalService tblWorkflowApprovalService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Override
    public List<TblWorkflowRelation> getListByTblWorkflowRelation(TblWorkflowRelation tblWorkflowRelation) {
        return tblWorkflowRelationMapper.getListByTblWorkflowRelation(tblWorkflowRelation);
    }

    @Override
    public void deleteALLByRelationId(String workflowRelationId) {
        List<TblWorkflowRelation> tblWorkflowRelationList = this.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                .eq(TblWorkflowRelation::getRelationId, workflowRelationId));
        for (TblWorkflowRelation relation : tblWorkflowRelationList) {
            TblWorkflowManage tblWorkflowManage = tblWorkflowManageService.getById(relation.getWorkflowId());
            tblWorkflowApprovalService.remove(new LambdaQueryWrapperX<TblWorkflowApproval>()
                    .eq(TblWorkflowApproval::getWorkflowId, tblWorkflowManage.getPkid()));
            this.removeById(relation);
        }
    }


    @Override
    public TblWorkflowManage createMeetingWorkFlow(Meeting meeting) {

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("relationType", WorkflowRelationTypeEnum.MEETING_ID.getValue());
        queryParams.put("workflowType", String.valueOf(WorkflowTypeEnum.MEETING_PROCESS.getValue()));
        queryParams.put("relationId", meeting.getPkid());
        Integer encryptLevel = meeting.getEncryptLevel();
        TblWorkflowRelation meetingWorkflowRelation = tblWorkflowRelationMapper.findListByParams(queryParams).stream().findAny().orElse(null);
        TblWorkflowRelation meetingTemplateWorkflowRelation = null;
        TblWorkflowManage meetingWorkflowManage = null;
        String businessId = meeting.getTenantId();
        String isEnableMeetingSecretLevel = "0";
        //List<ParamConfigBusiness> paramConfigBusinessList = paramConfigBusinessService.findList(businessId, Collections.singletonList("ENABLE_MEETING_SECRET_LEVEL"));
        Set<String> set = new HashSet<>();
        set.add("SYSTEM_LEVEL_SWITCH");
        List<ParamConfigSystem> paramConfigSystemList = paramConfigSystemService.findList(set);

        if (CollectionUtil.isNotEmpty(paramConfigSystemList)){
            if (paramConfigSystemList.get(0).getConfigValue().equals("true")){
                isEnableMeetingSecretLevel = "1";
            }
        }
        //将会议模板关联的会议流程作为当前会议的流程
        if (meetingWorkflowRelation == null) {
            queryParams.put("workflowType", String.valueOf(WorkflowTypeEnum.MEETING_PROCESS.getValue()));
            queryParams.put("relationType", WorkflowRelationTypeEnum.MEETING_TEMPLATE_ID.getValue());
            queryParams.put("relationId", meeting.getMeetingTemplateId());
            meetingTemplateWorkflowRelation = tblWorkflowRelationMapper.findListByParams(queryParams).stream().findAny().orElse(null);

            if (meetingTemplateWorkflowRelation != null) {
                meetingWorkflowManage = tblWorkflowManageService.getById(meetingTemplateWorkflowRelation.getWorkflowId());
//                TblWorkflowNode tblWorkflowNode = TblWorkflowNode.builder().workflowId(meetingWorkflowManage.getPkid()).build();
                List<TblWorkflowNode> workflowNodes = tblWorkflowNodeService.list(new LambdaQueryWrapperX<TblWorkflowNode>()
                        .eq(TblWorkflowNode::getWorkflowId, meetingWorkflowManage.getPkid()));
                meetingWorkflowManage.setPkid(null);
                meetingWorkflowManage.setCreateTime(null);
                meetingWorkflowManage.setUpdateTime(null);
                meetingWorkflowManage.setIsWorkflowTemplate(false);
                String workflowId = tblWorkflowManageService.insertAllWorkflowRelation(meetingWorkflowManage, workflowNodes);
                meetingWorkflowRelation = TblWorkflowRelation.builder().workflowId(workflowId).relationId(meeting.getPkid()).relationType(WorkflowRelationTypeEnum.MEETING_ID.getValue()).build();
                super.save(meetingWorkflowRelation);
            }
        } else {
            if (meeting.getStatus().equals(MeetingStatus.SHJJ.getValue())) {
                String workflowId = meetingWorkflowRelation.getWorkflowId();
                List<TblWorkflowNode> nodeList = tblWorkflowNodeService.selectWorkflowNodeByWorkflowId(workflowId);
                if (CollectionUtil.isNotEmpty(nodeList) && !"0".equals(isEnableMeetingSecretLevel) && encryptLevel != null) {
                    boolean hasDuplicates = nodeList.stream()
                            .collect(Collectors.groupingBy(TblWorkflowNode::getWorkflowNodeSequence))
                            .values()
                            .stream()
                            .anyMatch(list -> list.size() > 1);
                    if (hasDuplicates){
                        nodeList = nodeList.stream()
                                .filter(node -> !node.getWorkflowNodeAction().equals(1) || node.getWorkflowNodeBranch().equals(encryptLevel))
                                .collect(Collectors.toList());
                    }
                }else {
                    nodeList = nodeList.stream()
                            .filter(node -> !node.getWorkflowNodeAction().equals(1) || node.getWorkflowNodeBranch().equals(5))
                            .collect(Collectors.toList());
                }

                Map<String, List<TblWorkflowApproval>> nodeApprovalMap = tblWorkflowApprovalService.list(new LambdaQueryWrapperX<TblWorkflowApproval>()
                        .in(TblWorkflowApproval::getWorkflowNodeId, nodeList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()))).stream().collect(Collectors.groupingBy(TblWorkflowApproval::getWorkflowNodeId));
                for (TblWorkflowNode tblWorkflowNode : nodeList) {
                    if (tblWorkflowNode.getWorkflowNodeType() != null) {
                        tblWorkflowNode.setWorkflowNodeStatus(0);
                        tblWorkflowNodeService.updateById(tblWorkflowNode);
                    }
                    List<TblWorkflowApproval> approvalList = nodeApprovalMap.get(tblWorkflowNode.getPkid());
                    if (CollUtil.isNotEmpty(approvalList)) {
                        TblWorkflowApproval tblWorkflowApproval = approvalList.get(0);
                        tblWorkflowApproval.setWorkflowApprovalStatus(1);
                        tblWorkflowApproval.setWorkflowApprovalOpinion(null);
                        tblWorkflowApproval.setCreateTime(new Date());
                        tblWorkflowApproval.setUpdateTime(new Date());
                        tblWorkflowApprovalService.updateById(tblWorkflowApproval);
                    }

                }
                meetingWorkflowManage = new TblWorkflowManage();
                meetingWorkflowManage.setPkid(meetingWorkflowRelation.getWorkflowId());
            }
        }

        //流程包含需要处理的节点
        boolean containPendingNode = true;

        if (meetingWorkflowManage != null) {

            //将原审核记录删除
            if(BaseEntity.validPrimaryKey(meetingWorkflowManage.getPkid())){
                tblWorkflowApprovalService.remove(new LambdaQueryWrapperX<TblWorkflowApproval>()
                        .eq(TblWorkflowApproval::getWorkflowId, meetingWorkflowManage.getPkid()));
            }

            //若流程节点存在多审批，按顺序取第一个审批
            List<TblWorkflowNode> workflowNodes = tblWorkflowNodeService.selectWorkflowNodeByWorkflowId(meetingWorkflowRelation.getWorkflowId());
            if (CollectionUtil.isNotEmpty(workflowNodes) && !"0".equals(isEnableMeetingSecretLevel) && encryptLevel != null) {
                boolean hasDuplicates = workflowNodes.stream()
                        .collect(Collectors.groupingBy(TblWorkflowNode::getWorkflowNodeSequence))
                        .values()
                        .stream()
                        .anyMatch(list -> list.size() > 1);
                if (hasDuplicates){
                    workflowNodes = workflowNodes.stream()
                            .filter(node -> !node.getWorkflowNodeAction().equals(1) || node.getWorkflowNodeBranch().equals(encryptLevel))
                            .collect(Collectors.toList());
                }
            }else {
                workflowNodes = workflowNodes.stream()
                        .filter(node -> !node.getWorkflowNodeAction().equals(1) || node.getWorkflowNodeBranch().equals(5))
                        .collect(Collectors.toList());
            }
            //把全部审批人放入node节点
            JSONObject unmeaningParams = new JSONObject();
            tblWorkflowNodeService.setAllMeetingApprovalUser(workflowNodes, unmeaningParams, meeting);
            for (TblWorkflowNode workflowNode : workflowNodes) {
                if (workflowNode.getWorkflowNodeSequence().equals(0)) {
                    //此处修改节点状态，然后进行通知
                    workflowNode.setWorkflowNodeStatus(WorkflowNodeStatusEnum.PROCESSED.getValue());
                    tblWorkflowNodeService.updateById(workflowNode);
                }
                if (workflowNode.getWorkflowNodeAction().equals(WorkflowNodeActionEnum.APPROVE.getValue())) {
                    String approvalUsers = tblWorkflowNodeService.getById(workflowNode.getPkid()).getWorkflowNodeUser();
                    if (!approvalUsers.isEmpty()) {
                        JSONArray jsonArray = JSON.parseArray(approvalUsers);
                        if (!jsonArray.isEmpty()) {
                            TblWorkflowApproval tblWorkflowApproval = TblWorkflowApproval.builder()
                                    .workflowNodeId(workflowNode.getPkid())
                                    .workflowId(meetingWorkflowRelation.getWorkflowId())
                                    .workflowApprovalStatus(WorkflowApprovalStatusEnum.PENDING.getValue())
                                    .approvalUser(approvalUsers)
                                    .build();
                            tblWorkflowApprovalService.save(tblWorkflowApproval);
                            break;
                        }
                    }

                    //无人处理的节点直接通过 此处修改节点状态
                    workflowNode.setWorkflowNodeStatus(WorkflowNodeStatusEnum.PROCESSED.getValue());
                    tblWorkflowNodeService.updateById(workflowNode);
                }
            }

            //包含任意一个待处理的节点
            //TblWorkflowNode anyPendingNode = workflowNodes.stream().filter(e -> WorkflowNodeStatusEnum.PENDING.getValue().equals(e.getWorkflowNodeStatus())).findAny().orElse(null);
            TblWorkflowNode anyPendingNode = workflowNodes.stream()
                    .filter(e -> WorkflowNodeStatusEnum.PENDING.getValue().equals(e.getWorkflowNodeStatus()))
                    .filter(e -> !e.getWorkflowNodeAction().equals(WorkflowNodeActionEnum.FINISH.getValue())) // 或者 !e.isEndNode() 或其他判断条件
                    .findAny()
                    .orElse(null);
            if (anyPendingNode == null) {
                containPendingNode = false;
                for (TblWorkflowNode workflowNode : workflowNodes) {
                    //将其它类型的节点设置为已处理
                    if (workflowNode.getWorkflowNodeAction().equals(WorkflowNodeActionEnum.NOTIFY.getValue()) || workflowNode.getWorkflowNodeAction().equals(WorkflowNodeActionEnum.FINISH.getValue())) {
                        //无人处理的节点直接通过 此处修改节点状态
                        workflowNode.setWorkflowNodeStatus(WorkflowNodeStatusEnum.PROCESSED.getValue());
                        tblWorkflowNodeService.updateById(workflowNode);
                    }
                }
            }
        }

        //不包含待处理的节点
        if (!containPendingNode) {
            //将流程改为结束
            meetingWorkflowManage = tblWorkflowManageService.getById(meetingWorkflowRelation.getWorkflowId());
            meetingWorkflowManage.setWorkflowStatus(WorkflowStatusEnum.COMPLETED.getValue());
            tblWorkflowManageService.updateById(meetingWorkflowManage);
        }

        return meetingWorkflowManage;

    }

    @Override
    public void createMeetingTopicWorkFlow(Meeting meeting, MeetingTopic meetingTopic) {

    }


    @Override
    public List<TblWorkflowRelation> findListByParams(Map<String, Object> params) {
        return tblWorkflowRelationMapper.findListByParams(params);
    }
}
