package com.deskmedia.handle;

import com.alibaba.fastjson.JSON;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.service.RoleService;
import com.deskmedia.enumer.*;
import com.deskmedia.business.meeting.mapper.MeetingMapper;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.dto.JobDTO;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.socket.SocketSend;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.JobHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author: chenjh
 * @date: 2021/6/29 10:15
 */
@Component
@JobHandler("noticeEndHandler")
public class NoticeEndHandler extends IJobHandler {

    @Autowired
    private MeetingMapper meetingMapper;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private RoleService roleService;

    @Override
    public ReturnT<String> execute(String s) {
        JobDTO jobDTO = JSON.parseObject(s, JobDTO.class);
        String id = jobDTO.getRelId();
        Meeting meeting = meetingMapper.selectById(id);
        Role roleByCode = roleService.getRoleByCode(ConstKit.CHAIRPERSON);
        if (meeting != null) {

            Boardroom primaryBoardroom = roomMeetingService.findPrimaryBoardroomByMeetingId(meeting.getPkid());
            List<String> userids = topicUserService.getEmceeByMeetingId(id,roleByCode.getPkid());
            String[] userArray = new String[userids.size()];
            int i = 0;
            for (String userId : userids){
                userArray[i++] = userId;
            }
            String socketDownloadCommand ="";
            if(userids.size()>0){
                //通知客户端加载资料
                socketDownloadCommand = SocketSend.composeSendInfo(ReturnSocketTypeEnum.REMIND_END.getDataMarking(), "距离会议结束时间还剩五分钟，请把握进程", null, null, userArray, null);
            }else{
                socketDownloadCommand = SocketSend.composeSendInfo(ReturnSocketTypeEnum.REMIND_END.getDataMarking(), "距离会议结束时间还剩五分钟，请把握进程", null, id, null, new Integer[]{ClientType.ELEVATOR.getValue()});
            }

            //获取websocket配置
            WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfig(primaryBoardroom.getPkid());
            if (defaultWebSocketConfig == null) {
                return IJobHandler.FAIL_TIMEOUT;
            }
            // 请求的websocket地址
            String address = defaultWebSocketConfig.getAddress();
            // 判断是否开启了内部ip地址配置
            if (ConstKit.DEFAULT_TYPE_ONE == defaultWebSocketConfig.getIsOpenInternalAddress()) {
                // 是开启则获取内部的websocketIP地址
                address = defaultWebSocketConfig.getInternalAddress();
            }
            // 发送命令
            SocketSend.sendSimple(address, socketDownloadCommand);
        }
        return IJobHandler.SUCCESS;
    }

}
