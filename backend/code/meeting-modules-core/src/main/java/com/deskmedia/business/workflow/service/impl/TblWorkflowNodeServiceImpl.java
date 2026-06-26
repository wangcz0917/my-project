package com.deskmedia.business.workflow.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTemplatePrincipal;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTemplatePrincipalService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomUserRel;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.tasktopic.entity.TaskTopic;
import com.deskmedia.business.tasktopic.entity.TaskTopicSeatsUser;
import com.deskmedia.business.tasktopic.service.TaskTopicSeatsUserService;
import com.deskmedia.business.tasktopic.service.TaskTopicService;
import com.deskmedia.business.user.entity.Department;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.entity.UserDepartmentRel;
import com.deskmedia.business.user.service.DepartmentService;
import com.deskmedia.business.user.service.RolePermissRelService;
import com.deskmedia.business.user.service.UserDepartmentRelService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.business.workflow.entity.TblWorkflowManage;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import com.deskmedia.business.workflow.mapper.TblWorkflowNodeMapper;
import com.deskmedia.business.workflow.service.TblWorkflowManageService;
import com.deskmedia.business.workflow.service.TblWorkflowNodeService;
import com.deskmedia.business.workflow.service.TblWorkflowRelationService;
import com.deskmedia.dto.TaskTopicDTO;
import com.deskmedia.enumer.WorkflowNodeActionEnum;
import com.deskmedia.enumer.WorkflowNodeTypeEnum;
import com.deskmedia.enumer.WorkflowTypeEnum;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TblWorkflowNodeServiceImpl extends BaseServiceImpl<TblWorkflowNodeMapper, TblWorkflowNode> implements TblWorkflowNodeService {

    @Autowired
    private TblWorkflowNodeMapper tblWorkflowNodeMapper;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private RolePermissRelService rolePermissRelService;
    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private TblWorkflowManageService tblWorkflowManageService;
    @Autowired
    private TblWorkflowRelationService tblWorkflowRelationService;
    @Autowired
    private TaskTopicService taskTopicService;
    @Autowired
    private TaskTopicSeatsUserService taskTopicSeatsUserService;
    @Autowired
    private MeetingTemplatePrincipalService meetingTemplatePrincipalService;
    @Autowired
    private UserService userService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private UserDepartmentRelService userDepartmentRelService;


    @Override
    public Integer batchUpdateWorkflowNode(List<TblWorkflowNode> list) {
        return tblWorkflowNodeMapper.batchUpdateWorkflowNode(list);
    }

    @Override
    public List<TblWorkflowNode> selectWorkflowNodeByWorkflowId(String workflowId) {
        return tblWorkflowNodeMapper.selectWorkflowNodeByWorkflowId(workflowId);
    }

    @Override
    public List<TblWorkflowNode> selectWorkflowNodeAndApprovalByWorkflowId(String workflowId) {
        return tblWorkflowNodeMapper.selectWorkflowNodeAndApprovalByWorkflowId(workflowId);
    }

    /**
     * 会议审批获取审批人员
     *
     * @param tblWorkflowNode
     * @param params
     * @return
     */
    @Override
    public List<String> getMeetingApprovalUserIds(TblWorkflowNode tblWorkflowNode, JSONObject params, Meeting meeting) {
        List<String> users = Lists.newArrayList();
        if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.DEFAULT_SPECIFIED_PERSON.getValue())) {
            //默认模板中选择的人进行审批
            String userList = tblWorkflowNode.getWorkflowNodeUser();
            JSONArray jsonArray = JSON.parseArray(userList);
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                String userID = obj.getString("userID");
                users.add(userID);
            }
        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.PARTICIPANT_SELECTION.getValue())) {
            List<String> userIds = params.getJSONArray("userIds").toJavaList(String.class);
            if (CollectionUtil.isNotEmpty(userIds)) {
                users = userIds;
            }
        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.DEPARTMENT_LEADER_APPROVAL.getValue())) {
            String originator = meeting.getOriginator();
            //获取发起人的领导
            List<String> userIds = departmentService.getUserLeaderUserIds(originator);
            if (CollectionUtil.isNotEmpty(userIds)) {
                users = userIds;
            }
        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.SECRETARY_APPROVAL.getValue())) {
            //所有拥有会议秘书的权限的用户
            List<String> userIds = rolePermissRelService.findUsersHavePermiss(ConstKit.CONFERENCE_SECRETARY);
            if (CollectionUtil.isNotEmpty(userIds)) {
                users = userIds;
            }
        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.SUPERIOR_DEPARTMENTS_APPROVAL.getValue())) {
            //根据上一个审批人的部门，然后查询上一层级部门的领导

            Set<String> userDepartmentIds = userDepartmentRelService.list(new LambdaQueryWrapperX<UserDepartmentRel>()
                    .eq(UserDepartmentRel::getUserId, meeting.getOriginator())).stream().map(UserDepartmentRel::getDepartmentId).collect(Collectors.toSet());
            List<Department> userDepartmentList = departmentService.listByIds(userDepartmentIds);
            List<Department> departmentSuperiorList = departmentService.listByIds(userDepartmentList.stream().map(Department::getParentId).collect(Collectors.toSet()));
            //发起人上级部门领导
            users = new ArrayList<>(departmentSuperiorList.stream().map(Department::getDirectorId).collect(Collectors.toSet()));

        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.BOARDROOM_AUDIT_APPROVAL.getValue())) {
            List<String> roomMeetingList = roomMeetingService.getRoomNosByMeetingId(meeting.getPkid());
            List<String> userList = Lists.newArrayList();
            for (String roomNo : roomMeetingList) {
                Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
                if (boardroom.getCanAudit()) {
//                    RoomUserRel roomUserRel = new RoomUserRel();
//                    roomUserRel.setRoomNo(roomNo);
                    List<RoomUserRel> roomUserRels = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                            .eq(RoomUserRel::getRoomNo, roomNo));
                    List<String> userIds = roomUserRels.stream().map(RoomUserRel::getUserId).collect(Collectors.toList());
                    userList.addAll(userIds);
                    userList = userList.stream().distinct().collect(Collectors.toList());
                }
            }
            if (CollectionUtil.isNotEmpty(userList)) {
                users = userList;
            }
        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.MEETING_TYPE_LEADER_APPROVAL.getValue())) {
            String meetingTemplateId = meeting.getMeetingTemplateId();
            if (meetingTemplateId != null) {
//                MeetingTemplatePrincipal meetingTemplateRel = MeetingTemplatePrincipal.builder()
//                        .templateId(meetingTemplateId)
//                        .build();
                List<MeetingTemplatePrincipal> list = meetingTemplatePrincipalService.list(new LambdaQueryWrapperX<MeetingTemplatePrincipal>()
                        .eq(MeetingTemplatePrincipal::getTemplateId, meetingTemplateId));
                users = list.stream().map(MeetingTemplatePrincipal::getResponsibleUser).collect(Collectors.toList());
            }
        }
        return users;
    }

    @Override
    public List<String> getAssigmentApprovalUserIds(TblWorkflowNode tblWorkflowNode, JSONObject params) {
        List<String> users = Lists.newArrayList();
        if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.DEFAULT_SPECIFIED_PERSON.getValue())) {
            //默认模板中选择的人进行审批
            String userList = tblWorkflowNode.getWorkflowNodeUser();
            JSONArray jsonArray = JSON.parseArray(userList);
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                String userID = obj.getString("userID");
                users.add(userID);
            }
        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.PARTICIPANT_SELECTION.getValue())) {
            List<String> userIds = params.getJSONArray("approvalUserIds").toJavaList(String.class);
            if (CollectionUtil.isNotEmpty(userIds)) {
                users = userIds;
            }
        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.SUPERIOR_DEPARTMENTS_APPROVAL.getValue())) {
            //根据上一个审批人的部门，然后查询上一层级部门的领导
            String originator = params.getString("initiateUserId");
            Set<String> userDepartmentIds = userDepartmentRelService.list(new LambdaQueryWrapperX<UserDepartmentRel>()
                    .eq(UserDepartmentRel::getUserId, originator)).stream().map(UserDepartmentRel::getDepartmentId).collect(Collectors.toSet());
            List<Department> userDepartmentList = departmentService.listByIds(userDepartmentIds);
            List<Department> departmentSuperiorList = departmentService.listByIds(userDepartmentList.stream().map(Department::getParentId).collect(Collectors.toSet()));
            //发起人上级部门领导
            users = new ArrayList<>(departmentSuperiorList.stream().map(Department::getDirectorId).collect(Collectors.toSet()));

        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.DEPARTMENT_LEADER_APPROVAL.getValue())) {
            String originator = params.getString("initiateUserId");
            MeetingTopic meetingTopic = meetingTopicService.getById(params.getString("relationId"));
            Meeting meeting = meetingService.getById(meetingTopic.getMeetingId());
            if (originator == null) {
                originator = meeting.getOriginator();
            }
            //获取发起人的领导
            List<String> userIds = departmentService.getUserLeaderUserIds(originator);
            if (CollectionUtil.isNotEmpty(userIds)) {
                users = userIds;
            }
        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.SECRETARY_APPROVAL.getValue())) {
            //所有拥有会议秘书的权限的用户
            List<String> userIds = rolePermissRelService.findUsersHavePermiss(ConstKit.CONFERENCE_SECRETARY);
            if (CollectionUtil.isNotEmpty(userIds)) {
                users = userIds;
            }
        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.BOARDROOM_AUDIT_APPROVAL.getValue())) {
            MeetingTopic meetingTopic = meetingTopicService.getById(params.getString("relationId"));
            Meeting meeting = meetingService.getById(meetingTopic.getMeetingId());
            List<String> roomMeetingList = roomMeetingService.getRoomNosByMeetingId(meeting.getPkid());
            List<String> userList = Lists.newArrayList();
            for (String roomNo : roomMeetingList) {
                Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
                if (boardroom.getCanAudit()) {
//                    RoomUserRel roomUserRel = new RoomUserRel();
//                    roomUserRel.setRoomNo(roomNo);
                    List<RoomUserRel> roomUserRels = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                            .eq(RoomUserRel::getRoomNo, roomNo));
                    List<String> userIds = roomUserRels.stream().map(RoomUserRel::getUserId).collect(Collectors.toList());
                    userList.addAll(userIds);
                    userList = userList.stream().distinct().collect(Collectors.toList());
                }
            }
            if (CollectionUtil.isNotEmpty(userList)) {
                users = userList;
            }
        }
        return users;
    }

    @Override
    public List<String> getMeetTopicApprovalUserIds(TblWorkflowNode tblWorkflowNode, TaskTopic taskTopic, TaskTopicDTO params) {
        List<String> users = Lists.newArrayList();
        if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.DEFAULT_SPECIFIED_PERSON.getValue())) {
            //默认模板中选择的人进行审批
            String userList = tblWorkflowNode.getWorkflowNodeUser();
            JSONArray jsonArray = JSON.parseArray(userList);
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                String userID = obj.getString("userID");
                users.add(userID);
            }
        }
