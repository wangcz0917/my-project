package com.deskmedia.api.system;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomMeeting;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author yhb
 * @date 2019/5/6
 */

@RestController
@RequestMapping("roomMeeting")
public class RoomMeetingController extends BaseApi {

    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private MeetingService meetingService;


    /**
     * 获取指定会议所属的会议室列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/5/15 15:53
     */
    @PostMapping("meetingRoomList")
    public ResultBean meetingRoomList(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        List<Map<String, Object>> list = new ArrayList<>();
        // 防止传入的会议编号为空
        if (meetingId == null) {
            return error("获取会议信息失败");
        }

        //验证是否有会议访问资格
        boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
        if (!browseQualifiedForUser) {
            return error("您没有权限");
        }

//        RoomMeeting roomMeeting = new RoomMeeting();
//        roomMeeting.setMeetingId(meetingId);

        //查询会议室名称并打包封装
        List<RoomMeeting> roomMeetings = roomMeetingService.list(new LambdaQueryWrapperX<RoomMeeting>()
                .eq(RoomMeeting::getMeetingId, meetingId));
        //获取会议室信息
        Map<String, Boardroom> boardroomMap = new HashMap<>();
        if (!roomMeetings.isEmpty()) {
            boardroomMap = boardroomService.list(new LambdaQueryWrapperX<Boardroom>()
                            .in(Boardroom::getRoomNo, roomMeetings.stream().map(RoomMeeting::getRoomNo).collect(Collectors.toSet())))
                    .stream().collect(Collectors.toMap(Boardroom::getRoomNo, room -> room, (r1, r2) -> r1));
        }

        for (RoomMeeting roomMeetingEach : roomMeetings) {
            Boardroom boardroom = boardroomMap.get(roomMeetingEach.getRoomNo());

            if (boardroom == null) {
                continue;
            }

            Map<String, Object> map = new HashMap<>(16);
            map.put("roomNo", boardroom.getRoomNo());
            map.put("roomName", boardroom.getRoomName());
            map.put("isPrimary", roomMeetingEach.getIsPrimary());

            list.add(map);
        }

        return new ResultBean(list);
    }
}
