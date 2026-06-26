package com.deskmedia.api.assignment;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.assignment.entity.*;
import com.deskmedia.business.assignment.service.*;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.room.entity.RoomMeeting;
import com.deskmedia.business.room.entity.RoomUserRel;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.*;


import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/assignment")
public class AssignmentApi extends BaseApi {
    @Autowired
    private TblAssignmentService tblAssignmentService;
    @Autowired
    private TblAssignmentNodeService tblAssignmentNodeService;
    @Autowired
    private TblAssignmentRelationService tblAssignmentRelationService;
    @Autowired
    private TblAssignmentNodeExecuteService tblAssignmentNodeExecuteService;
    @Autowired
    private TblAssignmentNodeExecuteRecordService tblAssignmentNodeExecuteRecordService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private UserService userService;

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
        String executeUserId = params.getString("executeUserId");
        Integer assignmentRelationType = params.getInteger("assignmentRelationType");
        tblAssignment.setType(type);
        tblAssignment.setInitiateUserId(initiateUserId);
        tblAssignment.setDutyUserId(dutyUserId);
        tblAssignment.setExecuteUserId(executeUserId);
        tblAssignment.setStatus(status);
        tblAssignment.setNotStatus(0);
        if (assignmentRelationType != null) {
            tblAssignment.setAssignmentRelationType(assignmentRelationType);
        } else {
            tblAssignment.setAssignmentRelationType(2);
        }

