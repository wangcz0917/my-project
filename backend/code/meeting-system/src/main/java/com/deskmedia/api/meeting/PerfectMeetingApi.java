package com.deskmedia.api.meeting;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.room.entity.RoomUserRel;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.enumer.MeetingStatus;
import com.deskmedia.enumer.MeetingTypeEnum;
import com.deskmedia.enumer.UserType;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.FormatUtils;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: 完善会议
 *
 * @Author:chenjiacheng
 * @Date:2018/9/4 10:56
 */
@RestController
@RequestMapping("/perfect/meeting")
public class PerfectMeetingApi extends BaseApi {


    @Autowired
    private MeetingService meetingService;
    @Resource
    private RoomUserRelService roomUserRelService;

    /**
     * Created with IntelliJ IDEA.
     * Description: 完善会议列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "完善会议列表", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/list")
    @PreAuthorize("@ss.hasPermission('meeting:perfect:list')")
    public ResultBean start(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        if (StringUtils.isBlank(roomNo)) {
            return error("获取会议室编号失败");
        }
        //当前操作的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");

        String meetingSearch = params.getString("meetingSearch");
        String openTime = params.getString("openTime");
        String endTime = params.getString("endTime");

        Map<String, Object> searchData = new HashMap<>();

        searchData.put("meetingSearch", meetingSearch);
        searchData.put("openDate", openTime);
        searchData.put("closeDate", endTime);
        searchData.put("roomNos", Collections.singletonList(boardroom.getRoomNo()));
        //只查询未启用的
        searchData.put("statuses", Collections.singletonList(MeetingStatus.enabled.getValue()));
        //会议类型是普通会议
        searchData.put("type", MeetingTypeEnum.ORDINARY.getValue());

        //查找当前会议室的管理人员
        List<String> roomUserRelIds = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                .eq(RoomUserRel::getRoomNo, roomNo)).stream().map(RoomUserRel::getUserId).collect(Collectors.toList());
        //非超管或系统管理员或会议室管理员只查看自己相关的会议
        if (!UserType.superManager.getValue().equals(currSysUser().getUserType()) && !roomUserRelIds.contains(currSysUser().getPkid())) {
            searchData.put("meetingOwnUserId", currSysUser().getPkid());
        }
        IPage<Meeting> meetingIPage = meetingService.findMeetingPage(searchData, pageNo, pageSize);
        List<Meeting> meetingList = meetingIPage.getRecords();
        for (Meeting meeting : meetingList) {
            meeting.setMeetingName(FormatUtils.formatMeetingName(meeting.getMeetingName()));
        }

        //隐藏保密会议名
        meetingService.shadowSecrecyMeetingName(meetingIPage.getRecords());

        return new ResultBean(meetingIPage);
    }

}
