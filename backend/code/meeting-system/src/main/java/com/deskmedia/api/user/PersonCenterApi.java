package com.deskmedia.api.user;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;
import com.deskmedia.business.assignment.service.TblAssignmentNodeExecuteService;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.DatumCommentDataService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.TopicUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/personCenter")
public class PersonCenterApi {

    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private TblAssignmentNodeExecuteService tblAssignmentNodeExecuteService;
    @Autowired
    private DatumCommentDataService datumCommentDataService;


    /**
     * 获取个人数据统计
     *
     * @param params
     * @return
     */
    @PostMapping("/getAllCount")
    public ResultBean getAllCount(@RequestBody JSONObject params) {
        JSONObject resultJson = new JSONObject();
        //查询会议数量
        String userId = params.getString("userId");
//        TopicUser topicUser = new TopicUser();
//        topicUser.setUserId(userId);
        long meetingCount = topicUserService.count(new LambdaQueryWrapperX<TopicUser>()
                .eq(TopicUser::getUserId, userId));
        resultJson.put("meetingCount", meetingCount);
        //查询任务完成数量
//        TblAssignmentNodeExecute tblAssignmentNodeExecute = TblAssignmentNodeExecute.builder()
//                .executeUserId(userId)
//                .completeStatus(1)
//                .build();
        long assignmentCount = tblAssignmentNodeExecuteService.count(new LambdaQueryWrapperX<TblAssignmentNodeExecute>()
                .eq(TblAssignmentNodeExecute::getExecuteUserId, userId)
                .eq(TblAssignmentNodeExecute::getCompleteStatus, 1));
        resultJson.put("assignmentCount", assignmentCount);
        //参会准时率，暂空
        resultJson.put("attendanceRate", null);
        //累积批注文件数
        Integer annotationFileCount = datumCommentDataService.getFileDatumCommentByUser(userId).size();
        resultJson.put("annotationFileCount", annotationFileCount);
        return new ResultBean(resultJson);
    }

    /**
     * 获取个人年度参会信息
     *
     * @param params
     * @return
     */
    @PostMapping("/getYearMeetingData")
    public ResultBean getYearMeetingData(@RequestBody JSONObject params) {
        String userId = params.getString("userId");
        Integer year = params.getInteger("year");
        List<Map<String, Integer>> mapList = topicUserService.getMeetingStatistics(userId, year);
        return new ResultBean(mapList);
    }


}
