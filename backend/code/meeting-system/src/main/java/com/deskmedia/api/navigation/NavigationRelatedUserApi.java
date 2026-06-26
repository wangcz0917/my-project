package com.deskmedia.api.navigation;


import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.MeetingUser;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingUserService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description: 会议向导投票API
 *
 * @Author:chenjiacheng
 * @Date:2018/8/28 9:15
 */
@RestController
@RequestMapping("/navigation/meetingRelatedUser")
public class NavigationRelatedUserApi extends BaseApi {

    @Autowired
    private MeetingUserService meetingUserService;

    @Log(title = "向导添加会议参会人员", event = LogEvent.save, module = MenuEnum.MEETING_MANAGE, methodFullName = "com.deskmedia.business.meeting.service.impl.MeetingUserServiceImpl.saveNavigationRelatedUserLog")
    @PostMapping("/save")
    public ResultBean save(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");
        String userIds = params.getString("userIds");

        if (meetingId == null) {
            throw new OtherException("未获取到会议信息");
        }

        meetingUserService.addNavigationMeetingRelatedUser(meetingId, userIds);
        return new ResultBean();
    }


    @PostMapping("/dels")
    public ResultBean deleteMeetingRelatedUsers(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");
        List<String> userIds = Optional.ofNullable(params.getJSONArray("userIds")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);

        if (meetingId == null) {
            throw new OtherException("未获取到会议信息");
        }
        if (userIds == null) {
            throw new OtherException("未获取到人员编号");
        }
        meetingUserService.deleteMeetingRelatedUsers(meetingId, userIds);
        return new ResultBean();
    }

}
