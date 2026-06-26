package com.deskmedia.business.other.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTemplate;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.mapper.MeetingMapper;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTemplateService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.other.service.XxmAiService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.mapper.BoardroomMapper;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.shout.service.ShoutSeverService;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.mapper.UserMapper;
import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.business.vote.service.VoteService;
import com.deskmedia.dto.MeetingCopyDTO;
import com.deskmedia.dto.MeetingDetailDTO;
import com.deskmedia.dto.MeetingStatusUpdateControlDTO;
import com.deskmedia.dto.XxmAiDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.utils.EnumInfoUtils;
import com.deskmedia.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class XxmAiServiceImpl extends BaseServiceImpl<MeetingMapper, Meeting> implements XxmAiService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private ShoutSeverService shoutSeverService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private BoardroomMapper boardroomMapper;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private MeetingMapper meetingMapper;
    @Autowired
    private VoteService voteService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private FileUtils fileUtils;


    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${upload.url}")
    private String uploadUrl;

    @Override
    public void xxmAiInitialize(XxmAiDTO xxmAiDTO, String roomNo) {

        /*Optional<Meeting> meetingOptional = Optional.ofNullable(meetingService.findInitMeeting(roomNo));
        WebSocketConfig webSocketConfig = webSocketConfigService.findRoomWebSocketConfigByRoomNo(roomNo);
        if (xxmAiDTO.getWordsId() != null) {
            // 固定词汇控制
            wordsControl(xxmAiDTO.getWordsId(), roomNo, meetingOptional.orElse(new Meeting()).getPkid(), webSocketConfig);
        } else {
            Boardroom boardroom = boardroomMapper.findBoardroomByRoomNo(roomNo);
            XxmActionEnum xxmActionEnum = EnumInfoUtils.getEnumByValue(xxmAiDTO.getActionId(), XxmActionEnum.class);
            switch (xxmActionEnum) {
                case LEFT:
                case DOWN: {
                    if (xxmAiDTO.getActionId() != null && xxmAiDTO.getDeviceId() != null) {
                        // 转换命令和终端类型
                        String[] actions = new String[]{"rise", "decline"};
                        String[] devices = new String[]{"rise", "straw", "table"};
                        if (xxmAiDTO.getDeviceId() >= 2 && xxmAiDTO.getDeviceId() < devices.length + 2) {
                            String action = actions[xxmAiDTO.getActionId() - 1];
                            String device = xxmAiDTO.getDeviceId().equals(XxmDeviceEnum.DEVICE.getValue()) ? "all" : devices[xxmAiDTO.getDeviceId() - 2];
                            String nodeId = xxmAiDTO.getNumber();
                            if (nodeId == null) {
                                // 通过人员获取终端id
                                if (!meetingOptional.isPresent()) {
                                    throw new OtherException("当前无会议，无法使用人员控制");
                                }
                                String userId = xxmAiDTO.getUserId();
                                String meetingId = meetingOptional.get().getPkid();
                                MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
                                List<TopicUser> topicUserList = topicUserService.findTopicUserByMeetingIdAndTopicIdAndUserId(meetingId, meetingTopic.getPkid(), userId);
                                if (topicUserList.isEmpty()) {
                                    throw new OtherException(MessageFormat.format("{0}人员未参加当前会议", xxmAiDTO.getUser()));
                                }
                                nodeId = topicUserList.get(0).getRoomNodeId();
                            }
                            if (BaseEntity.invalidPrimaryKey(nodeId)) {
                                throw new OtherException(MessageFormat.format("{0}人员未入座", xxmAiDTO.getUser()));
                            }
                            log.info("席小媒控制升降：动作[{}]，设备类型[{}]，终端编号[{}]", action, device, nodeId);
                            deviceControlService.sendSignal(boardroom, action, device, Collections.singletonList(nodeId));
                        } else {
                            throw new OtherException(MessageFormat.format("无法识别的设备{0}", xxmAiDTO.getDevice()));
                        }
                    } else {
                        throw new OtherException(MessageFormat.format("缺少参数：actionId[{0}]或deviceId[{1}]", xxmAiDTO.getActionId(), xxmAiDTO.getDeviceId()));
                    }
                }
                break;
                case BIGSCREEN:
                case DOWN_BIGSCREEN:
                case SCREEN:
                case DOWN_SCREEN:
                case SHARE:
                case CANCEL_SHARE: {
                    if (meetingOptional.isPresent()) {
                        String userId = xxmAiDTO.getUserId();
                        if (userId == null) {
                            throw new OtherException("userId不存在");
                        }
                        String meetingId = meetingOptional.get().getPkid();
                        String[] types = new String[]{"bigScreen", "downScreen", "sameScreen", "nodeCloseSameScreen", "shareComment", "closeShare"};
                        String type = types[xxmAiDTO.getActionId() - 3];
                        log.info("席小媒控制同屏协同大屏：人员[{}]，类型[{}]", userId, type);
                        adminControl(meetingId, userId, type, webSocketConfig);
                    } else {
                        throw new OtherException("当前无会议");
                    }
                }
                break;
            }
        }*/
    }

    /**
     * 关键字控制
     *
     * @param wordsId
     * @param meetingId
     * @param webSocketConfig
     * @return void
     * @author yezhendong
     * @date 2020/10/20
     */
    private void wordsControl(String wordsId, String roomNo, String meetingId, WebSocketConfig webSocketConfig) {
        XxmWordEnum xxmWordEnum = EnumInfoUtils.getEnumByValue(wordsId, XxmWordEnum.class);
        log.info("席小媒{}", xxmWordEnum.getName());


        switch (xxmWordEnum) {
            case CREATE_MEETING: {
                // 预约当前开始的两小时会议
                Meeting meeting = bookingMeeting(roomNo);
                if (meeting != null) {
                    // 开始会议
                    startMeeting(roomNo, meeting, webSocketConfig);
                }
            }
            break;
            case ADJOURN: {
                if (StrUtil.isNotEmpty(meetingId) && webSocketConfig != null) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("recessTime", 10);
                    easySendWebsocket("adjournOrder", jsonObject.toJSONString(), meetingId, webSocketConfig);
                }
            }
            break;
            case CANCEL_ADJOURN: {
                if (StrUtil.isNotEmpty(meetingId) && webSocketConfig != null) {
                    easySendWebsocket("cancelAdjournOrder", null, meetingId, webSocketConfig);
                }
            }
            break;
            case ENTER_MEETING: {
                if (StrUtil.isNotEmpty(meetingId) && webSocketConfig != null) {
                    easySendWebsocket("allDoInto", null, meetingId, webSocketConfig);
                }
            }
            break;
            case RESTARTING_SYSTEM: {
                if (StrUtil.isNotEmpty(meetingId) && webSocketConfig != null) {
                    easySendWebsocket("meetingReload", null, meetingId, webSocketConfig);
                }
            }
            break;
            case START_VOTE: {
                if (StrUtil.isNotEmpty(meetingId) && webSocketConfig != null) {
                    changeVoteStatus(meetingId, VoteStatus.progress.getValue(), webSocketConfig);
                }
            }
            break;
            case FINISH_VOTE: {
                if (StrUtil.isNotEmpty(meetingId) && webSocketConfig != null) {
                    changeVoteStatus(meetingId, VoteStatus.ended.getValue(), webSocketConfig);
                }
            }
            break;
            case START_MEETING: {
                startMeeting(roomNo, null, webSocketConfig);
            }
            break;
            case STOP_MEETING: {
                stopMeeting(roomNo, webSocketConfig);
            }
            break;
        }
    }

    public Meeting bookingMeeting(String roomNo) {


        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        if (boardroom == null) {
            throw new OtherException("未获取到会议室信息");
        }
        MeetingTemplate defaultMeetingTemplate = meetingTemplateService.list(new LambdaQueryWrapperX<MeetingTemplate>()
                .eq(MeetingTemplate::getIsDefault, true)
                .eq(MeetingTemplate::getTenantId, boardroom.getTenantId())).stream().findFirst().orElse(null);

        // 获取模板信息
        if (defaultMeetingTemplate == null) {
            throw new OtherException("请联系管理员设置默认会议模板");
        }

        // 获取超级管理员的用户信息
        User user = userMapper.findUserInfoByUserType(Collections.singletonList(UserType.superManager.getValue()));
        // 开始时间往后两小时为结束时间
        LocalDateTime openTime = LocalDateTime.now();
        LocalDateTime closeTime = openTime.plusHours(2);
        String openTimeStr = DateTimeFormatter.ofPattern(ConstKit.DEFAULT_DATE_FORMAT).format(openTime);
        String closeTimeStr = DateTimeFormatter.ofPattern(ConstKit.DEFAULT_DATE_FORMAT).format(closeTime);
        MeetingCopyDTO meetingCopyDto = new MeetingCopyDTO();
        MeetingDetailDTO meetingDetailDTO = new MeetingDetailDTO();
        meetingCopyDto.setTemplateMeetingId(defaultMeetingTemplate.getRelMeetingId());
        meetingCopyDto.setOpenTime(Date.from(openTime.atZone(ZoneId.systemDefault()).toInstant()));
        meetingCopyDto.setCloseTime(Date.from(closeTime.atZone(ZoneId.systemDefault()).toInstant()));
        meetingCopyDto.setMeetingName(openTimeStr + "~" + closeTimeStr + "会议");
        meetingCopyDto.setCreator(user.getPkid());
        meetingCopyDto.setMainRoomNo(roomNo);
        meetingCopyDto.setEncryptLevel(1);
        meetingCopyDto.setIntroduction("");
        // 大屏欢迎词，用于预开始会议大屏显示的内容
        meetingDetailDTO.setBigScreenWelcome("");

        meetingCopyDto.setCheckUser(true);
        meetingCopyDto.setCheckTopic(true);
        meetingCopyDto.setCheckDatum(true);
        meetingCopyDto.setCheckVote(true);

        try {
            Meeting meeting = meetingService.copyMeetingInfo(meetingCopyDto, uploadRoot + FilePathEnum.cut_img_path.getValue(), uploadRoot + FilePathEnum.layout_template_path.getValue(), user);
            String newMeetingId = meeting.getPkid();
            if (newMeetingId != null) {
                roomMeetingService.saveRoomMeeting(newMeetingId, roomNo, null);
                //设置状态为未开始
                Meeting meetingInfo = meetingService.getById(newMeetingId);
                meetingInfo.setStatus(MeetingStatus.notStarted.getValue());
                meetingService.updateById(meetingInfo);
                return meetingInfo;
            }
        } catch (Exception e) {
            throw new OtherException("创建会议失败", e);
        }
        return null;
    }

    public void startMeeting(String roomNo, Meeting meetingByMinIntervalTime, WebSocketConfig webSocketConfig) {
        Thread thread = null;
        // 未传入meeting则获取离当前时间最近的未开始会议
        if (meetingByMinIntervalTime == null) {
            meetingByMinIntervalTime = meetingMapper.findMeetingByMinIntervalTime(roomNo, Collections.singletonList(MeetingStatus.notStarted.getValue()), MeetingTypeEnum.ORDINARY.getValue(), BoardRoomStatus.enabled.getValue());
        }
        try {
            // 判空
            if (meetingByMinIntervalTime == null) {
                throw new OtherException("当前会议室下没有未开始的会议");
            }
            if (StrUtil.isNotEmpty(meetingByMinIntervalTime.getPkid())) {


                Map<String, Object> params = new HashMap<>();
                params.put("meetingIds", Collections.singletonList(meetingByMinIntervalTime.getPkid()));
                params.put("statuses", Arrays.asList(MeetingStatus.progress.getValue(), MeetingStatus.prepare.getValue()));
                params.put("type", MeetingTypeEnum.ORDINARY.getValue());
                List<Meeting> progressMeeting = meetingService.findMeetingListByParams(params);

                MeetingStatusUpdateControlDTO controlDTO = new MeetingStatusUpdateControlDTO();
                controlDTO.setIsRefreshTable(true);
                meetingService.updateMeetingStatus(meetingByMinIntervalTime.getPkid(), MeetingStatus.progress, controlDTO);
                //在结束会议时将该会议所有的消息状态改为1（已处理）
                for (Meeting meetingItem : progressMeeting) {
                    shoutSeverService.updateContentOfCallByMeetingId(meetingItem.getPkid());
                }

                // 查询该会议下的议题 按照 状态 -> sort -> pkId 排序
                List<MeetingTopic> secondMeetingTopics = this.meetingTopicService.getSortedMeetingTopicsByMeetingId(meetingByMinIntervalTime.getPkid());
                // TODO 判断议题类型时默认议题状态 （数据库没有默认议题字段）
                // 判空
                if (secondMeetingTopics == null || secondMeetingTopics.size() < 1) {
                    return;
                }
                // 设置一个标量,(用来判断是否有议题在进行中)
                boolean flag = true;
                for (MeetingTopic meetingTopic : secondMeetingTopics) {
                    if (MeetingTopicStatus.progress.getValue().equals(meetingTopic.getStatus())) {
                        flag = false;
                        break;
                    }
                }

                if (flag) {
                    // 如果没有进行中的会议，获取要去开始的那个会议
                    MeetingTopic startTopic = secondMeetingTopics.get(0);
                    startTopic.setStatus(MeetingTopicStatus.progress.getValue());
                    this.meetingTopicService.updateById(startTopic);
                }


                //获取会议单位
                MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingByMinIntervalTime.getPkid());
                boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);


                // 会议模式下
                if (isMeetingUnit) {
                    List<MeetingTopic> firstMeetingTopics = this.meetingTopicService.getSortedMeetingTopicsByMeetingId(meetingByMinIntervalTime.getPkid());
                    // 判空
                    if (firstMeetingTopics == null || firstMeetingTopics.size() < 1) {
                        return;
                    }
                    // 所有会议进行中状态重置为进行中
                    firstMeetingTopics.forEach(thisMeetingTopic -> {
                        if (MeetingTopicStatus.regular.getValue() != thisMeetingTopic.getStatus()) {
                            thisMeetingTopic.setStatus(MeetingTopicStatus.regular.getValue());
                            this.meetingTopicService.updateById(thisMeetingTopic);
                        }
                    });
                }
                // 不是预开始的会议刷新桌牌
                if (MeetingStatus.prepare.getValue() != meetingByMinIntervalTime.getStatus()) {
                    Meeting finalMeetingByMinIntervalTime = meetingByMinIntervalTime;
                    thread = new Thread(() -> {
                        try {
                            layoutTemplateService.refreshTablePlate(finalMeetingByMinIntervalTime.getPkid(), true, uploadUrl);
                        } catch (IOException e) {
                            throw new OtherException("发送TCP命令失败");
                        }
                    });
                }
                //会议开始后该会议室人员状态重置
                topicUserService.resetSignStatus(meetingByMinIntervalTime.getPkid());
                // 会议开始后把当前会议中人员之前的签到图片删除
                String meetingSignPath = uploadRoot + FilePathEnum.user_sign_path.getValue() + "/" + meetingByMinIntervalTime.getPkid();
                File file = new File(meetingSignPath);
                fileUtils.deleteFoldersAndFiles(file);


                if (thread != null) {
                    thread.start();
                }
                Meeting meetingCond = new Meeting();
                meetingCond.setPkid(meetingByMinIntervalTime.getPkid());
                meetingCond.setStatus(MeetingStatus.progress.getValue());

                meetingService.updateById(meetingCond);

            }

            // 通知其他端会议开始
            Integer[] clientTypes = new Integer[]{ClientType.SYSTEM.getValue(), ClientType.ELEVATOR.getValue(), ClientType.PAD.getValue(),
                    ClientType.ELEVATOR_BIG_SCREEN.getValue(), ClientType.PAD_BIG_SCREEN.getValue(),
                    ClientType.DOORPLATE.getValue(), ClientType.TEA_ROOM.getValue(), ClientType.WAIT_ROOM.getValue()};
            String[] roomStrings = {roomNo};
            String command = SocketSend.composeSendInfo("meetingStart", null, roomStrings, null, null, clientTypes);
            if (webSocketConfig != null) {
                // 请求的websocket地址
                String address = webSocketConfig.getAddress();
                // 判断是否开启了内部ip地址配置
                if (ConstKit.DEFAULT_TYPE_ONE == webSocketConfig.getIsOpenInternalAddress()) {
                    // 是开启则获取内部的websocketIP地址
                    address = webSocketConfig.getInternalAddress();
                }
                // 发送命令
                SocketSend.sendSimple(address, command);
            }

        } catch (Exception e) {
            throw new OtherException("修改会议状态服务执行出错！", e);
        }
    }

    public void stopMeeting(String roomNo, WebSocketConfig webSocketConfig) {
        Thread thread = null;
        // 获取会议室正在进行中的会议
        Meeting meeting = meetingService.findProceedMeetingByRoomNo(roomNo);
        if (meeting != null) {
            //结束会议
            try {

                //获取会议单位
                MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meeting.getPkid());
                boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);


                // 会议室模式下
                if (isMeetingUnit) {
                    List<MeetingTopic> firstMeetingTopics = this.meetingTopicService.getSortedMeetingTopicsByMeetingId(meeting.getPkid());
                    // 判空
                    if (firstMeetingTopics == null || firstMeetingTopics.isEmpty()) {
                        return;
                    }
                    // 所有会议进行中状态重置为已结束
                    firstMeetingTopics.forEach(thisMeetingTopic -> {
                        if (MeetingTopicStatus.over.getValue() != thisMeetingTopic.getStatus()) {
                            thisMeetingTopic.setStatus(MeetingTopicStatus.over.getValue());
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

                if (thread != null) {
                    thread.start();
                }
                Meeting meetingCond = new Meeting();
                meetingCond.setPkid(meeting.getPkid());
                meetingCond.setStatus(MeetingStatus.ended.getValue());

                meetingService.updateById(meetingCond);


            } catch (Exception e) {
                throw new OtherException("修改会议状态服务执行出错！", e);
            }


            // 通知其他端会议结束
            Integer[] clientTypes = new Integer[]{ClientType.SYSTEM.getValue(), ClientType.ELEVATOR.getValue(), ClientType.PAD.getValue(),
                    ClientType.ELEVATOR_BIG_SCREEN.getValue(), ClientType.PAD_BIG_SCREEN.getValue(),
                    ClientType.DOORPLATE.getValue(), ClientType.TEA_ROOM.getValue(), ClientType.WAIT_ROOM.getValue()};
            String[] roomStrings = {roomNo};
            String command = SocketSend.composeSendInfo("meetingStop", null, roomStrings, null, null, clientTypes);
            if (webSocketConfig != null) {
                // 请求的websocket地址
                String address = webSocketConfig.getAddress();
                // 判断是否开启了内部ip地址配置
                if (ConstKit.DEFAULT_TYPE_ONE == webSocketConfig.getIsOpenInternalAddress()) {
                    // 是开启则获取内部的websocketIP地址
                    address = webSocketConfig.getInternalAddress();
                }
                // 发送命令
                SocketSend.sendSimple(address, command);
            }
        }
    }

    /**
     * 更改投票状态
     *
     * @param meetingId
     * @param webSocketConfig
     * @return void
     * @author yezhendong
     * @date 2020/10/17
     */
    private void changeVoteStatus(String meetingId, int status, WebSocketConfig webSocketConfig) {
        MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
        List<Vote> voteList = voteService.findVotesByMeetingIds(Collections.singletonList(meetingId));
        if (!voteList.isEmpty()) {
            Vote vote = voteList.get(0);
            // 开始、结束投票
            voteService.changeStatus(vote.getPkid(), status);
            JSONObject command = new JSONObject();
            command.put("voteId", vote.getPkid());
            String dataMarking = null;
            if (status == VoteStatus.progress.getValue()) {
                dataMarking = "voteStart";
                command.put("timing", vote.getTiming());
            } else if (status == VoteStatus.ended.getValue()) {
                dataMarking = "voteEnd";
            }
            // 发送websocket
            if (dataMarking != null) {
                String socketDownloadCommand = SocketSend.composeSendInfo(dataMarking, command.toJSONString(), null, meetingId, null, new Integer[]{ClientType.ELEVATOR.getValue(), ClientType.ELEVATOR_BIG_SCREEN.getValue(), ClientType.PAD.getValue()});
                // 请求的websocket地址
                String address = webSocketConfig.getAddress();
                // 判断是否开启了内部ip地址配置
                if (ConstKit.DEFAULT_TYPE_ONE == webSocketConfig.getIsOpenInternalAddress()) {
                    // 是开启则获取内部的websocketIP地址
                    address = webSocketConfig.getInternalAddress();
                }
                // 发送命令
                SocketSend.sendSimple(address, socketDownloadCommand);
            }
        }
    }

    /**
     * 发送简单命令
     *
     * @param command
     * @param meetingId
     * @param webSocketConfig
     * @return void
     * @author yezhendong
     * @date 2020/10/20
     */
    private void easySendWebsocket(String command, String content, String meetingId, WebSocketConfig webSocketConfig) {
        String socketDownloadCommand = SocketSend.composeSendInfo(command, content, null, meetingId, null, new Integer[]{ClientType.ELEVATOR.getValue(), ClientType.ELEVATOR_BIG_SCREEN.getValue(), ClientType.PAD.getValue()});
        // 请求的websocket地址
        String address = webSocketConfig.getAddress();
        // 判断是否开启了内部ip地址配置
        if (ConstKit.DEFAULT_TYPE_ONE == webSocketConfig.getIsOpenInternalAddress()) {
            // 是开启则获取内部的websocketIP地址
            address = webSocketConfig.getInternalAddress();
        }
        // 发送命令
        SocketSend.sendSimple(address, socketDownloadCommand);
    }

    /**
     * 直接通过主持人权限控制人员同屏、大屏、协同
     *
     * @param meetingId       会议id
     * @param userId          人员id
     * @param type            操作类型，'nodeSameScreen': 同屏, 'bigScreen': 大屏, 'shareComment': 协同，'nodeCloseSameScreen': 取消同屏，'downScreen': 下大屏, 'closeShare': 取消协同
     * @param webSocketConfig
     * @return void
     * @author yezhendong
     * @date 2020/10/16
     */
    private void adminControl(String meetingId, String userId, String type, WebSocketConfig webSocketConfig) {
        MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
        List<TopicUser> topicUserList;
        String name;
        if (StrUtil.isEmpty(userId)) {
            // 查找来宾
            name = paramConfigBusinessService.findValueOrEnumDefault(meetingId, MeetingParamConfig.GUEST_NAME);

            List<User> userList = userMapper.findTempUserListByNickName(name);
            List<String> userIds = userList.stream().map(User::getPkid).collect(Collectors.toList());
            topicUserList = topicUserService.findTopicUserByMeetingIdAndTopicIdAndUserIds(meetingId, meetingTopic.getPkid(), userIds);
        } else {
            // 查找人员
            User user = userMapper.selectById(userId);
            name = user.getNickname();
            topicUserList = topicUserService.findTopicUserByMeetingIdAndTopicIdAndUserId(meetingId, meetingTopic.getPkid(), user.getPkid());
        }
        if (topicUserList == null || topicUserList.isEmpty()) {
            throw new OtherException(MessageFormat.format("{0}人员未参加当前会议", name));
        }
        TopicUser topicUser = topicUserList.get(0);
        JSONObject data = new JSONObject();
        data.put("userID", topicUser.getPkid());
        data.put("judge", true);
        data.put("type", type);
        data.put("desc", "");
        // 是否通知到主持人，直接发送命令不通知到主持人数据
        data.put("isNoticeHost", false);
        String socketDownloadCommand = SocketSend.composeSendInfo("adminCheck", data.toJSONString(), null, meetingId, new String[]{topicUser.getPkid()}, null);
        // 请求的websocket地址
        String address = webSocketConfig.getAddress();
        // 判断是否开启了内部ip地址配置
        if (ConstKit.DEFAULT_TYPE_ONE == webSocketConfig.getIsOpenInternalAddress()) {
            // 是开启则获取内部的websocketIP地址
            address = webSocketConfig.getInternalAddress();
        }
        // 发送命令
        SocketSend.sendSimple(address, socketDownloadCommand);
    }
}