        //超管看到全部
        String userId = currSysUser().getPkid();
        if (!"1".equals(userId)) {
            tblAssignment.setInitiateUserId(initiateUserId);
            tblAssignment.setDutyUserId(dutyUserId);
            tblAssignment.setExecuteUserId(executeUserId);
        }
        IPage<TblAssignment> page = new Page<>(pageNo, pageSize);
        IPage<TblAssignment> assignmentList = tblAssignmentService.queryPageByTblAssignment(page, tblAssignment);
        return new ResultBean(assignmentList);
    }

    @PostMapping("/getAssignment")
    public ResultBean getAssignment(@RequestBody JSONObject params) {
        String assignmentId = params.getString("assignmentId");
        TblAssignment tblAssignment = TblAssignment.builder().build();
        Integer type = params.getInteger("type");
        String initiateUserId = params.getString("initiateUserId");
        String dutyUserId = params.getString("dutyUserId");
        String executeUserId = params.getString("executeUserId");
        String userId = currSysUser().getPkid();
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
        return new ResultBean(assignmentList);
    }

    /**
     * 添加任务
     *
     * @param params
     * @return
     */
    @PostMapping("/addAssignment")
    public ResultBean addAssignment(@RequestBody JSONObject params) {
        return tblAssignmentService.addTblAssignment(params);
    }

    /**
     * 修改任务，只修改任务
     *
     * @param params
     * @return
     */
    @PostMapping("/modifyAssignment")
    public ResultBean modifyAssignment(@RequestBody JSONObject params) {
        String pkid = params.getString("pkid");
        String title = params.getString("title");
        Integer type = params.getInteger("type");
        String description = params.getString("description");
        Integer completionRate = params.getInteger("completionRate");
        String initiateUserId = params.getString("initiateUserId");
        String dutyUserId = params.getString("dutyUserId");
        Date startTime = params.getDate("startTime");
        TblAssignment tblAssignment = TblAssignment.builder()
                .title(title)
                .type(type)
                .description(description)
                .completionRate(completionRate)
                .initiateUserId(initiateUserId)
                .dutyUserId(dutyUserId)
                .startTime(startTime)
                .build();
        tblAssignment.setPkid(pkid);
        boolean res = tblAssignmentService.updateById(tblAssignment);
        //修改节点人数
        JSONArray jsonArray = params.getJSONArray("execUserIds");
        List<String> userIds = jsonArray.toJavaList(String.class);
        //原本节点人数
        String assignmentId = tblAssignment.getPkid();
        List<TblAssignmentNodeExecute> executeList = tblAssignmentNodeExecuteService.queryListByAssignmentId(assignmentId);
        List<String> userIdList = executeList.stream()
                .map(TblAssignmentNodeExecute::getExecuteUserId)  // 替换为你实际的属性名的 getter 方法
                .collect(Collectors.toList());

        //新增人数
        List<String> newUser = userIds.stream()
                .filter(element -> !userIdList.contains(element))
                .collect(Collectors.toList());
        for (String userId : newUser) {
            TblAssignmentNode tblAssignmentNode = TblAssignmentNode.builder()
                    .assignmentId(tblAssignment.getPkid())
                    .status(0)
                    .build();
            tblAssignmentNodeService.save(tblAssignmentNode);
            TblAssignmentNodeExecute tblAssignmentNodeExecute = TblAssignmentNodeExecute.builder()
                    .executeUserId(userId)
                    .assignmentNodeId(tblAssignmentNode.getPkid())
                    .completeStatus(2)
                    .build();
            tblAssignmentNodeExecuteService.save(tblAssignmentNodeExecute);
        }

        //删除人数
        List<String> deleteUsers = userIdList.stream()
                .filter(element -> !userIds.contains(element))
                .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(deleteUsers)) {
            for (TblAssignmentNodeExecute execute : executeList) {
                for (String deleteUser : deleteUsers) {
                    if (execute.getExecuteUserId().equals(deleteUser)) {
                        tblAssignmentNodeService.removeById(execute.getAssignmentNodeId());
                        tblAssignmentNodeExecuteService.removeById(execute.getPkid());
                    }
                }
            }
        }

        return new ResultBean(res);
    }

    /**
     * 删除任务，如果有节点，则需先删除节点
     *
     * @param params
     * @return
     */
    @PostMapping("/deleteAssignment")
    public ResultBean deleteAssignment(@RequestBody JSONObject params) {
        String pkid = params.getString("pkid");
//        TblAssignmentNode tblWorkflowNode = TblAssignmentNode.builder()
//                .assignmentId(pkid)
//                .build();
        long count = tblAssignmentNodeService.count(new LambdaQueryWrapperX<TblAssignmentNode>()
                .eq(TblAssignmentNode::getAssignmentId, pkid));
        if (count > 0) {
            return new ResultBean().fail("请先删除节点");
        }
        boolean res = tblAssignmentService.removeById(pkid);
        return new ResultBean(res);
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
        Integer status = params.getInteger("status")!=null?params.getInteger("status"):0;
        //获取登陆用户id
        String userId = currSysUser().getPkid();
        String executeUserId = null;
        User user = userService.getById(userId);
        if (!userId.equals("1")) {
            if (!user.getUserCode().equals("hysadmin")){
                TblAssignment tblAssignment = tblAssignmentService.getById(assignmentId);
                String initiateUserId = tblAssignment.getInitiateUserId();
                String dutyUserId = tblAssignment.getDutyUserId();
                if ((!userId.equals(initiateUserId)) && (!userId.equals(dutyUserId))) {
                    executeUserId = userId;
                }
            }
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
                .eq(TblAssignmentNode::getStatus, status));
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
        return new ResultBean(nodeList);
    }


    /**
     * 查询任务节点,包括任务执行
     *
     * @param params
     * @return
     */
    @PostMapping("/getAssignmentNode")
    public ResultBean getAssignmentNode(@RequestBody JSONObject params) {
        String assignmentNodeId = params.getString("assignmentNodeId");
        TblAssignmentNode tblAssignmentNode = tblAssignmentNodeService.getById(assignmentNodeId);
//        TblAssignmentNodeExecute tblAssignmentNodeExecute = TblAssignmentNodeExecute.builder()
//                .assignmentNodeId(tblAssignmentNode.getPkid())
//                .build();
        List<TblAssignmentNodeExecute> assignmentNodeExecutes = tblAssignmentNodeExecuteService.list(new LambdaQueryWrapperX<TblAssignmentNodeExecute>()
                .eq(TblAssignmentNodeExecute::getAssignmentNodeId, assignmentNodeId));
        tblAssignmentNode.setTblAssignmentNodeExecuteList(assignmentNodeExecutes);
        return new ResultBean(tblAssignmentNode);
    }

    /**
     * 添加节点以及具体执行
     *
     * @param params
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/addAssignmentNodeList")
    public ResultBean addAssignmentNodeList(@RequestBody JSONObject params) {
        List<TblAssignmentNode> tblAssignmentNodes = null;
        try {
            tblAssignmentNodes = JSON.parseArray(params.getString("TblAssignmentNodeList"), TblAssignmentNode.class);
        } catch (Exception e) {
            return new ResultBean().fail("参数错误");
        }
        for (TblAssignmentNode tblAssignmentNode : tblAssignmentNodes) {
            List<TblAssignmentNodeExecute> tblAssignmentNodeExecuteList = tblAssignmentNode.getTblAssignmentNodeExecuteList();
            tblAssignmentNodeService.save(tblAssignmentNode);
            for (TblAssignmentNodeExecute execute : tblAssignmentNodeExecuteList) {
                execute.setAssignmentNodeId(tblAssignmentNode.getPkid());
            }
            tblAssignmentNodeExecuteService.saveBatch(tblAssignmentNodeExecuteList);
        }
        return new ResultBean();
    }

    /**
     * 删除任务
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 12/7/2024 17:02
     */
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("delete")
    public ResultBean delete(@RequestBody JSONObject params) {

        List<String> ids = Optional.ofNullable(params.getJSONArray("ids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
        tblAssignmentService.delete(new HashSet<>(ids));

        return new ResultBean();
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
        tblAssignmentNodeExecute.setTblAssignmentNodeExecuteRecordList(executeRecordList);
        return new ResultBean(tblAssignmentNodeExecute);
    }

    /**
     * 修改任务执行
     *
     * @param params
     * @return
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
        return new ResultBean();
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

        //修改 校验是否有当前议题的权限
        Boolean topicPermission = meetingTopicService.validateUserTopicOperationPermission(Collections.singleton(meetingTopicId));
        if (!topicPermission) {
            return error("您没有权限");
        }

//        TblAssignmentRelation tblAssignmentRelation = TblAssignmentRelation.builder()
//                .relationId(meetingTopicId)
//                .build();

        MeetingTopic meetingTopic = meetingTopicService.getById(meetingTopicId);

        //查询会议所属会议室
        LambdaQueryWrapper<RoomMeeting> lambdaQueryWrapper= new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(RoomMeeting::getMeetingId, meetingTopic.getMeetingId());
        List<RoomMeeting> roomMeetings = roomMeetingService.list(lambdaQueryWrapper);
        List<String> roomNos = roomMeetings.stream().map(RoomMeeting::getRoomNo).collect(Collectors.toList());

        //查找人员
        List<String> roomUserRelIds = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                .in(RoomUserRel::getRoomNo, roomNos)).stream().map(RoomUserRel::getUserId).collect(Collectors.toList());

        List<TblAssignmentRelation> relations = tblAssignmentRelationService.list(new LambdaQueryWrapperX<TblAssignmentRelation>()
                .eq(TblAssignmentRelation::getRelationId, meetingTopicId));
        List<TblAssignment> assignmentList = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(relations)) {
            for (TblAssignmentRelation relation : relations) {
                //超管看到全部
                TblAssignment tblAssignment = TblAssignment.builder().build();
                tblAssignment.setPkid(relation.getAssignmentId());
                String userId = currSysUser().getPkid();
                tblAssignment.setAssignmentRelationType(2);
                if (!"1".equals(userId) && !roomUserRelIds.contains(userId)) {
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
                String userId = currSysUser().getPkid();
                tblAssignment.setAssignmentRelationType(6);
                /*if (!"1".equals(userId)) {
                    tblAssignment.setInitiateUserId(userId);
                    tblAssignment.setDutyUserId(userId);
                    tblAssignment.setExecuteUserId(userId);
                }*/
                assignmentList.addAll(tblAssignmentService.queryListByTblAssignment(tblAssignment));
            }
        }
        return new ResultBean(assignmentList);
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
                .eq(TblAssignmentRelation::getRelationId, approvalId)
                .eq(TblAssignmentRelation::getRelationType, AssignmentRelationTypeEnum.APPROVAL.getValue()));
        TblAssignment assignment = null;
        if (CollectionUtil.isNotEmpty(relations)) {
            assignment = tblAssignmentService.getById(relations.get(0).getAssignmentId());
        }
        return new ResultBean(assignment);
    }


}
