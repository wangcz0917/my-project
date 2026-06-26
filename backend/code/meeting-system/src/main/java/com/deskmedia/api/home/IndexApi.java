package com.deskmedia.api.home;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.*;
import com.deskmedia.business.assignment.entity.TblAssignmentNode;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;
import com.deskmedia.business.assignment.service.TblAssignmentNodeExecuteService;
import com.deskmedia.business.assignment.service.TblAssignmentNodeService;
import com.deskmedia.business.meeting.entity.CommentImage;
import com.deskmedia.business.meeting.entity.DatumCommentData;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.CommentImageService;
import com.deskmedia.business.meeting.service.DatumCommentDataService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import com.deskmedia.business.workflow.entity.TblWorkflowManage;
import com.deskmedia.business.workflow.service.TblWorkflowApprovalService;
import com.deskmedia.business.workflow.service.TblWorkflowManageService;
import com.deskmedia.dto.UserMeetingStatisticsDayDTO;
import com.deskmedia.dto.UserMeetingStatisticsMonthDTO;
import com.deskmedia.enumer.MeetingStatus;
import com.deskmedia.enumer.MeetingTypeEnum;
import com.deskmedia.enumer.WorkflowTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("home")
public class IndexApi extends BaseApi {

    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private TblAssignmentNodeExecuteService assignmentNodeExecuteService;
    @Autowired
    private TblAssignmentNodeService assignmentNodeService;
    @Autowired
    private TblWorkflowApprovalService workflowApprovalService;
    @Autowired
    private DatumCommentDataService datumCommentDataService;
    @Autowired
    private CommentImageService commentImageService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private TblWorkflowManageService workflowManageService;


    /**
     * 首页累计统计
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024-10-22 14:08
     */
    @PostMapping("accumulative/statistics")
    public ResultBean accumulativeStatistics() {

        User contextUser = SystemContextHelper.getContextUser();

        //参与会议数量
        LambdaQueryWrapperX<TopicUser> topicUserLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        topicUserLambdaQueryWrapperX.select(TopicUser::getMeetingId);
        topicUserLambdaQueryWrapperX.eq(TopicUser::getUserId, contextUser.getPkid());
        Set<String> attendMeetingIds = topicUserService.list(topicUserLambdaQueryWrapperX).stream().distinct().map(TopicUser::getMeetingId).collect(Collectors.toSet());


        long attendMeetingCount = 0;
        if (CollUtil.isNotEmpty(attendMeetingIds)) {
            LambdaQueryWrapperX<Meeting> meetingLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
            meetingLambdaQueryWrapperX.in(Meeting::getPkid, attendMeetingIds);
            meetingLambdaQueryWrapperX.eq(Meeting::getType, MeetingTypeEnum.ORDINARY.getValue());
            meetingLambdaQueryWrapperX.in(Meeting::getStatus, Arrays.asList(MeetingStatus.notStarted.getValue(), MeetingStatus.progress.getValue(), MeetingStatus.ended.getValue(), MeetingStatus.prepare.getValue()));
            attendMeetingCount = meetingService.count(meetingLambdaQueryWrapperX);


        }
        Set<String> assignmentNodeIds = assignmentNodeExecuteService.list(new LambdaQueryWrapperX<TblAssignmentNodeExecute>()
                .eq(TblAssignmentNodeExecute::getExecuteUserId, contextUser.getPkid())).stream().map(TblAssignmentNodeExecute::getAssignmentNodeId).collect(Collectors.toSet());
        //参与任务数量
        int attendAssignmentCount = 0;
        if (CollectionUtil.isNotEmpty(assignmentNodeIds)) {
            attendAssignmentCount = assignmentNodeService.listByIds(assignmentNodeIds)
                    .stream().map(TblAssignmentNode::getAssignmentId)
                    .collect(Collectors.toSet()).size();
        }


        //参与审批数量
        LambdaQueryWrapperX<TblWorkflowApproval> tblWorkflowApprovalLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        tblWorkflowApprovalLambdaQueryWrapperX.like(TblWorkflowApproval::getApprovalUser, contextUser.getPkid());
        long attendApprovalCount = workflowApprovalService.count(tblWorkflowApprovalLambdaQueryWrapperX);


        //累计批注文件数量
        LambdaQueryWrapperX<DatumCommentData> datumCommentDataLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        datumCommentDataLambdaQueryWrapperX.eq(DatumCommentData::getCreator, contextUser.getPkid());
        long commentDatumCount = datumCommentDataService.count(datumCommentDataLambdaQueryWrapperX);

        LambdaQueryWrapperX<CommentImage> commentImageLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        commentImageLambdaQueryWrapperX.eq(CommentImage::getCreator, contextUser.getPkid());
        long commentImageCount = commentImageService.count(commentImageLambdaQueryWrapperX);

        long commentFileCount = commentImageCount + commentDatumCount;

        JSONObject countJson = new JSONObject();
        countJson.put("attendMeetingCount", attendMeetingCount);
        countJson.put("attendAssignmentCount", attendAssignmentCount);
        countJson.put("attendApprovalCount", attendApprovalCount);
        countJson.put("commentFileCount", commentFileCount);

        return new ResultBean(countJson);
    }

