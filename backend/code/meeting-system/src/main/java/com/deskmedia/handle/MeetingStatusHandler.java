package com.deskmedia.handle;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.RoomMeeting;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.dto.MeetingStatusUpdateControlDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.job.meeting.MeetingStatusJobEnum;
import com.deskmedia.dto.JobDTO;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.mapper.MeetingMapper;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.meeting.entity.Meeting;
//import com.deskmedia.business.meeting.entity.MeetingAppoint;
import com.deskmedia.business.meeting.entity.MeetingTopic;
//import com.deskmedia.business.meeting.service.MeetingAppointService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.shout.service.ShoutSeverService;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.exception.OtherException;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.utils.FileUtils;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.JobHandler;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: zhangs
 * @date: 2019/4/29 10:15
 */
@Component
@JobHandler("meetingStatusHandler")
public class MeetingStatusHandler extends IJobHandler {


    @Value("${upload.root}")
    private String uploadRoot;

    @Value("${upload.url}")
    private String uploadUrl;

    @Autowired
    private MeetingMapper meetingMapper;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private ShoutSeverService shoutSeverService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;

    @Autowired
    private FileUtils fileUtils;

    @Override
    public ReturnT<String> execute(String s) {
        Thread thread = null;
        JobDTO jobDTO = JSON.parseObject(s, JobDTO.class);
        String id = jobDTO.getRelId();
        Integer code = (Integer) jobDTO.getData();
//        Example example = new Example(Meeting.class);
//        example.and().andEqualTo("pkid", id);
//        if (code.equals(MeetingStatusJobEnum.KS.getCode())) {
//            example.and().andEqualTo("status", MeetingStatus.notStarted.getValue());
//        } else if (code.equals(MeetingStatusJobEnum.JS.getCode())) {
//            example.and().andEqualTo("status", MeetingStatus.progress.getValue());
//        } else {
//            return IJobHandler.SUCCESS;
//        }
        LambdaQueryWrapperX<Meeting> wrapperX = new LambdaQueryWrapperX<>();
        wrapperX.eq(Meeting::getPkid, id);
        if (code.equals(MeetingStatusJobEnum.KS.getCode())) {
            wrapperX.eq(Meeting::getStatus, MeetingStatus.notStarted.getValue());
        } else if (code.equals(MeetingStatusJobEnum.JS.getCode())) {
            wrapperX.eq(Meeting::getStatus, MeetingStatus.progress.getValue());
        } else {
            return IJobHandler.SUCCESS;
        }
        Meeting meeting = meetingMapper.selectOne(wrapperX);

        //获取会议单位
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meeting.getPkid());
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);

        if (meeting != null) {

            List<RoomMeeting> roomMeetingList = roomMeetingService.findRoomMeetingListByMeetingIds(Collections.singletonList(meeting.getPkid()));
            RoomMeeting roomMeetingPrimary = roomMeetingList.stream().filter(RoomMeeting::getIsPrimary).findFirst().orElse(null);
            Set<String> meetingRoomNos = roomMeetingList.stream().map(RoomMeeting::getRoomNo).collect(Collectors.toSet());
            List<Boardroom> meetingBoardroomList = boardroomService.list(new LambdaQueryWrapperX<Boardroom>()
                    .in(Boardroom::getRoomNo, meetingRoomNos));
            Boardroom wzhBoardroom = meetingBoardroomList.stream().filter(e -> BoardroomTypeEnum.WZH.getCode().equals(e.getType())).findFirst().orElse(null);
            Boardroom primaryBoardroom = meetingBoardroomList.stream().filter(e -> e.getRoomNo().equals(roomMeetingPrimary.getRoomNo())).findFirst().orElse(null);


            /*待更新的*/
            Meeting meetingCond = new Meeting();
            meetingCond.setPkid(meeting.getPkid());
            String socketDownloadCommand = null;
            // 发送pad的命令
            String socketPadCommand = null;
            if (code.equals(MeetingStatusJobEnum.KS.getCode())) {
                socketDownloadCommand = SocketSend.composeSendInfo(WebSocketMarking.meetingStart.value, "", meetingRoomNos.toArray(new String[meetingRoomNos.size()]), null, null, null);

                meetingCond.setStatus(MeetingStatus.progress.getValue());
                meetingCond.setRealOpenTime(new DateTime());

                Map<String, Object> params = new HashMap<>();
                params.put("roomNos", meetingRoomNos);
                params.put("statuses", Arrays.asList(MeetingStatus.progress.getValue(), MeetingStatus.prepare.getValue()));
                params.put("type", MeetingTypeEnum.ORDINARY.getValue());
                List<Meeting> progressMeeting = meetingService.findMeetingListByParams(params);
                /*如果无纸化会议室存在进行中的会议则不执行开始会议任务*/
                if (CollUtil.isEmpty(progressMeeting)) {
                    if (!progressMeeting.get(0).getPkid().equals(id) && wzhBoardroom != null) {
                        return IJobHandler.FAIL_TIMEOUT;
                    }
                }

                MeetingStatusUpdateControlDTO controlDTO = new MeetingStatusUpdateControlDTO();
                controlDTO.setIsRefreshTable(true);
                meetingService.updateMeetingStatus(id, MeetingStatus.progress, controlDTO);

                // pad需要的数据对象
                JSONObject dataContent = new JSONObject();
                // 会议室集合
                dataContent.put("roomNos", meetingRoomNos.toArray(new String[meetingRoomNos.size()]));
                // 发送pad的参数数据
                socketPadCommand = SocketSend.composeSendInfo(WebSocketMarking.meetingStart.value, dataContent.toJSONString(), null, null, null, new Integer[]{ClientType.PAD.getValue(), ClientType.PAD_BIG_SCREEN.getValue()});


                // 查询该会议下的议题 按照 状态 -> sort -> pkId 排序
                List<MeetingTopic> firstMeetingTopics = this.meetingTopicService.getSortedMeetingTopicsByMeetingId(meeting.getPkid());
                // 判断议题数据不为空
                if (CollectionUtil.isEmpty(firstMeetingTopics)) {
                    return null;
                }


                // 会议室模式下
                if (isMeetingUnit) {
                    // 所有会议进行中状态重置为进行中
                    firstMeetingTopics.forEach(thisMeetingTopic -> {
                        if (!MeetingTopicStatus.regular.getValue().equals(thisMeetingTopic.getStatus())) {
                            thisMeetingTopic.setStatus(MeetingTopicStatus.regular.getValue());
                            this.meetingTopicService.updateById(thisMeetingTopic);
                        }
                    });
                } else {
                    // 获取所有议题id集合
                    List<String> topicIds = firstMeetingTopics.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
                    // 创建修改条件对象
//                    Example topicExample = new Example(MeetingTopic.class);
//                    // 条件设置集合id
//                    topicExample.and().andIn("pkid", topicIds);
                    // 修改的对象信息
                    MeetingTopic meetingTopic = new MeetingTopic();
                    // 设置所有议题状态会议模式下为正常，议题模式下设置未开始
                    meetingTopic.setStatus(MeetingTopicStatus.normal.getValue());
                    // 根据条件修改议题状态
                    meetingTopicService.update(meetingTopic, new LambdaQueryWrapperX<MeetingTopic>()
                            .in(MeetingTopic::getPkid, topicIds));
                    // 判断议题模式下修改第一个议题为进行中
                    // 修改第一个议题为进行中
                    MeetingTopic meetingTopic1 = firstMeetingTopics.get(ConstKit.DEFAULT_TYPE_ZERO);
                    // 设置状态
                    meetingTopic1.setStatus(MeetingTopicStatus.progress.getValue());
                    // 修改议题信息
                    meetingTopicService.updateById(meetingTopic1);
                }
                // 不是预开始的会议刷新桌牌
                if (!MeetingStatus.prepare.getValue().equals(meeting.getStatus())) {
                    thread = new Thread(() -> {
                        try {
                            layoutTemplateService.refreshTablePlate(id, true, uploadUrl);
                        } catch (IOException e) {
                            throw new OtherException("发送TCP命令失败");
                        }
                    });
                }
                //会议开始后该会议室人员状态重置
                topicUserService.resetSignStatus(meeting.getPkid());
                // 会议开始后把当前会议中人员之前的签到图片删除
                String meetingSignPath = uploadRoot + FilePathEnum.user_sign_path.getValue() + "/" + meeting.getPkid();
                File file = new File(meetingSignPath);
                fileUtils.deleteFoldersAndFiles(file);
                meeting.setStatus(MeetingStatus.progress.getValue());

                /**
                 * 创建人感监听线程
                 * */
//                new Thread(new BoardroomStatusListenerThread(meeting.getPkid(), meeting.getRoomNo(),MAX_NO_RESPONSE_TIME)).start();


            } else if (code.equals(MeetingStatusJobEnum.JS.getCode())) {
                socketDownloadCommand = SocketSend.composeSendInfo(WebSocketMarking.meetingStop.value, "", null, id, null, null);
                // pad需要的数据对象
                JSONObject dataContent = new JSONObject();
                // 结束的会议id
                dataContent.put("meetingId", id);
                // 发送pad的参数数据
                socketPadCommand = SocketSend.composeSendInfo(WebSocketMarking.meetingStop.value, dataContent.toJSONString(), null, id, null, new Integer[]{ClientType.PAD.getValue(), ClientType.PAD_BIG_SCREEN.getValue()});
                meetingCond.setStatus(MeetingStatus.ended.getValue());
                meetingCond.setRealCloseTime(new DateTime());

                List<MeetingTopic> firstMeetingTopics = this.meetingTopicService.getSortedMeetingTopicsByMeetingId(meeting.getPkid());
                // 判空
                if (firstMeetingTopics == null || firstMeetingTopics.size() < 1) {
                    return null;
                }
                // 会议室模式下
                if (!isMeetingUnit) {
                    // 所有会议进行中状态重置为已结束
                    firstMeetingTopics.forEach(thisMeetingTopic -> {
                        if (!MeetingTopicStatus.over.getValue().equals(thisMeetingTopic.getStatus())) {
                            thisMeetingTopic.setStatus(MeetingTopicStatus.over.getValue());
                            this.meetingTopicService.updateById(thisMeetingTopic);
                        }
                    });
                } else {
                    // 所有会议进行中状态重置为正常
                    firstMeetingTopics.forEach(thisMeetingTopic -> {
                        if (!MeetingTopicStatus.regular.getValue().equals(thisMeetingTopic.getStatus())) {
                            thisMeetingTopic.setStatus(MeetingTopicStatus.regular.getValue());
                            this.meetingTopicService.updateById(thisMeetingTopic);
                        }
                    });
                }
                thread = new Thread(() -> {
                    try {
                        layoutTemplateService.refreshTablePlate(meeting.getPkid(), false, uploadUrl);
                    } catch (IOException e) {
                        throw new OtherException("发送TCP命令失败");
                    }
                });

                //会议结束后根据会议id删除该会议中的人员呼叫信息
                shoutSeverService.delContentOfCallByPkId(meeting.getPkid());
                //会议结束后该会议室人员状态重置
                topicUserService.resetSignStatus(meeting.getPkid());
//                meetingService.sendMsgInMeetChange(meeting.getCreator(),meeting,3);
            }
            //获取websocket配置
            WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfig(primaryBoardroom.getPkid());
            if (defaultWebSocketConfig == null) {
                return IJobHandler.FAIL_TIMEOUT;
            }

            if (thread != null) {
                thread.start();
            }


            boolean res = meetingService.updateById(meetingCond);

            if (res) {
                sendWebsocket(id);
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
            // 发送命令给pad终端
            SocketSend.sendSimple(address, socketPadCommand);
        }
        return IJobHandler.SUCCESS;
    }


    /**
     * @param
     * @name:sendWebsocket
     * @description:会议开始结束通知
     * @author:huangjh
     * @date:2019/9/29 9:59
     * @return:
     */
    private void sendWebsocket(String meetingId) {
        Meeting meeting = meetingMapper.getMeetingById(meetingId);
        if (null != meeting) {

            //MeetingAppoint meetingOrder = new MeetingAppoint();
            //meetingOrder.setMeetingId(meeting.getPkid());
            //meetingOrder = meetingAppointService.queryOne(meetingOrder);
            String userIdStr = StringUtils.join(meeting.getTopicUserList().stream().distinct().map(TopicUser::getUserId).collect(Collectors.toList()), ",");
            if (StringUtils.isNotBlank(userIdStr)) {
                userIdStr += "," + meeting.getCreator();
            } else {
                userIdStr += meeting.getCreator();
            }
//            if(!ObjectUtils.isEmpty(meetingOrder)){
//                userIdStr +=  "," +meetingOrder.getInitiatorUserId();
//            }
            JSONObject socketInfo = new JSONObject();
            socketInfo.put("userIdStr", userIdStr);
            String socketDownloadCommand = SocketSend.composeSendInfo("refreshData", socketInfo.toJSONString(), null, meeting.getPkid(), null, new Integer[]{ClientType.ELEVATOR.getValue(), ClientType.ELEVATOR_BIG_SCREEN.getValue(), ClientType.PAD.getValue()});
            //获取websocket配置
            WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfig(null);
            if (defaultWebSocketConfig == null) {
                throw new OtherException("未获取到websocket配置");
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
    }
}
