package com.deskmedia.business.tasktopic.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.assignment.service.TblAssignmentRelationService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.other.service.impl.DatumUploadService;
import com.deskmedia.business.tasktopic.entity.*;
import com.deskmedia.business.tasktopic.mapper.TaskTopicMapper;
import com.deskmedia.business.tasktopic.service.*;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.*;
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


import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 任务议题的Service业务层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Service
public class TaskTopicServiceImpl extends BaseServiceImpl<TaskTopicMapper, TaskTopic> implements TaskTopicService {

    private static final Logger logger = LoggerFactory.getLogger(TaskTopicServiceImpl.class);

    @Autowired
    private TaskTopicMapper taskTopicMapper;
    @Autowired
    private TaskTopicDeptService taskTopicDeptService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private TaskTopicReporterService taskTopicReporterService;
    @Autowired
    private TaskTopicSeatsUserService taskTopicSeatsUserService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private TaskTopicDetailsService taskTopicDetailsService;
    @Autowired
    private com.deskmedia.business.tasktopic.service.TaskTopicDatumService taskTopicDatumService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private DatumUploadService datumUploadService;
    @Autowired
    private TaskTopicDatumService TaskTopicDatumService;
    @Autowired
    private TblWorkflowRelationService tblWorkflowRelationService;
    @Autowired
    private TblWorkflowManageService tblWorkflowManageService;
    @Autowired
    private TblWorkflowNodeService tblWorkflowNodeService;
    @Autowired
    private TblWorkflowApprovalService tblWorkflowApprovalService;
    @Autowired
    private RolePermissRelService rolePermissRelService;
    @Autowired
    private TblAssignmentRelationService tblAssignmentRelationService;
    @Autowired
    private TaskTopicTemplateRelService taskTopicTemplateRelService;