    /**
     * 审批情况统计
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024-10-22 14:08
     */
    @PostMapping("approval/statistics")
    public ResultBean approvalStatistics() {

        User contextUser = SystemContextHelper.getContextUser();


        //参与审批数量
        LambdaQueryWrapperX<TblWorkflowApproval> tblWorkflowApprovalLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        tblWorkflowApprovalLambdaQueryWrapperX.like(TblWorkflowApproval::getApprovalUser, contextUser.getPkid());
        Set<String> workflowIds = workflowApprovalService.list(tblWorkflowApprovalLambdaQueryWrapperX).stream().map(TblWorkflowApproval::getWorkflowId).collect(Collectors.toSet());

        int approvalMeetingCount = 0;
        int approvalTopicCount = 0;
        int approvalAssignmentCount = 0;

        JSONObject countJson = new JSONObject();
        if (CollectionUtil.isNotEmpty(workflowIds)) {
            List<TblWorkflowManage> workflowManageList = workflowManageService.listByIds(workflowIds);
            Map<Integer, List<TblWorkflowManage>> workflowManageGroup = workflowManageList.stream().collect(Collectors.groupingBy(TblWorkflowManage::getWorkflowType));

            approvalMeetingCount = Optional.ofNullable(workflowManageGroup.get(WorkflowTypeEnum.MEETING_PROCESS.getValue())).map(List::size).orElse(0);
            approvalTopicCount = Optional.ofNullable(workflowManageGroup.get(WorkflowTypeEnum.REVIEW_PROCESS.getValue())).map(List::size).orElse(0);
            approvalAssignmentCount = Optional.ofNullable(workflowManageGroup.get(WorkflowTypeEnum.TASK_PROCESS.getValue())).map(List::size).orElse(0);

        }
        countJson.put("approvalMeetingCount", approvalMeetingCount);
        countJson.put("approvalTopicCount", approvalTopicCount);
        countJson.put("approvalAssignmentCount", approvalAssignmentCount);

        return new ResultBean(countJson);
    }





    /**
     * 获取用户参会统计（月度）
     */
    @PostMapping("meetingStatistics/day")
    public ResultBean meetingStatisticsDay(@RequestBody JSONObject params) {

        String userId = params.getString("userId");
        String startDate = params.getString("startDate");
        String endDate = params.getString("endDate");

        if (StrUtil.isBlank(userId)) {
            return error("用户id不能为空");
        }

        if (StrUtil.isBlank(startDate) || StrUtil.isBlank(endDate)) {
            return error("开始时间或结束时间不能为空");
        }

        List<UserMeetingStatisticsDayDTO> statisticsDayDTOS = meetingService.findUserMeetingStatisticsDay(userId, startDate, endDate);
        return new ResultBean(statisticsDayDTOS);
    }


    /**
     * 获取用户参会统计（年度）
     */
    @PostMapping("meetingStatistics/month")
    public ResultBean meetingStatisticsMonth(@RequestBody JSONObject params) {

        String userId = params.getString("userId");
        String year = params.getString("year");

        if (StrUtil.isBlank(userId)) {
            return error("用户id不能为空");
        }

        if (StrUtil.isBlank(year)) {
            return error("年份不能为空");
        }

        List<UserMeetingStatisticsMonthDTO> statisticsMonthDTOS = meetingService.findUserMeetingStatisticsMonth(userId, year);
        return new ResultBean(statisticsMonthDTOS);
    }

    /**
     * 查询我参加的会议（只是当前人员作为参会人员参加的会议）
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author zhuzhengshuai
     * @date 2024/12/11
     */
    @PostMapping("/getMyMeetingList")
    public ResultBean getMyMeetingList(@RequestBody JSONObject params){
        // 分页页号
        int pageNo = params.getIntValue("pageNo");
        // 一页显示多少数据
        int pageSize = params.getIntValue("pageSize");
        // 会议模糊查询条件
        String meetingSearch = params.getString("meetingSearch");
        // 从时间条件
        String openTime = params.getString("openTime");
        // 到时间条件
        String endTime = params.getString("endTime");
        //会议室编号
        String rooms = params.getString("roomNo");
        //会议室Id
        Integer meetingId = params.getInteger("meetingId");
        // 参数对象
        Map<String, Object> searchData = new HashMap<>();
        // 放入会议模糊查询条件
        searchData.put("meetingSearch", meetingSearch);
        // 放入从时间条件
        searchData.put("openDate", openTime);
        // 放入到时间条件
        searchData.put("closeDate", endTime);
        // 不查询会议状态限制,不查询已取消、禁用、预开始、未启用、审核中、审核拒绝的状态
        searchData.put("notStatus", new Integer[]{MeetingStatus.enabled.getValue(), MeetingStatus.canceled.getValue(), MeetingStatus.disable.getValue(), MeetingStatus.prepare.getValue(), MeetingStatus.SHZ.getValue(), MeetingStatus.SHJJ.getValue()});
        // 会议类型是普通会议
        searchData.put("type", ConstKit.DEFAULT_TYPE_ONE);
        // 会议室编号
        searchData.put("roomNo", rooms);
        // 会议Id
        searchData.put("meetingId", meetingId);

        // 会议状态
        searchData.put("status", params.getJSONArray("status"));
        User user = currSysUser();
        // 人员密级
        Integer userEncryptLevel = user.getEncryptLevel();
        // 当前用户人员id
        searchData.put("userId", user.getPkid());
        //人员密级(人员密级)
        searchData.put("userEncryptLevel", userEncryptLevel);

        // 分页条件查询
        IPage<Meeting> meetingIPage = meetingService.getMyMeetingListPage(searchData, pageNo, pageSize);
        // 返回数据
        return new ResultBean(meetingIPage);
    }
}
