//package com.deskmedia.api.system;
//
//import cn.hutool.core.collection.CollUtil;
//import cn.hutool.core.date.DateUtil;
//import cn.hutool.core.util.StrUtil;
//import com.alibaba.fastjson.JSONObject;
//import com.deskmedia.base.BaseApi;
//import com.deskmedia.base.BaseEntity;
//import com.deskmedia.base.ResultBean;
//import com.deskmedia.base.SystemContextHelper;
//import com.deskmedia.business.assignment.entity.TblAssignmentNode;
//import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;
//import com.deskmedia.business.assignment.service.TblAssignmentNodeExecuteService;
//import com.deskmedia.business.assignment.service.TblAssignmentNodeService;
//import com.deskmedia.business.meeting.entity.CommentImage;
//import com.deskmedia.business.meeting.entity.DatumCommentData;
//import com.deskmedia.business.meeting.entity.Meeting;
//import com.deskmedia.business.meeting.entity.TopicUser;
//import com.deskmedia.business.meeting.service.CommentImageService;
//import com.deskmedia.business.meeting.service.DatumCommentDataService;
//import com.deskmedia.business.meeting.service.MeetingService;
//import com.deskmedia.business.meeting.service.TopicUserService;
//import com.deskmedia.business.user.entity.User;
//import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
//import com.deskmedia.business.workflow.entity.TblWorkflowManage;
//import com.deskmedia.business.workflow.service.TblWorkflowApprovalService;
//import com.deskmedia.business.workflow.service.TblWorkflowManageService;
//import com.deskmedia.enumer.MeetingStatus;
//import com.deskmedia.enumer.MeetingTypeEnum;
//import com.deskmedia.enumer.WorkflowTypeEnum;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.*;
//import java.util.stream.Collectors;
//
//@RestController
//@RequestMapping("index")
//public class IndexApi extends BaseApi {
//
//    @Autowired
//    private TopicUserService topicUserService;
//    @Autowired
//    private TblAssignmentNodeExecuteService assignmentNodeExecuteService;
//    @Autowired
//    private TblAssignmentNodeService assignmentNodeService;
//    @Autowired
//    private TblWorkflowApprovalService workflowApprovalService;
//    @Autowired
//    private DatumCommentDataService datumCommentDataService;
//    @Autowired
//    private CommentImageService commentImageService;
//    @Autowired
//    private MeetingService meetingService;
//    @Autowired
//    private TblWorkflowManageService workflowManageService;
//
//
//    /**
//     * 首页累计统计
//     * @param
//     * @return com.deskmedia.base.ResultBean
//     * @author chenjc
//     * @date 2024-10-22 14:08
//     */
//    @PostMapping("accumulative/statistics")
//    public ResultBean accumulativeStatistics() {
//
//        User contextUser = SystemContextHelper.getContextUser();
//
//        //参与会议数量
//        Weekend<TopicUser> topicUserServiceWeekend = Weekend.of(TopicUser.class);
//        topicUserServiceWeekend.selectProperties(TopicUser::getMeetingId);
//        WeekendCriteria<TopicUser, Object> topicUserServiceObjectWeekendCriteria = topicUserServiceWeekend.weekendCriteria();
//        topicUserServiceObjectWeekendCriteria.andEqualTo(TopicUser::getUserId, contextUser.getPkid());
//        topicUserServiceWeekend.setDistinct(true);
//
//        Set<String> attendMeetingIds = topicUserService.findListByExample(topicUserServiceWeekend).stream().map(TopicUser::getMeetingId).collect(Collectors.toSet());
//        int attendMeetingCount = 0;
//        if(CollUtil.isNotEmpty(attendMeetingIds)){
//
//            Weekend<Meeting> meetingWeekend = Weekend.of(Meeting.class);
//            WeekendCriteria<Meeting, Object> meetingWeekendCriteria = meetingWeekend.weekendCriteria();
//            meetingWeekendCriteria.andIn(BaseEntity::getPkid, attendMeetingIds);
//            meetingWeekendCriteria.andEqualTo(Meeting::getType, MeetingTypeEnum.ORDINARY.getValue());
//            meetingWeekendCriteria.andIn(Meeting::getStatus, Arrays.asList(MeetingStatus.notStarted.getValue(),MeetingStatus.progress.getValue(),MeetingStatus.ended.getValue(),MeetingStatus.prepare.getValue()));
//            attendMeetingCount = meetingService.findCountByExample(meetingWeekend);
//        }
//
//        //参与任务数量
//        Weekend<TblAssignmentNodeExecute> assignmentNodeExecuteWeekend = Weekend.of(TblAssignmentNodeExecute.class);
//        WeekendCriteria<TblAssignmentNodeExecute, Object> assignmentNodeExecuteWeekendCriteria = assignmentNodeExecuteWeekend.weekendCriteria();
//        assignmentNodeExecuteWeekendCriteria.andEqualTo(TblAssignmentNodeExecute::getExecuteUserId, contextUser.getPkid());
//        int attendAssignmentCount = assignmentNodeService.findByIds(assignmentNodeExecuteService.findListByExample(assignmentNodeExecuteWeekend).stream().map(TblAssignmentNodeExecute::getAssignmentNodeId).collect(Collectors.toSet())).stream().map(TblAssignmentNode::getAssignmentId).collect(Collectors.toSet()).size();
//
//
//        //参与审批数量
//        Weekend<TblWorkflowApproval> workflowApprovalWeekend = Weekend.of(TblWorkflowApproval.class);
//        WeekendCriteria<TblWorkflowApproval, Object> workflowApprovalWeekendCriteria = workflowApprovalWeekend.weekendCriteria();
//        workflowApprovalWeekendCriteria.andLike(TblWorkflowApproval::getApprovalUser, "%"+contextUser.getPkid()+"%");
//        int attendApprovalCount = workflowApprovalService.findCountByExample(workflowApprovalWeekend);
//
//
//        //累计批注文件数量
//        Weekend<DatumCommentData> datumCommentDataWeekend = Weekend.of(DatumCommentData.class);
//        WeekendCriteria<DatumCommentData, Object> datumCommentDataWeekendCriteria = datumCommentDataWeekend.weekendCriteria();
//        datumCommentDataWeekendCriteria.andEqualTo(BaseEntity::getCreator, contextUser.getPkid());
//        int commentDatumCount = datumCommentDataService.findCountByExample(datumCommentDataWeekend);
//        Weekend<CommentImage> commentImageWeekend = Weekend.of(CommentImage.class);
//        WeekendCriteria<CommentImage, Object> commentImageWeekendCriteria = commentImageWeekend.weekendCriteria();
//        commentImageWeekendCriteria.andEqualTo(BaseEntity::getCreator, contextUser.getPkid());
//        int commentImageCount = commentImageService.findCountByExample(commentImageWeekend);
//        int commentFileCount  = commentImageCount + commentDatumCount;
//
//        JSONObject countJson = new JSONObject();
//        countJson.put("attendMeetingCount", attendMeetingCount);
//        countJson.put("attendAssignmentCount", attendAssignmentCount);
//        countJson.put("attendApprovalCount", attendApprovalCount);
//        countJson.put("commentFileCount", commentFileCount);
//
//        return new ResultBean(countJson);
//    }
//
//    /**
//     * 审批情况统计
//     * @param
//     * @return com.deskmedia.base.ResultBean
//     * @author chenjc
//     * @date 2024-10-22 14:08
//     */
//    @PostMapping("approval/statistics")
//    public ResultBean approvalStatistics() {
//
//        User contextUser = SystemContextHelper.getContextUser();
//
//
//        //参与审批数量
//        Weekend<TblWorkflowApproval> workflowApprovalWeekend = Weekend.of(TblWorkflowApproval.class);
//        WeekendCriteria<TblWorkflowApproval, Object> workflowApprovalWeekendCriteria = workflowApprovalWeekend.weekendCriteria();
//        workflowApprovalWeekendCriteria.andLike(TblWorkflowApproval::getApprovalUser, "%"+contextUser.getPkid()+"%");
//        Set<String> workflowIds = workflowApprovalService.findListByExample(workflowApprovalWeekend).stream().map(TblWorkflowApproval::getWorkflowId).collect(Collectors.toSet());
//        List<TblWorkflowManage> workflowManageList = workflowManageService.findByIds(workflowIds);
//        Map<Integer, List<TblWorkflowManage>> workflowManageGroup = workflowManageList.stream().collect(Collectors.groupingBy(TblWorkflowManage::getWorkflowType));
//
//        JSONObject countJson = new JSONObject();
//        countJson.put("approvalMeetingCount", Optional.ofNullable(workflowManageGroup.get(WorkflowTypeEnum.MEETING_PROCESS.getValue())).map(List::size).orElse(0));
//        countJson.put("approvalTopicCount", Optional.ofNullable(workflowManageGroup.get(WorkflowTypeEnum.REVIEW_PROCESS.getValue())).map(List::size).orElse(0));
//        countJson.put("approvalAssignmentCount", Optional.ofNullable(workflowManageGroup.get(WorkflowTypeEnum.TASK_PROCESS.getValue())).map(List::size).orElse(0));
//
//        return new ResultBean(countJson);
//    }
//
//    /**
//     * 年度参会统计
//     * @param params
//     * @return com.deskmedia.base.ResultBean
//     * @author chenjc
//     * @date 2024-10-22 14:09
//     */
//    @PostMapping("attendMeeting/statistics")
//    public ResultBean attendMeetingStatistics(@RequestBody JSONObject params) {
//
//        String year = params.getString("year");
//
//        if(StrUtil.isBlank(year)){
//            return error("年份不能为空");
//        }
//
//        List<JSONObject> monthlyMeetingCountList = new ArrayList<>();
//
//        User contextUser = SystemContextHelper.getContextUser();
//
//        //参与会议数量
//        Weekend<TopicUser> topicUserServiceWeekend = Weekend.of(TopicUser.class);
//        topicUserServiceWeekend.selectProperties(TopicUser::getMeetingId);
//        WeekendCriteria<TopicUser, Object> topicUserServiceObjectWeekendCriteria = topicUserServiceWeekend.weekendCriteria();
//        topicUserServiceObjectWeekendCriteria.andEqualTo(TopicUser::getUserId, contextUser.getPkid());
//        topicUserServiceObjectWeekendCriteria.andBetween(BaseEntity::getCreateTime, year.concat("-01-01 00:00:00"), year.concat("-12-31 23:59:59"));
//        topicUserServiceWeekend.setDistinct(true);
//
//        Set<String> attendMeetingIds = topicUserService.findListByExample(topicUserServiceWeekend).stream().map(TopicUser::getMeetingId).collect(Collectors.toSet());
//        if(CollUtil.isNotEmpty(attendMeetingIds)){
//            Weekend<Meeting> meetingWeekend = Weekend.of(Meeting.class);
//            WeekendCriteria<Meeting, Object> meetingWeekendCriteria = meetingWeekend.weekendCriteria();
//            meetingWeekendCriteria.andIn(BaseEntity::getPkid, attendMeetingIds);
//            meetingWeekendCriteria.andEqualTo(Meeting::getType, MeetingTypeEnum.ORDINARY.getValue());
//            meetingWeekendCriteria.andIn(Meeting::getStatus, Arrays.asList(MeetingStatus.notStarted.getValue(),MeetingStatus.progress.getValue(),MeetingStatus.ended.getValue(),MeetingStatus.prepare.getValue()));
//            meetingWeekendCriteria.andBetween(Meeting::getOpenTime, year.concat("-01-01 00:00:00"), year.concat("-12-31 23:59:59"));
//
//            List<Meeting> meetingList = meetingService.findListByExample(meetingWeekend);
//            Map<String, List<Meeting>> monthlyMeetingMap = meetingList.stream().collect(Collectors.groupingBy(e -> DateUtil.format(e.getOpenTime(), "MM")));
//
//            monthlyMeetingMap.forEach((k,v) -> {
//                JSONObject monthlyMeetingCount = new JSONObject();
//                monthlyMeetingCount.put("month", k);
//                monthlyMeetingCount.put("meetingCount", v.size());
//                monthlyMeetingCountList.add(monthlyMeetingCount);
//            });
//
//        }
//        return new ResultBean(monthlyMeetingCountList);
//    }
//}
