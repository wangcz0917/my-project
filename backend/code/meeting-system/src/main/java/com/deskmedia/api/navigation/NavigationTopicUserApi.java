package com.deskmedia.api.navigation;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.enumer.UserStatus;
import com.deskmedia.business.meeting.entity.MeetingUser;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingUserService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.DepartmentService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.FormatUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * Created with IntelliJ IDEA.
 * Description: 会议向导投票API
 *
 * @Author:chenjiacheng
 * @Date:2018/8/28 9:15
 */
@RestController
@RequestMapping("/navigation/topicuser")
public class NavigationTopicUserApi extends BaseApi {

    @Autowired
    private TopicUserService topicUserService;

    @Autowired
    private UserService userService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private MeetingUserService meetingUserService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;


    @Log(title = "添加会议参会人员", event = LogEvent.save, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/save")
    public ResultBean save(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");
        String userIds = params.getString("userIds");

        if (meetingId == null) {
            throw new OtherException("未获取到会议信息");
        }
        if (StringUtils.isEmpty(userIds)) {
            throw new OtherException("未选择参与会议人员");
        }
        topicUserService.addNavigationJoinMeetingTopicUsers(meetingId, userIds);

        return new ResultBean(0);
    }

    @PostMapping("/del")
    public ResultBean delMeetingTopicUser(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");
        String userId = params.getString("userId");

        if (meetingId == null) {
            throw new OtherException("未获取到会议信息");
        }
        List<TopicUser> topicUsers = topicUserService.findTopicUserByMeetingIdAndTopicIdAndUserId(meetingId, null, userId);
        for(TopicUser topicUser : topicUsers){
            topicUserService.removeById(topicUser.getPkid());
        }
        return new ResultBean(0);
    }

}