    @Override
    public JSONObject saveTaskTopic(TaskTopicDTO param, User user) {
        String taskTopicId = param.getTaskTopicId();
        JSONObject jsonObject = new JSONObject();
        TaskTopic taskTopic = new TaskTopic();
        String meetingTemplateId = param.getMeetingTemplateId();
        try {
            if (taskTopicId == null) {
                taskTopic.setTopicName(param.getTopicName());
                taskTopic.setTopicContent(param.getTopicContent());
                taskTopic.setMeetingType(param.getMeetingType());
                taskTopic.setStatus(TaskTopicStatusEnum.audit.getValue());

                if (param.getOriginatorUserId() != null) {
                    User originatorUser = userService.getById(param.getOriginatorUserId());
                    taskTopic.setOriginatorUserId(originatorUser.getPkid());
                }
                taskTopic.setCreateTime(new Date());

                //判断用户是属于什么会议类型的会议秘书(会议秘书id定死)15 党组会秘书 16 办公会秘书 17 碰头会秘书 18 检委会秘书
                //会议秘书只能创建属于自己会议类型的任务议题(不能审批自己创建的任务议题)，
                // 普通人员不做限制，并只能会议秘书审批
//                List<Integer> roleIdArr = Arrays.asList(15,16,17,18);
//                List<Role> roleList = roleService.findRoleListByUserIdAndRoleIds(user.getPkid(), roleIdArr);
//                if (CollectionUtils.isNotEmpty(roleList)) {
//                    List<Role> collect = roleList.stream().filter(role -> role.getMeetingType() == taskTopic.getMeetingType()).collect(Collectors.toList());
//                    if (CollectionUtils.isEmpty(collect)) {
//                        jsonObject.put("status",false);
//                        jsonObject.put("msg","用户没有创建" + EnumInfoUtils.getEnumByValue(taskTopic.getMeetingType(), MeetingFormTypeEnum.class).getName() + "的权限");
//                        return jsonObject;
//                    }
//                }
                taskTopic.setFillUserId(user.getPkid());
                this.save(taskTopic);
                TaskTopicTemplateRel taskTopicTemplateRel = TaskTopicTemplateRel.builder()
                        .taskTopicId(taskTopic.getPkid())
                        .templateId(meetingTemplateId)
                        .build();
                taskTopicTemplateRelService.save(taskTopicTemplateRel);
                taskTopicId = taskTopic.getPkid();
                jsonObject.put("taskTopicId", taskTopicId);
                //往传达或汇报人和任务议题中间表添加
                if (param.getReporterId() != null) {
                    TaskTopicReporter taskTopicReporter = new TaskTopicReporter();
                    taskTopicReporter.setUserId(param.getReporterId());
                    taskTopicReporter.setTaskTopicId(taskTopicId);
                    taskTopicReporterService.save(taskTopicReporter);
                }
                //列席人员ids
                //往列席人员和任务议题中间表添加
                List<String> userIds = param.getSeatsUserIds();
                //列席人员  list
                List<TaskTopicSeatsUser> seatsuserList = new ArrayList<>();
                if (CollectionUtils.isNotEmpty(userIds)) {
                    for (String userId : userIds) {
                        TaskTopicSeatsUser taskTopicSeatsUser = new TaskTopicSeatsUser();
                        taskTopicSeatsUser.setUserId(userId);
                        taskTopicSeatsUser.setTaskTopicId(taskTopicId);
                        seatsuserList.add(taskTopicSeatsUser);
                    }
                    taskTopicSeatsUserService.saveBatch(seatsuserList);
                }
                taskTopic.setTaskTopicSeatsUserIds(seatsuserList.stream().map(TaskTopicSeatsUser::getUserId).collect(Collectors.toList()));
                boolean isApproval = createAllFlow(taskTopic, meetingTemplateId, param);
                if (!isApproval) {
                    taskTopic.setStatus(TaskTopicStatusEnum.adopt.getValue());
                    this.updateById(taskTopic);
                }
                jsonObject.put("status", true);
                jsonObject.put("msg", "保存成功");
            } else {
                // 如果时修改操作
                jsonObject.put("taskTopicId", taskTopicId);
                TaskTopic queryTaskTopic = this.getById(taskTopicId);
                //发起人变更
                boolean originatorUserChange = false;
                if (queryTaskTopic != null) {
                    queryTaskTopic.setTopicName(param.getTopicName());
                    queryTaskTopic.setTopicContent(param.getTopicContent());
                    queryTaskTopic.setMeetingType(param.getMeetingType());
                    queryTaskTopic.setFillUserId(user.getPkid());
                    if (param.getOriginatorUserId() != null) {
                        originatorUserChange = !param.getOriginatorUserId().equals(queryTaskTopic.getOriginatorUserId());
                        User originatorUser = userService.getById(param.getOriginatorUserId());
                        queryTaskTopic.setOriginatorUserId(originatorUser.getPkid());
                    }

                    this.updateById(queryTaskTopic);
//                    TaskTopicTemplateRel taskTopicTemplateRel = TaskTopicTemplateRel.builder()
//                            .taskTopicId(taskTopic.getPkid())
//                            .build();
                    List<TaskTopicTemplateRel> list = taskTopicTemplateRelService.list(new LambdaQueryWrapperX<TaskTopicTemplateRel>()
                            .eq(TaskTopicTemplateRel::getTaskTopicId, taskTopicId));
                    if (CollectionUtils.isNotEmpty(list) && BaseEntity.invalidPrimaryKey(meetingTemplateId)) {
                        TaskTopicTemplateRel taskTopicTemplateRel = list.get(0);
                        taskTopicTemplateRel.setTemplateId(meetingTemplateId);
                        taskTopicTemplateRelService.updateById(taskTopicTemplateRel);
                    }
                    //往传达或汇报人和任务议题中间表添加
                    if (param.getReporterId() != null) {
//                        TaskTopicReporter taskTopicReporter = new TaskTopicReporter();
//                        taskTopicReporter.setTaskTopicId(queryTaskTopic.getPkid());
//                        taskTopicReporter.setUserId(queryTaskTopic.getReporterId());
                        List<TaskTopicReporter> taskTopicReporters = taskTopicReporterService.list(new LambdaQueryWrapperX<TaskTopicReporter>()
                                .eq(TaskTopicReporter::getTaskTopicId, queryTaskTopic.getPkid())
                                .eq(TaskTopicReporter::getUserId, queryTaskTopic.getReporterId()));
                        taskTopicReporters.get(0).setUserId(param.getReporterId());
                        taskTopicReporters.get(0).setTaskTopicId(taskTopicId);
                        taskTopicReporterService.updateById(taskTopicReporters.get(0));
                    }
                    //列席人员ids
                    //往列席人员和任务议题中间表添加
                    List<String> userIds = param.getSeatsUserIds();
                    //列席人员  list
                    List<TaskTopicSeatsUser> seatsuserList = new ArrayList<>();
                    if (CollectionUtils.isNotEmpty(userIds)) {
                        taskTopicSeatsUserService.deleteByTaskTopicIdAndUserIds(taskTopicId);
                        for (String userId : userIds) {
                            TaskTopicSeatsUser taskTopicSeatsUser = new TaskTopicSeatsUser();
                            taskTopicSeatsUser.setUserId(userId);
                            taskTopicSeatsUser.setTaskTopicId(taskTopicId);
                            seatsuserList.add(taskTopicSeatsUser);
                        }
                        taskTopicSeatsUserService.saveBatch(seatsuserList);
                    }
                    //发起人变更
                    if (originatorUserChange) {
                        TaskTopicTemplateRel taskTopicTemplateRel2 = taskTopicTemplateRelService.list(new LambdaQueryWrapperX<TaskTopicTemplateRel>()
                                .eq(TaskTopicTemplateRel::getTaskTopicId, queryTaskTopic.getPkid())).stream().findFirst().orElse(null);

                        if (taskTopicTemplateRel2 != null) {
                            //删除原有的审核流程
                            List<TblWorkflowRelation> oldWorkflowRelationList = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                                    .eq(TblWorkflowRelation::getRelationId, queryTaskTopic.getPkid()));
                            if (CollUtil.isNotEmpty(oldWorkflowRelationList)) {
                                oldWorkflowRelationList.forEach(e -> tblWorkflowRelationService.deleteALLByRelationId(e.getRelationId()));
                                //然后创建新的审核流程
                                boolean isApproval = createAllFlow(queryTaskTopic, taskTopicTemplateRel2.getTemplateId(), param);
                                if (!isApproval) {
                                    queryTaskTopic.setStatus(TaskTopicStatusEnum.adopt.getValue());
                                    this.updateById(queryTaskTopic);
                                }
                            }
                        }
                    }


                    jsonObject.put("status", true);
                    jsonObject.put("msg", "修改成功");
                }
            }
        } catch (Exception e) {
            jsonObject.put("status", false);
            jsonObject.put("msg", "操作异常");
            logger.error("操作异常", e);
        }
        return jsonObject;
    }

    @Override
    public void updateTaskTopicLIstByMeetingId(String meetingId) {
        List<MeetingTopic> meetingTopicList = meetingTopicService.findAllMeetingTopicByMeetingId(meetingId);

        meetingTopicList = meetingTopicList.stream().filter(meetingTopic -> meetingTopic.getTaskTopicId() != null).collect(Collectors.toList());

        if (meetingTopicList != null && meetingTopicList.size() != 0) {
            List<String> taskTopicIds = meetingTopicList.stream().map(MeetingTopic::getTaskTopicId).collect(Collectors.toList());

            for (String taskTopicId : taskTopicIds) {
                //获取议题信息
                TaskTopic taskTopic = this.getById(taskTopicId);
                taskTopic.setStatus(TaskTopicStatusEnum.organizedMeeting.getValue());
                this.updateById(taskTopic);
            }
        }
    }

    @Override
    public JSONObject getDisTaskTopicListByUserId(int pageNo, int pageSize, JSONObject params) {

        JSONObject result = new JSONObject();

        String currUserId = params.getString("userId");

        //判断当前用户是否是会议秘书
        boolean isSecretary = roleUserService.findUserToRolePermission(currUserId, ConstKit.CONFERENCE_SECRETARY);

        //获取当前用户信息
        User currUser = userService.getById(currUserId);

        IPage<TaskTopic> taskTopicList;

        //如果当前用户是会议秘书则查询所有议题
        if (isSecretary || UserType.superManager.getValue().equals(currUser.getUserType())) {
            //会议秘书不查看编辑
            params.put("isAdmin", 1);

            IPage<TaskTopic> page = new Page<>(pageNo, pageSize);
            //获取当前用户可以查看的任务议题
            taskTopicList = taskTopicMapper.getTaskTopicListByUserId(page, params);


        } else {
            result.put("taskTopics", "");
            result.put("total", 0);

            return result;
        }

        List<TaskTopic> taskTopicList1 = taskTopicList.getRecords();

        List<String> taskTopicIdList = taskTopicList1.stream().map(TaskTopic::getPkid).collect(Collectors.toList());

        List<TaskTopicDetails> taskTopicDetails = taskTopicDetailsService.getTasksByTaskTopicIds(taskTopicIdList);

        if (taskTopicList.getSize() == 0) {
            result.put("taskTopics", "");
            result.put("total", 0);

            return result;
        }
        List<TaskTopic> taskTopics = taskTopicList.getRecords();

        //过滤获取任务议题id
        List<String> taskTopicIds = taskTopics.stream().map(BaseEntity::getPkid).collect(Collectors.toList());

        //获取当前用户可以查看的任务议题关联的汇报人
        List<TaskTopicReporter> reporters = taskTopicReporterService.getReporterNameByTaskTopicIds(taskTopicIds);

        //获取当前用户可以查看的任务议题关联的列席人员
        List<TaskTopicSeatsUser> seatUsers = taskTopicSeatsUserService.getSeatsUserByTaskTopicIds(taskTopicIds);

        List<TaskTopicReporter> reportersList = new ArrayList<>();
        List<TaskTopicSeatsUser> seatUsersList = new ArrayList<>();
        List<TaskTopicDetails> taskTopicDetailList = new ArrayList<>();
        List<TaskTopicDetails> completedTaskTopicDetailList = new ArrayList<>();
        List<String> taskTopicSeatsUserIds = new ArrayList<>();
        String reporterId = null;


        for (TaskTopic taskTopic : taskTopics) {

            //对关联信息进行过滤
            reportersList = reporters.stream().filter(reporter -> reporter.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());
            seatUsersList = seatUsers.stream().filter(seatUser -> seatUser.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());
            taskTopicDetailList = taskTopicDetails.stream().filter(taskTopicDetail -> taskTopicDetail.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());

            //对关联信息进行筛选
            String reporterList = reportersList.stream().map(TaskTopicReporter::getNickName).collect(Collectors.joining(","));
            String seatUserList = seatUsersList.stream().map(TaskTopicSeatsUser::getNickName).collect(Collectors.joining(","));
            completedTaskTopicDetailList = taskTopicDetailList.stream().filter(taskTopicDetail -> taskTopicDetail.getStatus().equals(TaskTopicDetailsEnum.completed.getValue())).collect(Collectors.toList());
            String completedTaskTopic = completedTaskTopicDetailList.size() + "/" + taskTopicDetailList.size() + "项";
            taskTopicSeatsUserIds = seatUsersList.stream().map(TaskTopicSeatsUser::getUserId).collect(Collectors.toList());

            if (reportersList.size() != 0) {
                reporterId = reportersList.get(0).getUserId();
                taskTopic.setReporterId(reporterId);
            }

            if (taskTopicSeatsUserIds.size() != 0) {
                taskTopic.setTaskTopicSeatsUserIds(taskTopicSeatsUserIds);
            }

            //存储关联信息
            taskTopic.setReporterName(reporterList);
            taskTopic.setSeatsuser(seatUserList);
            taskTopic.setCompletedTaskNum(completedTaskTopic);

        }

        result.put("taskTopics", taskTopics);
        result.put("total", taskTopicList.getTotal());
        return result;
    }

    @Override
    public JSONObject getTaskTopicListByUserId(int pageNo, int pageSize, JSONObject params) {

        JSONObject result = new JSONObject();

        String currUserId = params.getString("userId");

        //判断当前用户是否是会议秘书
        boolean isSecretary = roleUserService.findUserToRolePermission(currUserId, ConstKit.CONFERENCE_SECRETARY);

        //判断当前用户是否是admin
        User user = userService.getById(currUserId);

        //如果当前用户是会议秘书则查询所有议题
        if (isSecretary || UserType.superManager.getValue().equals(user.getUserType())) {
            //会议秘书不查看编辑
            params.put("isAdmin", 1);
        }

        IPage<TaskTopic> page = new Page<>(pageNo, pageSize);
        //获取当前用户可以查看的任务议题
        IPage<TaskTopic> taskTopicList = taskTopicMapper.getTaskTopicListByUserId(page, params);

        List<TaskTopic> taskTopics = taskTopicList.getRecords();

        //如果当前任务议题为空，直接返回相关参数
        if (CollectionUtils.isEmpty(taskTopics)) {
            result.put("taskTopics", taskTopics);
            result.put("total", taskTopicList.getTotal());

            return result;
        }
        //过滤获取任务议题id
        List<String> taskTopicIds = taskTopics.stream().map(BaseEntity::getPkid).collect(Collectors.toList());

        //获取当前用户可以查看的任务议题关联的汇报人
        List<TaskTopicReporter> reporters = taskTopicReporterService.getReporterNameByTaskTopicIds(taskTopicIds);

        //获取当前用户可以查看的任务议题关联的列席人员
        List<TaskTopicSeatsUser> seatUsers = taskTopicSeatsUserService.getSeatsUserByTaskTopicIds(taskTopicIds);

        //获取议题下的任务
        List<TaskTopicDetails> taskTopicDetails = taskTopicDetailsService.getTasksByTaskTopicIds(taskTopicIds);

        List<TaskTopicReporter> reportersList = new ArrayList<>();
        List<TaskTopicSeatsUser> seatUsersList = new ArrayList<>();
        List<TaskTopicDetails> taskTopicDetailList = new ArrayList<>();
        List<TaskTopicDetails> completedTaskTopicDetailList = new ArrayList<>();
        List<String> taskTopicSeatsUserIds = new ArrayList<>();
        String reporterId = null;


        for (TaskTopic taskTopic : taskTopics) {

            //对关联信息进行过滤
            reportersList = reporters.stream().filter(reporter -> reporter.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());
            seatUsersList = seatUsers.stream().filter(seatUser -> seatUser.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());
            taskTopicDetailList = taskTopicDetails.stream().filter(taskTopicDetail -> taskTopicDetail.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());

            //对关联信息进行筛选
            String reporterList = reportersList.stream().map(TaskTopicReporter::getNickName).collect(Collectors.joining(","));
            String seatUserList = seatUsersList.stream().map(TaskTopicSeatsUser::getNickName).collect(Collectors.joining(","));
            completedTaskTopicDetailList = taskTopicDetailList.stream().filter(taskTopicDetail -> taskTopicDetail.getStatus().equals(TaskTopicDetailsEnum.completed.getValue())).collect(Collectors.toList());
            String completedTaskTopic = completedTaskTopicDetailList.size() + "/" + taskTopicDetailList.size() + "项";
            taskTopicSeatsUserIds = seatUsersList.stream().map(TaskTopicSeatsUser::getUserId).collect(Collectors.toList());

            if (CollectionUtils.isNotEmpty(reportersList)) {
                //目前只有一个汇报人，所以取首值
                reporterId = reportersList.get(0).getUserId();
                taskTopic.setReporterId(reporterId);
            }

            if (CollectionUtils.isNotEmpty(taskTopicSeatsUserIds)) {
                taskTopic.setTaskTopicSeatsUserIds(taskTopicSeatsUserIds);
            }

            //存储关联信息
            taskTopic.setReporterName(reporterList);
            taskTopic.setSeatsuser(seatUserList);
            taskTopic.setCompletedTaskNum(completedTaskTopic);

        }

        result.put("taskTopics", taskTopics);
        result.put("total", taskTopicList.getTotal());
        return result;
    }

    @Override
    public JSONObject getapprovalTaskListByUserId(JSONObject params) {
        JSONObject result = new JSONObject();

        String currUserId = params.getString("userId");

        //判断当前用户是否是会议秘书
        boolean isSecretary = roleUserService.findUserToRolePermission(currUserId, ConstKit.CONFERENCE_SECRETARY);

        //如果当前用户是会议秘书则查询除了其他人员编辑中的议题外的所有议题
        if (isSecretary) {
            //会议秘书查看权限
            params.put("isAdmin", 1);
        }

        //获取当前用户可以查看的审核中任务议题
        params.put("status", TaskTopicStatusEnum.audit.getValue());
        IPage<TaskTopic> page = new Page<>(1, -1);
        List<TaskTopic> taskTopics = taskTopicMapper.getTaskTopicListByUserId(page, params).getRecords();

        //待审批的议题数量
        result.put("auditSize", taskTopics.size());

        if (CollectionUtils.isEmpty(taskTopics)) {
            result.put("taskTopics", taskTopics);
            result.put("total", taskTopics.size());

            return result;
        }
        //过滤获取任务议题id
        List<String> taskTopicIds = taskTopics.stream().map(BaseEntity::getPkid).collect(Collectors.toList());

        //获取当前用户可以查看的任务议题关联的汇报人
        List<TaskTopicReporter> reporters = taskTopicReporterService.getReporterNameByTaskTopicIds(taskTopicIds);

        //获取当前用户可以查看的任务议题关联的列席人员
        List<TaskTopicSeatsUser> seatUsers = taskTopicSeatsUserService.getSeatsUserByTaskTopicIds(taskTopicIds);

        //获取议题下的任务
        List<TaskTopicDetails> taskTopicDetails = taskTopicDetailsService.getTasksByTaskTopicIds(taskTopicIds);

        List<TaskTopicReporter> reportersList = new ArrayList<>();
        List<TaskTopicSeatsUser> seatUsersList = new ArrayList<>();
        List<TaskTopicDetails> taskTopicDetailList = new ArrayList<>();
        List<TaskTopicDetails> completedTaskTopicDetailList = new ArrayList<>();
        List<String> taskTopicSeatsUserIds = new ArrayList<>();

        for (TaskTopic taskTopic : taskTopics) {

            //对关联信息进行过滤
            reportersList = reporters.stream().filter(reporter -> reporter.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());
            seatUsersList = seatUsers.stream().filter(seatUser -> seatUser.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());
            taskTopicDetailList = taskTopicDetails.stream().filter(taskTopicDetail -> taskTopicDetail.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());

            //对关联信息进行筛选
            String reporterList = reportersList.stream().map(TaskTopicReporter::getNickName).collect(Collectors.joining(","));
            String seatUserList = seatUsersList.stream().map(TaskTopicSeatsUser::getNickName).collect(Collectors.joining(","));
            completedTaskTopicDetailList = taskTopicDetailList.stream().filter(taskTopicDetail -> taskTopicDetail.getStatus().equals(TaskTopicDetailsEnum.completed.getValue())).collect(Collectors.toList());
            String completedTaskTopic = completedTaskTopicDetailList.size() + "/" + taskTopicDetailList.size() + "项";
            taskTopicSeatsUserIds = seatUsersList.stream().map(TaskTopicSeatsUser::getUserId).collect(Collectors.toList());

            if (taskTopicSeatsUserIds.size() != 0) {
                taskTopic.setTaskTopicSeatsUserIds(taskTopicSeatsUserIds);
            }

            //存储关联信息
            taskTopic.setReporterName(reporterList);
            taskTopic.setSeatsuser(seatUserList);
            taskTopic.setCompletedTaskNum(completedTaskTopic);

        }

        result.put("taskTopics", taskTopics);
        return result;
    }

    @Override
    public JSONObject getTaskTopicListByMeetingType(JSONObject params) {

        JSONObject result = new JSONObject();
        IPage<TaskTopic> page = new Page<>(1, -1);
        List<TaskTopic> taskTopics = taskTopicMapper.getTaskTopicListByUserId(page, params).getRecords();

        result.put("taskTopics", taskTopics);
        result.put("total", taskTopics.size());
        return result;
    }

    @Override
    public JSONObject getAdoptTaskTopicListUserId(int pageNo, int pageSize, JSONObject params) {
        JSONObject result = new JSONObject();

        IPage<TaskTopic> page = new Page<>(pageNo, pageSize);

        //获取已采纳的任务议题
        IPage<TaskTopic> taskTopicList = taskTopicMapper.getAdoptTaskTopicListUserId(page, params);

        List<TaskTopic> taskTopics = taskTopicList.getRecords();

        if (CollectionUtils.isEmpty(taskTopics)) {
            result.put("taskTopics", taskTopics);
            result.put("total", taskTopicList.getTotal());

            return result;
        }
        //过滤获取任务议题id
        List<String> taskTopicIds = taskTopics.stream().map(BaseEntity::getPkid).collect(Collectors.toList());

        //获取当前用户可以查看的任务议题关联的汇报人
        List<TaskTopicReporter> reporters = taskTopicReporterService.getReporterNameByTaskTopicIds(taskTopicIds);

        //获取当前用户可以查看的任务议题关联的列席人员
        List<TaskTopicSeatsUser> seatUsers = taskTopicSeatsUserService.getSeatsUserByTaskTopicIds(taskTopicIds);

        //获取议题下的任务
        List<TaskTopicDetails> taskTopicDetails = taskTopicDetailsService.getTasksByTaskTopicIds(taskTopicIds);

        List<TaskTopicReporter> reportersList = new ArrayList<>();
        List<TaskTopicSeatsUser> seatUsersList = new ArrayList<>();
        List<TaskTopicDetails> taskTopicDetailList = new ArrayList<>();
        List<TaskTopicDetails> completedTaskTopicDetailList = new ArrayList<>();
        List<String> taskTopicSeatsUserIds = new ArrayList<>();
        String reporterId = null;


        for (TaskTopic taskTopic : taskTopics) {

            //对关联信息进行过滤
            reportersList = reporters.stream().filter(reporter -> reporter.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());
            seatUsersList = seatUsers.stream().filter(seatUser -> seatUser.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());
            taskTopicDetailList = taskTopicDetails.stream().filter(taskTopicDetail -> taskTopicDetail.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());

            //对关联信息进行筛选
            String reporterList = reportersList.stream().map(TaskTopicReporter::getNickName).collect(Collectors.joining(","));
            String seatUserList = seatUsersList.stream().map(TaskTopicSeatsUser::getNickName).collect(Collectors.joining(","));
            completedTaskTopicDetailList = taskTopicDetailList.stream().filter(taskTopicDetail -> taskTopicDetail.getStatus().equals(TaskTopicDetailsEnum.completed.getValue())).collect(Collectors.toList());
            String completedTaskTopic = completedTaskTopicDetailList.size() + "/" + taskTopicDetailList.size() + "项";
            taskTopicSeatsUserIds = seatUsersList.stream().map(TaskTopicSeatsUser::getUserId).collect(Collectors.toList());

            if (CollectionUtils.isNotEmpty(reportersList)) {
                reporterId = reportersList.get(0).getUserId();
                taskTopic.setReporterId(reporterId);
            }

            if (CollectionUtils.isNotEmpty(taskTopicSeatsUserIds)) {
                taskTopic.setTaskTopicSeatsUserIds(taskTopicSeatsUserIds);
            }

            //存储关联信息
            taskTopic.setReporterName(reporterList);
            taskTopic.setSeatsuser(seatUserList);
            taskTopic.setCompletedTaskNum(completedTaskTopic);

        }

        result.put("taskTopics", taskTopics);
        result.put("total", taskTopicList.getTotal());
        return result;
    }

    @Override
    public TaskTopic getTaskTopicByTaskTopicId(String taskTopicId) {
        //获取任务议题信息
        TaskTopic taskTopic = this.getById(taskTopicId);
        //获取发起的用户名
        if (taskTopic.getOriginatorUserId() != null) {
            User user = userService.getById(taskTopic.getOriginatorUserId());
            taskTopic.setOriginatorUserName(user.getUserName());
        }
        String reporterId = null;

        //获取任务议题关联信息
        List<TaskTopicReporter> taskTopicReporter = taskTopicReporterService.getTaskTopicReporterByTaskTopicId(taskTopicId);
        List<TaskTopicSeatsUser> taskTopicSeatsUser = taskTopicSeatsUserService.getTaskTopicSeatsUserByTaskTopicId(taskTopicId);

        //对关联信息进行筛选
        String reporterList = taskTopicReporter.stream().map(TaskTopicReporter::getNickName).collect(Collectors.joining(","));
        String seatUserList = taskTopicSeatsUser.stream().map(TaskTopicSeatsUser::getNickName).collect(Collectors.joining(","));
        List<String> taskTopicSeatsUserIds = taskTopicSeatsUser.stream().map(TaskTopicSeatsUser::getUserId).collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(taskTopicReporter)) {
            reporterId = taskTopicReporter.get(0).getUserId();
            taskTopic.setReporterId(reporterId);
        }

        if (CollectionUtils.isNotEmpty(taskTopicSeatsUserIds)) {
            taskTopic.setTaskTopicSeatsUserIds(taskTopicSeatsUserIds);
        }

        //获取议题下的文件
        List<TaskTopicDatum> taskTopicDatum = taskTopicDatumService.gettaskTopicDatumsByTaskTopicId(taskTopicId);

        //存储关联信息
        taskTopic.setReporterName(reporterList);
        taskTopic.setSeatsuser(seatUserList);
        taskTopic.setTaskTopicDatum(taskTopicDatum);

        return taskTopic;
    }

    @Override
    public JSONArray getMeetingInfoByTaskTopicId(String taskTopicId) {

        JSONArray result = new JSONArray();

        //获取关联的会议议题信息
        List<MeetingTopic> meetingTopicList = meetingTopicService.findMeetingTopicBytaskTopicId(taskTopicId);

        List<Meeting> meetingList = new ArrayList<>();

        if (CollectionUtils.isNotEmpty(meetingTopicList)) {

            //过滤获取到会议id
            List<String> meetingIds = meetingTopicList.stream().map(MeetingTopic::getMeetingId).collect(Collectors.toList());

            //获取当前议题组成过的会议
            meetingList = meetingService.findMeetingListByMeetingIds(meetingIds);

            //获取当前议题信息
            TaskTopic taskTopic = this.getById(taskTopicId);

            for (Meeting meeting : meetingList) {

                //获取当前会议实际参会人员信息
                List<User> topicUsers = userService.findTopicUserByMeetingId(meeting.getPkid());

                //过滤获取人员名称
                String seatUserList = topicUsers.stream().map(User::getNickname).collect(Collectors.joining(","));

                JSONObject historyMeetingInfo = new JSONObject();

                historyMeetingInfo.put("meetingName", meeting.getMeetingName());
                historyMeetingInfo.put("topicName", taskTopic.getTopicName());
                historyMeetingInfo.put("openTime", meeting.getOpenTime());
                historyMeetingInfo.put("closeTime", meeting.getCloseTime());
                historyMeetingInfo.put("seatUserList", seatUserList);
                historyMeetingInfo.put("topicContent", taskTopic.getTopicContent());
                historyMeetingInfo.put("meetingId", meeting.getPkid());

                result.add(historyMeetingInfo);
            }

        }

        return result;
    }

    @Override
    public void delAllTaskTopic(List<String> deleteId, String rootPath) {

        //删除任务议题关联的汇报人
        taskTopicReporterService.delReporterNameByTaskTopicIds(deleteId);

        //删除任务议题关联的参会人员
        taskTopicSeatsUserService.delSeatsUserByTaskTopicIds(deleteId);

        //删除任务议题关联的任务
        taskTopicDetailsService.delTasksByTaskTopicIds(deleteId);

        //删除任务议题关联的文件
        taskTopicDatumService.delTaskTopicDatumByTaskTopicIds(deleteId, rootPath);

        //删除任务议题
        taskTopicMapper.delTaskTopicByTaskTopicIds(deleteId);

        //删除流程
        for (String delete : deleteId) {
            tblWorkflowRelationService.deleteALLByRelationId(delete);
        }
        //删除任务
        for (String delete : deleteId) {
            tblAssignmentRelationService.deleteAllAssignment(delete);
        }

    }

    @Override
    public List<TaskTopic> getTaskTopicListByTaskTopicIds(List<String> taskTopicIds) {

        return taskTopicMapper.getTaskTopicListByTaskTopicIds(taskTopicIds);
    }

    @Override
    public JSONObject getTaskTopicListByMeetingId(String meetingId) {
        JSONObject result = new JSONObject();

        //获取当前会议的无纸化议题
        List<MeetingTopic> meetingTopicList = meetingTopicService.findAllMeetingTopicByMeetingId(meetingId);

        //过滤掉没有关联任务议题的无纸化议题
        meetingTopicList = meetingTopicList.stream().filter(meetingTopic -> meetingTopic.getTaskTopicId() != null).collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(meetingTopicList)) {

            //获取关联的任务议题id
            List<String> taskTopidIds = meetingTopicList.stream().map(MeetingTopic::getTaskTopicId).collect(Collectors.toList());
            List<TaskTopic> taskTopics = taskTopicMapper.getTaskTopicListByTaskTopicIds(taskTopidIds);

            //过滤获取任务议题id
            List<String> taskTopicIds = taskTopics.stream().map(BaseEntity::getPkid).collect(Collectors.toList());

            //获取当前用户可以查看的任务议题关联的汇报人
            List<TaskTopicReporter> reporters = taskTopicReporterService.getReporterNameByTaskTopicIds(taskTopicIds);

            //获取当前用户可以查看的任务议题关联的列席人员
            List<TaskTopicSeatsUser> seatUsers = taskTopicSeatsUserService.getSeatsUserByTaskTopicIds(taskTopicIds);

            //获取议题下的任务
            List<TaskTopicDetails> taskTopicDetails = taskTopicDetailsService.getTasksByTaskTopicIds(taskTopicIds);

            List<TaskTopicReporter> reportersList = new ArrayList<>();
            List<TaskTopicSeatsUser> seatUsersList = new ArrayList<>();
            List<TaskTopicDetails> taskTopicDetailList = new ArrayList<>();
            List<TaskTopicDetails> completedTaskTopicDetailList = new ArrayList<>();
            List<String> taskTopicSeatsUserIds = new ArrayList<>();
            String reporterId = null;


            for (TaskTopic taskTopic : taskTopics) {

                //对关联信息进行过滤
                reportersList = reporters.stream().filter(reporter -> reporter.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());
                seatUsersList = seatUsers.stream().filter(seatUser -> seatUser.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());
                taskTopicDetailList = taskTopicDetails.stream().filter(taskTopicDetail -> taskTopicDetail.getTaskTopicId().equals(taskTopic.getPkid())).collect(Collectors.toList());

                //对关联信息进行筛选
                String reporterList = reportersList.stream().map(TaskTopicReporter::getNickName).collect(Collectors.joining(","));
                String seatUserList = seatUsersList.stream().map(TaskTopicSeatsUser::getNickName).collect(Collectors.joining(","));
                completedTaskTopicDetailList = taskTopicDetailList.stream().filter(taskTopicDetail -> taskTopicDetail.getStatus().equals(TaskTopicDetailsEnum.completed.getValue())).collect(Collectors.toList());
                String completedTaskTopic = completedTaskTopicDetailList.size() + "/" + taskTopicDetailList.size() + "项";
                taskTopicSeatsUserIds = seatUsersList.stream().map(TaskTopicSeatsUser::getUserId).collect(Collectors.toList());

                if (CollectionUtils.isNotEmpty(reportersList)) {
                    reporterId = reportersList.get(0).getUserId();
                }

                if (CollectionUtils.isNotEmpty(taskTopicSeatsUserIds)) {
                    taskTopic.setTaskTopicSeatsUserIds(taskTopicSeatsUserIds);
                }

                //存储关联信息
                taskTopic.setReporterName(reporterList);
                taskTopic.setSeatsuser(seatUserList);
                taskTopic.setCompletedTaskNum(completedTaskTopic);
                taskTopic.setReporterId(reporterId);

            }

            result.put("taskTopics", taskTopics);
            result.put("total", taskTopics.size());
            return result;
        } else {
            result.put("taskTopics", null);
            result.put("total", 0);
            return result;
        }
    }


    @Override
    public List<TaskTopic> queryTaskTopicByIds(List<String> taskTopicIds) {
        return taskTopicMapper.queryTaskTopicByIds(taskTopicIds);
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
//                                            .workflowNodeId(tblWorkflowNode.getPkid())
                                            .workflowId(workflowId)
                                            .workflowNodeId(node.getPkid())
                                            .workflowApprovalStatus(WorkflowApprovalStatusEnum.PENDING.getValue())
                                            .approvalUser(approvalUsers)
                                            .build();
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
