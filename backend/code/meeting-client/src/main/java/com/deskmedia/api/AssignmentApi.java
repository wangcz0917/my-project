package com.deskmedia.api;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.api.response.*;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.assignment.entity.*;
import com.deskmedia.business.assignment.mapper.TblAssignmentMapper;
import com.deskmedia.business.assignment.service.*;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.enumer.AssignmentRelationTypeEnum;
import com.deskmedia.enumer.AssignmentStatusEnum;
import com.deskmedia.scheduler.task.Task;

import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/assignment")
public class AssignmentApi extends BaseApi {

    @Autowired
    private TblAssignmentService tblAssignmentService;
    @Autowired
    private TblAssignmentNodeService tblAssignmentNodeService;
    @Autowired
    private TblAssignmentNodeExecuteService tblAssignmentNodeExecuteService;
    @Autowired
    private TblAssignmentRelationService tblAssignmentRelationService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private TblAssignmentNodeExecuteRecordService tblAssignmentNodeExecuteRecordService;
    @Autowired
    private Task task;
    @Autowired
    private TblAssignmentMapper tblAssignmentMapper;

    /**
     * 查询任务列表
     *
     * @param params
     * @return
     */
    @PostMapping("/getAssignmentList")
    public ResultBean getAssignmentList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo") == 0 ? 1 : params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize") == 0 ? 10 : params.getIntValue("pageSize");
        TblAssignment tblAssignment = TblAssignment.builder().build();
        Integer type = params.getInteger("type");
        Integer status = params.getInteger("status");
        String initiateUserId = params.getString("initiateUserId");
        String dutyUserId = params.getString("dutyUserId");
        if (dutyUserId == null) {
            dutyUserId = initiateUserId;
        }
        String executeUserId = params.getString("executeUserId");
        Integer assignmentRelationType = params.getInteger("assignmentRelationType");
        String keyword = params.getString("keyword");
        tblAssignment.setType(type);
        tblAssignment.setInitiateUserId(initiateUserId);
        tblAssignment.setDutyUserId(dutyUserId);
        tblAssignment.setExecuteUserId(executeUserId);
        tblAssignment.setStatus(status);
        tblAssignment.setNotStatus(0);
        tblAssignment.setKeyword(keyword);
        if (assignmentRelationType != null) {
            tblAssignment.setAssignmentRelationType(assignmentRelationType);
        } else {
            tblAssignment.setAssignmentRelationType(2);
        }

        //超管看到全部
        if (getCurrentUser() != null) {
            String userId = getCurrentUser().getPkid();
            if (!"1".equals(userId)) {
                tblAssignment.setInitiateUserId(initiateUserId);
                tblAssignment.setDutyUserId(dutyUserId);
                tblAssignment.setExecuteUserId(executeUserId);
            }
        }
        IPage<TblAssignment> page = new Page<>(pageNo, pageSize);
        IPage<TblAssignment> assignmentList = tblAssignmentService.queryPageByTblAssignment(page, tblAssignment);
        assignmentList.convert(AssignmentListResponse::entityTo);
        return ok(assignmentList);
    }

    @PostMapping("/getAssignment")
    public ResultBean getAssignment(@RequestBody JSONObject params) {
        String assignmentId = params.getString("assignmentId");
        TblAssignment tblAssignment = TblAssignment.builder().build();
        Integer type = params.getInteger("type");
        String initiateUserId = params.getString("initiateUserId");
        String dutyUserId = params.getString("dutyUserId");
        String executeUserId = params.getString("executeUserId");
        String userId = getCurrentUser().getPkid();
        //超管看到全部
        if (!"1".equals(userId)) {
            tblAssignment.setInitiateUserId(initiateUserId);
            tblAssignment.setDutyUserId(dutyUserId);
            tblAssignment.setExecuteUserId(executeUserId);
        }
        tblAssignment.setPkid(assignmentId);
        tblAssignment.setType(type);
        tblAssignment.setAssignmentRelationType(2);
        List<TblAssignment> assignmentList = tblAssignmentService.queryListByTblAssignment(tblAssignment);
        List<AssignmentListResponse> assignmentListResponses = AssignmentListResponse.entityTo(assignmentList);
        return new ResultBean(assignmentListResponses);
    }

    /**
     * 查询任务节点列表,包括任务执行
     *
     * @param params
     * @return
     */
    @PostMapping("/getAssignmentNodeList")
    public ResultBean getAssignmentNodeList(@RequestBody JSONObject params) {
        String assignmentId = params.getString("assignmentId");
        Integer status = params.getInteger("status");
        //获取登陆用户id
        String executeUserId = null;
        if (getCurrentUser() != null) {
            String userId = getCurrentUser().getPkid();
            if (!userId.equals("1")) {
                TblAssignment tblAssignment = tblAssignmentService.getById(assignmentId);
                String initiateUserId = tblAssignment.getInitiateUserId();
                String dutyUserId = tblAssignment.getDutyUserId();
                if ((!userId.equals(initiateUserId)) && (!userId.equals(dutyUserId))) {
                    executeUserId = userId;
                }
            }
        }
        //获取所属议题
//        TblAssignmentRelation tblAssignmentRelation = TblAssignmentRelation.builder()
//                .relationType(AssignmentRelationTypeEnum.TOPIC.getValue())
//                .assignmentId(assignmentId)
//                .build();
        List<TblAssignmentRelation> relations = tblAssignmentRelationService.list(new LambdaQueryWrapperX<TblAssignmentRelation>()
                .eq(TblAssignmentRelation::getRelationType, AssignmentRelationTypeEnum.TOPIC.getValue())
                .eq(TblAssignmentRelation::getAssignmentId, assignmentId));
        String topicName = null;
        String topicId = null;
        if (CollectionUtil.isNotEmpty(relations)) {
            MeetingTopic meetingTopic = meetingTopicService.getById(relations.get(0).getRelationId());
            topicName = meetingTopic.getTitle();
            topicId = meetingTopic.getPkid();
        }
        TblAssignment tblAssignment = tblAssignmentService.queryTblAssignmentById(assignmentId);
        String initiateUserName = tblAssignment.getInitiateUserName();
        String dutyUserName = tblAssignment.getDutyUserName();
        String dutyUserId = tblAssignment.getDutyUserId();

//        TblAssignmentNode tblAssignmentNode = TblAssignmentNode.builder()
//                .assignmentId(assignmentId)
//                .status(status)
//                .build();
        List<TblAssignmentNode> assignmentNodeList = tblAssignmentNodeService.list(new LambdaQueryWrapperX<TblAssignmentNode>()
                .eq(TblAssignmentNode::getAssignmentId, assignmentId)
                .eq(status !=null ,TblAssignmentNode::getStatus, status));
        List<TblAssignmentNode> nodeList = new ArrayList<>();
        Integer rate = tblAssignmentService.getById(assignmentId).getCompletionRate();
        for (TblAssignmentNode assignmentNode : assignmentNodeList) {
            TblAssignmentNodeExecute tblAssignmentNodeExecute = TblAssignmentNodeExecute.builder()
                    .assignmentNodeId(assignmentNode.getPkid())
                    .build();
            List<TblAssignmentNodeExecute> assignmentNodeExecutes = tblAssignmentNodeExecuteService.queryListByTblAssignmentNodeExecuteService(tblAssignmentNodeExecute);
            assignmentNode.setTblAssignmentNodeExecuteList(assignmentNodeExecutes);
            assignmentNode.setAssignmentCompletionRate(rate);
            assignmentNode.setDutyUserName(dutyUserName);
            assignmentNode.setInitiateUserName(initiateUserName);
            assignmentNode.setDutyUserId(dutyUserId);
            assignmentNode.setTopicName(topicName);
            assignmentNode.setTopicId(topicId);
            if (executeUserId != null) {
                if (CollectionUtil.isNotEmpty(assignmentNodeExecutes)) {
                    if (assignmentNodeExecutes.get(0).getExecuteUserId().equals(executeUserId)) {
                        nodeList.add(assignmentNode);
                    }
                }
            } else {
                nodeList.add(assignmentNode);
            }
        }
        return ok(AssignmentNodeListResponse.entityTo(nodeList));
    }

    /**
     * 获取任务执行详情
     *
     * @param params
     * @return
     */
    @PostMapping("/getAssignmentNodeExecute")
    public ResultBean getAssignmentNodeExecute(@RequestBody JSONObject params) {
        String pkid = params.getString("assignmentNodeExecuteId");
        TblAssignmentNodeExecute tblAssignmentNodeExecute = tblAssignmentNodeExecuteService.queryTblAssignmentNodeExecuteByPkid(pkid);
//        TblAssignmentNodeExecuteRecord assignmentNodeExecuteRecord = TblAssignmentNodeExecuteRecord.builder()
//                .nodeExecuteId(pkid)
//                .build();
        List<TblAssignmentNodeExecuteRecord> executeRecordList = tblAssignmentNodeExecuteRecordService.list(new LambdaQueryWrapperX<TblAssignmentNodeExecuteRecord>()
                .eq(TblAssignmentNodeExecuteRecord::getNodeExecuteId, pkid));
        if (tblAssignmentNodeExecute != null) {
            tblAssignmentNodeExecute.setTblAssignmentNodeExecuteRecordList(executeRecordList);
        }
        return ok(AssignmentNodeExecuteListNewResponse.entityTo(tblAssignmentNodeExecute));
    }

    /**
     * 修改任务执行
     *
     * @param params
     * @returna
     */
    @PostMapping("/modifyAssignmentNodeExecute")
    public ResultBean modifyAssignmentNodeExecute(@RequestBody JSONObject params) {
        TblAssignmentNodeExecute tblAssignmentNodeExecute = null;
        TblAssignmentNodeExecuteRecord executeRecord = null;
        try {
            tblAssignmentNodeExecute = JSON.parseObject(params.getString("assignmentNodeExecute"), TblAssignmentNodeExecute.class);
            executeRecord = JSON.parseObject(params.getString("assignmentNodeExecuteRecord"), TblAssignmentNodeExecuteRecord.class);

        } catch (Exception e) {
            return new ResultBean().fail("参数错误");
        }
        if (tblAssignmentNodeExecute != null) {
            tblAssignmentNodeExecuteService.updateById(tblAssignmentNodeExecute);
        }
        if (executeRecord != null) {
            executeRecord.setPkid(null);
            tblAssignmentNodeExecuteRecordService.save(executeRecord);
        }
        if (tblAssignmentNodeExecute.getCompleteStatus().equals(1)) {
            TblAssignmentNode tblAssignmentNode = TblAssignmentNode.builder()
                    .status(1)
                    .build();
            tblAssignmentNode.setPkid(tblAssignmentNodeExecute.getAssignmentNodeId());
            tblAssignmentNodeService.updateById(tblAssignmentNode);
            tblAssignmentNode = tblAssignmentNodeService.getById(tblAssignmentNodeExecute.getAssignmentNodeId());
            String assignmentId = tblAssignmentNode.getAssignmentId();
            TblAssignment assignment = tblAssignmentService.getById(assignmentId);
            if (assignment != null) {
                if (assignment.getCompletionRate() != null) {
                    if (100 != assignment.getCompletionRate()) {
                        Integer rate = tblAssignmentNodeService.getAssignmentCompletionRate(assignmentId);
                        assignment.setCompletionRate(rate);
                        if (rate == 100) {
                            assignment.setStatus(AssignmentStatusEnum.COMPLETED.getValue());
                        }
                    }
                    tblAssignmentService.updateById(assignment);
                } else {
                    Integer rate = tblAssignmentNodeService.getAssignmentCompletionRate(assignmentId);
                    assignment.setCompletionRate(rate);
                    if (rate == 100) {
                        assignment.setStatus(AssignmentStatusEnum.COMPLETED.getValue());
                    }
                    tblAssignmentService.updateById(assignment);
                }

            }

        } else if (tblAssignmentNodeExecute.getCompleteStatus().equals(2)) {
            TblAssignmentNode tblAssignmentNode = tblAssignmentNodeService.getById(tblAssignmentNodeExecute.getAssignmentNodeId());
            String assignmentId = tblAssignmentNode.getAssignmentId();
            Integer rate = tblAssignmentNodeService.getAssignmentCompletionRate(assignmentId);
            TblAssignment assignment = tblAssignmentService.getById(assignmentId);
            assignment.setCompletionRate(rate);
            tblAssignmentService.updateById(assignment);
        }
        return ok();
    }

    /**
     * 通过审批id来获取任务详情
     *
     * @param params
     * @return
     */
    @PostMapping("getAssignmentByApprovalId")
    public ResultBean getAssignmentByApprovalId(@RequestBody JSONObject params) {
        String approvalId = params.getString("approvalId");
//        TblAssignmentRelation tblAssignmentRelation = TblAssignmentRelation.builder()
//                .relationType(AssignmentRelationTypeEnum.APPROVAL.getValue())
//                .relationId(approvalId)
//                .build();
        List<TblAssignmentRelation> relations = tblAssignmentRelationService.list(new LambdaQueryWrapperX<TblAssignmentRelation>()
                .eq(TblAssignmentRelation::getRelationType, AssignmentRelationTypeEnum.APPROVAL.getValue())
                .eq(TblAssignmentRelation::getRelationId, approvalId));
        TblAssignment assignment = null;
        if (CollectionUtil.isNotEmpty(relations)) {
            assignment = tblAssignmentService.getById(relations.get(0).getAssignmentId());
            List<String> userNameList = tblAssignmentNodeService.getAssignmentNodeUserName(assignment.getPkid());
            assignment.setExecuteUserName(userNameList);
        }
        return ok(AssignmentListNewResponse.entityTo(assignment));
    }

    @PostMapping("/addAssignment")
    public ResultBean addAssignment(@RequestBody JSONObject params) {
        return tblAssignmentService.addTblAssignment(params);
    }

    /**
     * 通过topic来获取任务详情
     *
     * @param params
     * @return
     */
    @PostMapping("getAssignmentByTaskTopicId")
    public ResultBean getAssignmentByTaskTopicId(@RequestBody JSONObject params) {
        String taskTopicId = params.getString("taskTopicId");
//        TblAssignmentRelation tblAssignmentRelation = TblAssignmentRelation.builder()
//                .relationId(taskTopicId)
//                .relationType(6)
//                .build();
        List<TblAssignmentRelation> relations = tblAssignmentRelationService.list(new LambdaQueryWrapperX<TblAssignmentRelation>()
                .eq(TblAssignmentRelation::getRelationId, taskTopicId)
                .eq(TblAssignmentRelation::getRelationType, 6));
        List<TblAssignment> assignmentList = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(relations)) {
            for (TblAssignmentRelation relation : relations) {
                //超管看到全部
                TblAssignment tblAssignment = TblAssignment.builder().build();
                tblAssignment.setPkid(relation.getAssignmentId());
                // 当前登录人员id
                String userId = getCurrentUser().getPkid();
                tblAssignment.setAssignmentRelationType(6);
                if (!"1".equals(userId)) {
                    tblAssignment.setInitiateUserId(userId);
                    tblAssignment.setDutyUserId(userId);
                    tblAssignment.setExecuteUserId(userId);
                }
                assignmentList.addAll(tblAssignmentService.queryListByTblAssignment(tblAssignment));
            }
        }
        return new ResultBean(assignmentList);
    }

    /**
     * 通过topic来获取任务详情
     *
     * @param params
     * @return
     */
    @PostMapping("getAssignmentByTopicId")
    public ResultBean getAssignmentByTopicId(@RequestBody JSONObject params) {
        String meetingTopicId = params.getString("meetingTopicId");
//        TblAssignmentRelation tblAssignmentRelation = TblAssignmentRelation.builder()
//                .relationId(meetingTopicId)
//                .build();
        List<TblAssignmentRelation> relations = tblAssignmentRelationService.list(new LambdaQueryWrapperX<TblAssignmentRelation>()
                .eq(TblAssignmentRelation::getRelationId, meetingTopicId));
        List<TblAssignment> assignmentList = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(relations)) {
            for (TblAssignmentRelation relation : relations) {
                //超管看到全部
                TblAssignment tblAssignment = TblAssignment.builder().build();
                tblAssignment.setPkid(relation.getAssignmentId());
                String userId = getCurrentUser().getPkid();
                tblAssignment.setAssignmentRelationType(2);
                if (!"1".equals(userId)) {
                    tblAssignment.setInitiateUserId(userId);
                    tblAssignment.setDutyUserId(userId);
                    tblAssignment.setExecuteUserId(userId);
                }
                assignmentList.addAll(tblAssignmentService.queryListByTblAssignment(tblAssignment));
            }
        }
        return new ResultBean(assignmentList);
    }
}