//        else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.PARTICIPANT_SELECTION.getCode())){
//            List<String> userIds = params.getApprovalUserIds();
//            if (CollectionUtil.isNotEmpty(userIds)){
//                users = userIds;
//            }
//        }
        else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.DEPARTMENT_LEADER_APPROVAL.getValue())) {
            String originator = taskTopic.getOriginatorUserId();
            //获取发起人的领导
            List<String> userIds = departmentService.getUserLeaderUserIds(originator);
            if (CollectionUtil.isNotEmpty(userIds)) {
                users = userIds;
            }
        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.SECRETARY_APPROVAL.getValue())) {
            //所有拥有会议秘书的权限的用户
            List<String> userIds = rolePermissRelService.findUsersHavePermiss(ConstKit.CONFERENCE_SECRETARY);
            if (CollectionUtil.isNotEmpty(userIds)) {
                users = userIds;
            }
        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.SUPERIOR_DEPARTMENTS_APPROVAL.getValue())) {
            //根据上一个审批人的部门，然后查询上一层级部门的领导
            Set<String> userDepartmentIds = userDepartmentRelService.list(new LambdaQueryWrapperX<UserDepartmentRel>()
                    .eq(UserDepartmentRel::getUserId, taskTopic.getOriginatorUserId())).stream().map(UserDepartmentRel::getDepartmentId).collect(Collectors.toSet());
            List<Department> userDepartmentList = departmentService.listByIds(userDepartmentIds);
            List<Department> departmentSuperiorList = departmentService.listByIds(userDepartmentList.stream().map(Department::getParentId).collect(Collectors.toSet()));
            //发起人上级部门领导
            users = new ArrayList<>(departmentSuperiorList.stream().map(Department::getDirectorId).collect(Collectors.toSet()));

        } else if (tblWorkflowNode.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.MEETING_TYPE_LEADER_APPROVAL.getValue())) {
            String meetingTemplateId = params.getMeetingTemplateId();
            if (meetingTemplateId != null) {
//                MeetingTemplatePrincipal meetingTemplateRel = MeetingTemplatePrincipal.builder()
//                        .templateId(meetingTemplateId)
//                        .build();
                List<MeetingTemplatePrincipal> list = meetingTemplatePrincipalService.list(new LambdaQueryWrapperX<MeetingTemplatePrincipal>()
                        .eq(MeetingTemplatePrincipal::getTemplateId, meetingTemplateId));
                users = list.stream().map(MeetingTemplatePrincipal::getResponsibleUser).collect(Collectors.toList());
            }
        }
        return users;
    }

    @Override
    public List<String> getApprovalUserIds(TblWorkflowNode tblWorkflowNode, JSONObject params) {
        List<String> users = Lists.newArrayList();
        TblWorkflowManage tblWorkflowManage = tblWorkflowManageService.getById(tblWorkflowNode.getWorkflowId());
        if (tblWorkflowManage.getWorkflowType().equals(WorkflowTypeEnum.MEETING_PROCESS.getValue())) {
//            TblWorkflowRelation relation = TblWorkflowRelation.builder()
//                    .workflowId(tblWorkflowManage.getPkid())
//                    .build();

            List<TblWorkflowRelation> relationList = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                    .eq(TblWorkflowRelation::getWorkflowId, tblWorkflowManage.getPkid()));
            Meeting meeting = meetingService.getById(relationList.get(0).getRelationId());
            users = getMeetingApprovalUserIds(tblWorkflowNode, params, meeting);
        } else if (tblWorkflowManage.getWorkflowType().equals(WorkflowTypeEnum.TASK_PROCESS.getValue())) {
//            TblWorkflowRelation relation = TblWorkflowRelation.builder()
//                    .workflowId(tblWorkflowManage.getPkid())
//                    .build();

            List<TblWorkflowRelation> relationList = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                    .eq(TblWorkflowRelation::getWorkflowId, tblWorkflowManage.getPkid()));
            params.put("relationId", relationList.get(0).getRelationId());
            users = getAssigmentApprovalUserIds(tblWorkflowNode, params);
        } else if (tblWorkflowManage.getWorkflowType().equals(WorkflowTypeEnum.REVIEW_PROCESS.getValue())) {
//            TblWorkflowRelation relation = TblWorkflowRelation.builder()
//                    .workflowId(tblWorkflowManage.getPkid())
//                    .build();
            List<TblWorkflowRelation> relationList = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                    .eq(TblWorkflowRelation::getWorkflowId, tblWorkflowManage.getPkid()));
            TaskTopic taskTopic = taskTopicService.getById(relationList.get(0).getRelationId());
            List<TaskTopicSeatsUser> seatsuserList = taskTopicSeatsUserService.getTaskTopicSeatsUserByTaskTopicId(taskTopic.getPkid());
            taskTopic.setTaskTopicSeatsUserIds(seatsuserList.stream().map(TaskTopicSeatsUser::getUserId).collect(Collectors.toList()));
            TaskTopicDTO taskTopicDTO = new TaskTopicDTO();
            if (params.getJSONArray("approvalUserIds") != null) {
                taskTopicDTO.setApprovalUserIds(params.getJSONArray("approvalUserIds").toJavaList(String.class));
            }
            users = getMeetTopicApprovalUserIds(tblWorkflowNode, taskTopic, taskTopicDTO);
        }
        return users;
    }

    /**
     * 提前会议审批更新节点处理人员
     *
     * @param workflowNodes
     * @param params
     * @param meeting
     */
    @Override
    public void setAllMeetingApprovalUser(List<TblWorkflowNode> workflowNodes, JSONObject params, Meeting meeting) {
        if (CollectionUtil.isNotEmpty(workflowNodes)) {
            //会议审批流程
            for (TblWorkflowNode node : workflowNodes) {
                if (node.getWorkflowNodeAction().equals(WorkflowNodeActionEnum.APPROVE.getValue())) {
                    List<String> users = getMeetingApprovalUserIds(node, params, meeting);
                    updateNodeUser(node, users);
                }
            }
        }
    }

    @Override
    public void setAllAssigmentApprovalUser(List<TblWorkflowNode> workflowNodes, JSONObject params) {
        if (CollectionUtil.isNotEmpty(workflowNodes)) {
            for (TblWorkflowNode node : workflowNodes) {
                if (node.getWorkflowNodeAction().equals(WorkflowNodeActionEnum.APPROVE.getValue())) {
                    List<String> users = getAssigmentApprovalUserIds(node, params);
                    updateNodeUser(node, users);
                }
            }
        }
    }

    @Override
    public void setAllMeetTopicApprovalUser(List<TblWorkflowNode> workflowNodes, TaskTopic taskTopic, TaskTopicDTO params) {
        if (CollectionUtil.isNotEmpty(workflowNodes)) {
            for (TblWorkflowNode node : workflowNodes) {
                if (node.getWorkflowNodeAction().equals(WorkflowNodeActionEnum.APPROVE.getValue())) {
                    List<String> users = getMeetTopicApprovalUserIds(node, taskTopic, params);
                    updateNodeUser(node, users);
                }
            }
        }
    }

    private void updateNodeUser(TblWorkflowNode node, List<String> users) {
        JSONArray array = new JSONArray();
        for (String user : users) {
            User allUser = userService.getById(user);
            if (allUser == null) {
                continue;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("userName", allUser.getUserName() != null ? allUser.getUserName() : "");
            jsonObject.put("userID", user);
            array.add(jsonObject);
        }
        node.setWorkflowNodeUser(array.toJSONString());
        this.updateById(node);
    }
}

