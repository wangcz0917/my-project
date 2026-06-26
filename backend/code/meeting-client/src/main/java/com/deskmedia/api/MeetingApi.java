package com.deskmedia.api;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.api.request.*;
import com.deskmedia.api.response.*;
import com.deskmedia.auth.AuthInfo;
import com.deskmedia.base.*;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;
import com.deskmedia.business.assignment.service.TblAssignmentNodeExecuteService;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollect;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollectItemRel;
import com.deskmedia.business.mdmcontrol.entity.MdmControlItem;
import com.deskmedia.business.mdmcontrol.entity.MdmControlMeetingRel;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectItemRelService;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectService;
import com.deskmedia.business.mdmcontrol.service.MdmControlItemService;
import com.deskmedia.business.mdmcontrol.service.MdmControlMeetingRelService;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.mapper.MeetingDatumMapper;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.other.service.impl.MessageNoticeService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomMeeting;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateDetail;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateScheme;
import com.deskmedia.business.screenlayout.service.LayoutTemplateDetailService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateSchemeService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.system.entity.SystemFont;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.business.system.service.SystemFontService;
import com.deskmedia.business.system.service.TcpConfigService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.MeetingSaveDto;
import com.deskmedia.dto.MeetingStatusUpdateControlDTO;
import com.deskmedia.dto.TopicSaveDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.socket.SocketSend;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 会议模块
 *
 * @Author chenjiacheng
 * @Date 2019/7/1 10:27
 */
@RestController
@RequestMapping("meeting")
public class MeetingApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(MeetingApi.class);

    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Autowired
    private UserService userService;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private MeetingDatumMapper meetingDatumMapper;
    @Autowired
    private MessageNoticeService messageNoticeService;
    @Autowired
    private MeetingDatumPageService meetingDatumPageService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private ExtendFieldPropertyService extendFieldPropertyService;
    @Autowired
    private TblAssignmentNodeExecuteService tblAssignmentNodeExecuteService;
    @Autowired
    private DatumCommentDataService datumCommentDataService;
    @Autowired
    private MeetingHomeService meetingHomeService;
    @Autowired
    private LayoutTemplateSchemeService layoutTemplateSchemeService;
    @Autowired
    private LayoutTemplateDetailService layoutTemplateDetailService;
    @Autowired
    private MdmControlMeetingRelService mdmControlMeetingRelService;
    @Autowired
    private MdmControlCollectService mdmControlCollectService;
    @Autowired
    private MdmControlCollectItemRelService mdmControlCollectItemRelService;
    @Autowired
    private MdmControlItemService mdmControlItemService;
    @Autowired
    private MeetingMinutesTemplateService meetingMinutesTemplateService;
    @Autowired
    private MeetingMinutesService meetingMinutesService;
    @Autowired
    private SystemFontService systemFontService;
    @Autowired
    private TcpConfigService tcConfigService;
    @Value("${voice.host}")
    public String voiceHost;
    /**
     * 根据条件获取会议列表
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2023/12/26 10:49
     */
    @Log(title = "根据条件获取会议列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("list")
    public ResultBean list(@RequestBody MeetingListRequest request) {
        User contextUser = SystemContextHelper.getContextUser();
        ArrayList<MeetingListResponse> responses = new ArrayList<>();

        List<Integer> meetingStatuses = Optional.ofNullable(request.getMeetingStatuses()).orElseGet(ArrayList::new);
        String openDate = request.getOpenDate();
        String closeDate = request.getCloseDate();
        String openTime = request.getOpenTime();
        String closeTime = request.getCloseTime();
        String creatorId = request.getCreatorId();
        String originatorId = request.getOriginatorId();
        String meetingRelatedUserId = request.getMeetingRelatedUserId();

        Integer pageNo = request.getPageNo();
        Integer pageSize = request.getPageSize();

        Map<String, Object> params = new HashMap<>();
        params.put("meetingAttendUserId", request.getAttendUserId());
        params.put("roomNos", request.getRoomNos());
        params.put("openDate", openDate);
        params.put("closeDate", closeDate);
        params.put("openTime", openTime);
        params.put("closeTime", closeTime);
        params.put("statuses", meetingStatuses);
        params.put("type", MeetingTypeEnum.ORDINARY.getValue());
        params.put("meetingSearch", request.getSearch());
        params.put("creatorId", creatorId);
        params.put("originatorId", originatorId);
        params.put("meetingRelatedUserId", meetingRelatedUserId);


        //默认不分页
        if(pageNo == null || pageSize == null){
            pageNo = 1;
            pageSize = -1;
        }

        List<Meeting> meetingList = meetingService.findMeetingPage(params, pageNo, pageSize).getRecords();

        //获取会议id列表
        List<String> meetingIds = meetingList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
        Map<String, List<RoomMeeting>> meetingRoomMap = roomMeetingService.findRoomMeetingListByMeetingIds(meetingIds).parallelStream().collect(Collectors.groupingBy(RoomMeeting::getMeetingId));

        //发起人主键集合
        Set<String> originatorIds = meetingList.parallelStream().map(Meeting::getOriginator).filter(BaseEntity::validPrimaryKey).collect(Collectors.toSet());
        Map<String, User> userMap = userService.findByIds(new ArrayList<>(originatorIds)).parallelStream().collect(Collectors.toMap(BaseEntity::getPkid, u -> u, (u1, u2) -> u1));

        User emptyUser = new User();

        for (Meeting meeting : meetingList) {
            MeetingListResponse response = MeetingListResponse.entityTo(meeting);
            List<RoomMeeting> roomMeetingList = Optional.ofNullable(meetingRoomMap.get(meeting.getPkid())).orElseGet(ArrayList::new);
            //将主会场设置到第一个元素
            String primaryRoomNo = roomMeetingList.stream().filter(RoomMeeting::getIsPrimary).findFirst().map(RoomMeeting::getRoomNo).orElse(null);
            List<String> meetingRoomNos = Optional.ofNullable(meetingRoomMap.get(meeting.getPkid())).orElseGet(ArrayList::new).stream().map(RoomMeeting::getRoomNo).collect(Collectors.toList());
            meetingRoomNos.add(0, primaryRoomNo);
            meetingRoomNos.removeIf(Objects::isNull);

            User originatorUser = Optional.ofNullable(userMap.get(meeting.getOriginator())).orElse(emptyUser);
            response.setRoomNos(new HashSet<>(meetingRoomNos));
            response.setOriginatorName(originatorUser.getNickname());
            responses.add(response);
        }

        return ok(responses);
    }


    /**
     * 获取会议详细信息
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2023/12/26 15:34
     */
    @Log(title = "获取会议详细信息", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("detail")
    public ResultBean detail(@RequestBody MeetingDetailRequest request) {

        if (StrUtil.isBlank(request.getMeetingId())) {
            return fail("请输入会议id");
        }

        Meeting meeting = meetingService.getById(request.getMeetingId());

        if (meeting == null) {
            return fail("未获取到会议信息");
        }

        //获取会议拓展信息
        Map<String, List<ExtendFieldProperty>> meetingPropertiesMap = extendFieldPropertyService.findListContainValueBusinessIds(Collections.singletonList(meeting.getPkid()), ExtendFieldUseType.meeting);
        List<ExtendFieldProperty> meetingProperties = Optional.ofNullable(meetingPropertiesMap.get(meeting.getPkid())).orElseGet(ArrayList::new);

        //获取会议详细信息
        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);
        //获取会议发起人
        User originatorUser = userService.getById(meeting.getOriginator());

        //获取会议id列表
        List<RoomMeeting> roomMeetingList = roomMeetingService.findRoomMeetingListByMeetingIds(Collections.singletonList(meeting.getPkid()));

        //将主会场设置到第一个元素
        String primaryRoomNo = roomMeetingList.stream().filter(RoomMeeting::getIsPrimary).findFirst().map(RoomMeeting::getRoomNo).orElse(null);
        List<String> meetingRoomNos = roomMeetingList.stream().map(RoomMeeting::getRoomNo).collect(Collectors.toList());
        meetingRoomNos.add(0, primaryRoomNo);

        //转为响应结构
        List<MeetingDetailResponse.ExtendProperty> extendProperties = meetingProperties.stream().map(MeetingDetailResponse::entityTo).collect(Collectors.toList());
        MeetingDetailResponse response = MeetingDetailResponse.entityTo(meeting, meetingDetail);
        response.setOriginatorName(originatorUser.getNickname());
        response.setExtendProperties(extendProperties);
        response.setRoomNos(new HashSet<>(meetingRoomNos));
        return ok(response);
    }


    /**
     * 修改会议状态
     * 开始指定的会议，并将会议所在会议室中的其他会议及其议题结束
     *
     * @return com.deskmedia.base.ResultBean
     * @Author chenjiacheng
     * @Date 2019/7/11 17:34
     */
    @Log(title = "修改会议状态", event = LogEvent.edit, module = MenuEnum.CLIENT)
    @PostMapping("updateStatus")
    public ResultBean updateStatus(@RequestBody MeetingUpdateStatusRequest request) {

        String meetingId = request.getMeetingId();
        Integer status = request.getStatus();

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return fail("请输入需要开始的会议id");
        }

        if (status == null) {
            return fail("请输入会议状态");
        }


        MeetingStatus meetingStatus = MeetingStatus.getMeetingStatusByValue(status);

        if (meetingStatus == null) {
            return fail("请输入正确的会议状态");
        }


        Meeting meeting = meetingService.getById(meetingId);
        if (meeting == null) {
            return fail("未获取到会议信息");
        }

        if (meeting.getStatus().equals(status)) {
            return fail("请勿重复修改");
        }
        //验证会议所在会议室是否被占用
        List<RoomMeeting> meetingBelongToRoomList = roomMeetingService.findRoomMeetingListByMeetingIds(Collections.singletonList(meeting.getPkid()));

        //将会议所在会议室中正在进行中/预开始的会议全部结束
        for (RoomMeeting roomMeeting : meetingBelongToRoomList) {
            Meeting proceedMeetingInTargetRoom = meetingService.findProceedMeetingByRoomNo(roomMeeting.getRoomNo());
            if (proceedMeetingInTargetRoom != null) {
                try{
                    Map<String, Object> vocieParams = new HashMap<>();
                    vocieParams.put("meetingId", meetingId);
                    Map<String, String> headers = cn.hutool.core.map.MapUtil.of(
                            "Auth_code", authCode.get()
                    );
                    /*关闭麦克风*/
                    if(!ObjectUtils.isEmpty(meetingId)){
                        List<Boardroom> boardrooms = roomMeetingService.findBoardroomByMeetingId(meetingId);
                        if(!ObjectUtils.isEmpty(boardrooms)){
                            Boardroom boardroom = boardroomService.findBoardroomByRoomNo(boardrooms.get(0).getRoomNo());
                            if(!ObjectUtils.isEmpty(boardroom)){
                                List<TcpConfig> tcpConfigs = tcConfigService.findRoomTCPConfig(boardroom.getPkid(), ConfigUse.speakHost.getValue());
                                if(!ObjectUtils.isEmpty(tcpConfigs)){
                                    vocieParams.put("ip", tcpConfigs.get(0).getIp());
                                    vocieParams.put("port", tcpConfigs.get(0).getPort());
                                }
                            }
                        }
                    }
                    HttpUtil.createPost(voiceHost + "/mic/closeAllByMeetingId").addHeaders(headers).form(vocieParams).execute().body();
                }catch (Exception e){
                    System.out.println("请求结束语音识别失败："+e.getMessage());
                }
            }
        }

        //修改会议状态
        MeetingStatusUpdateControlDTO meetingStatusUpdateControlDTO = new MeetingStatusUpdateControlDTO();
        meetingStatusUpdateControlDTO.setIsRefreshTable(true);
        meetingService.updateMeetingStatus(meeting.getPkid(), meetingStatus, meetingStatusUpdateControlDTO);

        // 刷新桌牌命令
        new Thread(() -> {
            try {
                layoutTemplateService.refreshTablePlate(meeting.getPkid(), true, uploadUrl);
            } catch (IOException e) {
                logger.error("发送TCP命令失败", e);
            }
        }).start();

        return ok();
    }


    /**
     * 保存会议
     *
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/6/9 17:02
     */
    @Log(title = "保存会议", event = LogEvent.save, module = MenuEnum.CLIENT)
    @PostMapping("saveMeeting")
    public ResultBean saveMeeting(@RequestBody MeetingSaveMeetingRequest request) {


        //登录信息
        AuthInfo authInfo = getAuthInfo();
        //用户id
        String userId = authInfo.getUserId();

        String meetingId = request.getMeetingId();
        String roomNo = request.getRoomNo();
        String meetingName = request.getMeetingName();
        String startDate = request.getStartDate();
        String endData = request.getEndData();
        String introduction = request.getIntroduction();
        Set<Integer> remindTypes = request.getRemindTypes();
        Set<String> attendUserIds = request.getAttendUserIds();
        List<MeetingSaveMeetingRequest.Topic> topicList = Optional.ofNullable(request.getTopicList()).orElseGet(ArrayList::new);

        if (StrUtil.isBlank(roomNo)) {
            return fail("请选择会议室");
        }

        if (StrUtil.isBlank(meetingName)) {
            return fail("请输入会议名称");
        }

        //拼装业务层参数
        MeetingSaveDto meetingSaveDto = new MeetingSaveDto();
        meetingSaveDto.setMeetingId(meetingId);
        meetingSaveDto.setMainRoomNo(roomNo);
        meetingSaveDto.setMeetingName(meetingName);
        meetingSaveDto.setStartDate(startDate);
        meetingSaveDto.setEndData(endData);
        meetingSaveDto.setIntroduction(introduction);
        //设置发起人id
        meetingSaveDto.setOriginatorId(userId);
        //设置提醒方式
        meetingSaveDto.setRemindTypes(remindTypes);
        //设置议题信息
        List<TopicSaveDTO> topicSaveDTOList = topicList.stream().map(t -> new TopicSaveDTO().setId(t.getId()).setTitle(t.getTitle()).setDeleted(t.getDeleted())).collect(Collectors.toList());
        meetingSaveDto.setTopicList(topicSaveDTOList);
        //设置参会人员
        meetingSaveDto.setAttendUserIds(attendUserIds);


        //保存会议
        Meeting meeting = meetingService.saveClientSaveMeeting(meetingSaveDto, userId, uploadRoot + FilePathEnum.cut_img_path.getValue(), uploadRoot + FilePathEnum.layout_template_path.getValue());

        //验证新会议状态，如果为未开始则通知导览屏
        if (MeetingStatus.notStarted.getValue().equals(meeting.getStatus())) {
            String socketCommand = SocketSend.composeSendInfo(WebSocketMarking.meetingAudit.value, null, null, null, null, new Integer[]{ClientType.GUIDE.getValue()});
            sendWebSocketSimpleCommand(meetingSaveDto.getMeetingId(), socketCommand);
        }

        //返回会议信息
        MeetingSaveMeetingResponse response = MeetingSaveMeetingResponse.entityTo(meeting);
        List<String> meetingRooms = roomMeetingService.getRoomNosByMeetingId(meeting.getPkid());
        response.setRoomNos(meetingRooms);
        return ok(response);
    }


    /**
     * 重新发起会议
     *
     * @param meetingSaveDto
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/6/23 14:30
     */
    @PostMapping("reissue/meeting")
    public ResultBean reissueMeeting(String userId, MeetingSaveDto meetingSaveDto) {

        //登录信息
        AuthInfo authInfo = getAuthInfo();

        //用户id
        userId = authInfo.getUserId();

        if (meetingSaveDto == null) {
            return fail("参数不完整，请检查参数");
        }

        //验证会议名称是否存在
//        Meeting validateMeeting = new Meeting();
//        validateMeeting.setMeetingName(meetingSaveDto.getMeetingName());
        Meeting validateMeeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>()
                .eq(Meeting::getMeetingName, meetingSaveDto.getMeetingName()));
        if (meetingSaveDto.getMeetingId() == null && validateMeeting != null && BaseEntity.validPrimaryKey(validateMeeting.getPkid())) {
            throw new OtherException("会议名称不能重复");
        }
        if (validateMeeting != null && !validateMeeting.getPkid().equals(Optional.ofNullable(meetingSaveDto.getMeetingId()).orElse(validateMeeting.getPkid()))) {
            return fail("会议名称不能重复");
        }

        //重新发起会议
//        Meeting meeting = meetingAppointService.updateReissueMeeting(clientMeetingSaveDto, userId);
//
//        //验证新会议状态，如果为未开始则通知导览屏
//        if (MeetingStatus.notStarted.getValue().equals(meeting.getStatus())) {
//
//            String socketCommand = SocketSend.composeSendInfo(WebSocketMarking.meetingAudit.value, null, null, null, null, new Integer[]{ClientType.GUIDE.getValue()});
//            sendWebSocketSimpleCommand(clientMeetingSaveDto.getMeetingId(), socketCommand);
//        }

        return ok();
    }


    /**
     * 会议预约审核
     *
     * @param meetingId 指定审核的会议
     * @param status    审核结果 {@link com.deskmedia.enumer.MeetingAuditStatus}
     * @param remark    审核备注
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/6/10 11:03
     */
    @PostMapping("audit/appoint")
    public ResultBean auditAppoint(String meetingId, Integer status, String remark) {

//        if (meetingId == null) {
//            return fail("会议id不能为空");
//        }
//        if (status == null) {
//            return fail("审核结果不能为空");
//        }
//        if (StringUtils.isEmpty(remark)) {
//            return fail("请输入审核备注");
//        }
//
//        Date currentDate = new Date();
//
//        AuthInfo authInfo = getAuthInfo();
//
//        //获取审核信息
//        MeetingAuditRecord meetingAuditRecord = new MeetingAuditRecord();
//        meetingAuditRecord.setMeetingId(meetingId);
//        meetingAuditRecord.setUserId(authInfo.getUserId());
//        meetingAuditRecord.setStatus(MeetingAuditStatus.wait.getValue());
//        meetingAuditRecord = meetingAuditRecordService.queryOne(meetingAuditRecord);
//        //审核信息不能为空
//        if (meetingAuditRecord == null) {
//            return fail("未获取到审核信息，请刷新后重试");
//        }
//
//        //获取预约信息
//        MeetingAppoint meetingAppoint = new MeetingAppoint();
//        meetingAppoint.setMeetingId(meetingId);
//        meetingAppoint = meetingAppointService.queryOne(meetingAppoint);
//        //预约信息不能为空
//        if (meetingAppoint == null) {
//            return fail("未获取到预约信息，请刷新后重试");
//        }
//        //验证预约是否已经审批过
//        if (!meetingAppoint.getStatus().equals(MeetingAppointStatus.auditing.getValue())) {
//            throw new OtherException("会议预约审批已结束");
//        }
//
//        //设置审核信息
//        meetingAuditRecord.setMeetingAppoint(meetingAppoint);
//        meetingAuditRecord.setStatus(status);
//        meetingAuditRecord.setRemark(remark);
//        meetingAuditRecord.setUpdateTime(currentDate);
//
//        //更新审核状态
//        meetingAuditRecordService.updateMeetingAuditStatus(meetingAuditRecord, meetingAppoint.getPkid(), authInfo.getUserId(), true);
//
//        //发送websocket
//        {
//
//            //通知导览屏
//            String socketCommand = SocketSend.composeSendInfo(WebSocketMarking.meetingAudit.value, null, null, null, null, new Integer[]{ClientType.GUIDE.getValue()});
//            sendWebSocketSimpleCommand(meetingId, socketCommand);
//        }

        return ok();
    }

    /**
     * 查询会议的审核记录
     *
     * @param meetingId
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/6/23 10:50
     */
    @PostMapping("audit/record")
    public ResultBean auditRecord(String meetingId) {

        if (meetingId == null) {
            return fail("会议id不能为空");
        }

        //List<AppointAuditInfo> auditInfos = meetingAuditRecordService.findMeetingAuditRecord(meetingId).stream().map(AppointAuditInfo::generateAppointAuditInfo).collect(Collectors.toList());

        return ok();

    }

    /**
     * 会议审核
     *
     * @param meetingId ,state
     * @return void
     * @Author chenjiacheng
     * @Date 2019/7/18 13:25
     */
    @PostMapping("review")
    public ResultBean review(String meetingId, Integer state) {
        Meeting meeting = new Meeting();
        meeting.setPkid(meetingId);
        meeting.setStatus(state);
        meetingService.updateById(meeting);
        return ok();
    }


    /**
     * 获取个人数据统计
     *
     * @param params
     * @return
     */
    @Log(title = "获取个人数据统计", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("/getAllMeetingCount")
    public ResultBean getAllCount(@RequestBody JSONObject params) {
        JSONObject resultJson = new JSONObject();
        //查询会议数量
        String userId = params.getString("userId");
        if (userId == null) {
            userId = getCurrentUser().getPkid();
        }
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
        return ok(resultJson);
    }

    @Log(title = "获取会议布局模板", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("layoutTemplate")
    public ResultBean layoutTemplate(@RequestBody MeetingLayoutTemplateRequest request) {

        String meetingId = request.getMeetingId();
        Integer layoutTemplateType = request.getLayoutTemplateType();

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return fail("请输入会议id");
        }


        if(layoutTemplateType == null){
            return fail("请输入模板类型");
        }


        LayoutTemplate layoutTemplate = layoutTemplateService.findTemplateByMeetingIdAndType(meetingId, layoutTemplateType);

        //如果会议未指定模板，则直接返回
        if (layoutTemplate == null) {
            //尝试获取默认布局模板
            layoutTemplate = layoutTemplateService.lambdaQuery().eq(LayoutTemplate::getIsDefault, 1).eq(LayoutTemplate::getTempType, layoutTemplateType).list().stream().findFirst().orElse(null);
            if(layoutTemplate == null){
                return fail("未获取到模板选项");
            }
        }

        //模板方案
        List<LayoutTemplateScheme> layoutTemplateSchemeList = layoutTemplateSchemeService.findTempSchemeByTempID(layoutTemplate.getPkid());
        List<String> layoutTemplateSchemeIds = layoutTemplateSchemeList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        //获取每个模板方案的布局详细
        List<LayoutTemplateDetail> layoutTemplateDetailList = layoutTemplateDetailService.findLayoutTempDetailBySchemeIds(layoutTemplateSchemeIds);
        Map<String, List<LayoutTemplateDetail>> layoutTemplateSchemeDetailMap = layoutTemplateDetailList.stream().collect(Collectors.groupingBy(LayoutTemplateDetail::getSchemeId));
        layoutTemplateSchemeList.forEach(e -> e.setLayoutTemplateDetails(layoutTemplateSchemeDetailMap.getOrDefault(e.getPkid(), new ArrayList<>())));
        Map<String, SystemFont> fontMap = systemFontService.getMapByIds(layoutTemplateDetailList.stream().map(LayoutTemplateDetail::getSystemFontId).filter(BaseEntity::validPrimaryKey).collect(Collectors.toSet()));
        layoutTemplateDetailList.forEach(e -> e.setSystemFont(fontMap.get(e.getSystemFontId())));

        //转为响应结构
        MeetingLayoutTemplateResponse response = new MeetingLayoutTemplateResponse();
        response.setTemplateName(layoutTemplate.getTempName());
        response.setTemplateType(layoutTemplate.getTempType());
        response.setTemplateImg(layoutTemplate.getBackgroundImg());
        response.setSchemaList(layoutTemplateSchemeList.stream().map(MeetingLayoutTemplateResponse::entityTo).sorted((e1, e2) -> e1.getSort().compareTo(e2.getSort())).collect(Collectors.toList()));


        return ok(response);
    }

    /**
     * 获取会议mdm控制组列表
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/5/7 19:59
     */
    @Log(title = "获取会议mdm控制组列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("mdmcontrol/list")
    public ResultBean mdmControlList(@RequestBody MeetingMdmControlListRequest request) {

        String meetingId = request.getMeetingId();

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return fail("请输入会议id");
        }

        //会议与控制集合关联列表
//        MdmControlMeetingRel mdmControlMeetingRelParam = new MdmControlMeetingRel();
//        mdmControlMeetingRelParam.setMeetingId(meetingId);
        List<MdmControlMeetingRel> mdmControlMeetingRelList = mdmControlMeetingRelService.list(new LambdaQueryWrapperX<MdmControlMeetingRel>()
                .eq(MdmControlMeetingRel::getMeetingId, meetingId));


        Map<String, MdmControlMeetingRel> controlMeetingRelMap = mdmControlMeetingRelList.stream().collect(Collectors.toMap(MdmControlMeetingRel::getCollectId, e -> e, (e1, e2) -> e1));
        //获取控制集合列表
        Set<String> mdmCollectIds = mdmControlMeetingRelList.stream().map(MdmControlMeetingRel::getCollectId).collect(Collectors.toSet());

        List<MdmControlCollect> mdmControlCollectList = mdmControlCollectService.findOrderListByIds(mdmCollectIds);


        //获取控制集合关联的控制项
        List<MdmControlCollectItemRel> collectItemRelList = CollUtil.isNotEmpty(mdmCollectIds) ? mdmControlCollectItemRelService.list(new LambdaQueryWrapperX<MdmControlCollectItemRel>().in(MdmControlCollectItemRel::getCollectId, mdmCollectIds)) : new ArrayList<>();
        Map<String, List<MdmControlCollectItemRel>> collectItemRelMap = collectItemRelList.stream().collect(Collectors.groupingBy(MdmControlCollectItemRel::getCollectId));
        Set<String> controlsItemIds = collectItemRelList.stream().map(MdmControlCollectItemRel::getItemId).collect(Collectors.toSet());
        Map<String, MdmControlItem> controlItemMap = mdmControlItemService.getMapByIds(controlsItemIds);

        List<MeetingMdmControlListResponse> responses = new ArrayList<>();

        for (MdmControlCollect mdmControlCollect : mdmControlCollectList) {

            MdmControlMeetingRel mdmControlMeetingRel = controlMeetingRelMap.get(mdmControlCollect.getPkid());

            if (mdmControlMeetingRel == null) {
                continue;
            }

            MeetingMdmControlListResponse response = new MeetingMdmControlListResponse();
            response.setCollectId(mdmControlCollect.getPkid());
            response.setCollectName(mdmControlCollect.getCollectName());

            List<MdmControlCollectItemRel> mdmControlCollectItemRelList = collectItemRelMap.get(mdmControlCollect.getPkid());
            if (CollUtil.isNotEmpty(mdmControlCollectItemRelList)) {
                //排序
                response.setControlItemList(mdmControlCollectItemRelList.stream().filter(e -> controlItemMap.get(e.getItemId()) != null).map(e -> MeetingMdmControlListResponse.entityTo(e, controlItemMap.get(e.getItemId()))).sorted(Comparator.comparing(MeetingMdmControlListResponse.ControlItem::getSort)).collect(Collectors.toList()));
            }

            //是否使用中
            response.setIsActive(Optional.ofNullable(mdmControlMeetingRel).map(MdmControlMeetingRel::getIsActive).orElse(false));
            response.setUpdateTime(Optional.ofNullable(mdmControlMeetingRel.getUpdateTime()).map(Date::getTime).orElse(0L));
            responses.add(response);
        }


        return ok(responses);
    }

    @Log(title = "设置会议mdm控制", event = LogEvent.edit, module = MenuEnum.CLIENT)
    @PostMapping("mdmcontrol/active")
    public ResultBean mdmControlActive(@RequestBody MeetingMdmControlActiveRequest request) {

        String meetingId = request.getMeetingId();
        String collectId = request.getCollectId();
        Boolean active = request.getActive();

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return fail("请输入会议id");
        }

        if (BaseEntity.invalidPrimaryKey(collectId)) {
            return fail("请输入控制组id");
        }

        if (active == null) {
            return fail("请输入控制组状态");
        }

        mdmControlMeetingRelService.saveMdmControlActive(meetingId, collectId, active);
        return ok();
    }



    /***获取会议纪要模板*/
    @PostMapping("minutesTemplate/get")
    public ResultBean getMinutesTemplate(@RequestBody JSONObject param) {
        Integer pageNo = param.getInteger("pageNo");
        Integer pageSize = param.getInteger("pageSize");
        String name = param.getString("name");
        if(ObjectUtils.isEmpty(pageNo) || ObjectUtils.isEmpty(pageSize) ){
            throw new OtherException("缺少必要参数");
        }
        return new ResultBean(meetingMinutesTemplateService.getListByName(pageNo,pageSize,name,uploadUrl));
    }


    /***保存会议纪要*/
    @PostMapping("minutes/save")
    public ResultBean saveMeetingMinutes(@RequestBody MeetingMinutesRequest meetingMinutesRequest) {
        if(ObjectUtils.isEmpty(meetingMinutesRequest.getMeetingId())){
            return fail("会议参数不能为空");
        }
        if(ObjectUtils.isEmpty(meetingMinutesRequest.getMinutesContent())){
            return fail("内容不能为空");
        }
        if(ObjectUtils.isEmpty(meetingMinutesRequest.getTemplateId())){
            return fail("模板参数不能为空");
        }
        MeetingMinutes meetingMinutes = new MeetingMinutes();
        if(!ObjectUtils.isEmpty(meetingMinutesRequest.getPkid())){
            meetingMinutes = meetingMinutesService.getById(meetingMinutesRequest.getPkid());
            if(ObjectUtils.isEmpty(meetingMinutes)){
                return fail("会议纪要不存在");
            }
            if(!meetingMinutes.getMeetingId().equals(meetingMinutesRequest.getMeetingId())){
                return fail("会议纪要主键与会议主键不匹配");
            }
        }
        meetingMinutes.setMeetingId(meetingMinutesRequest.getMeetingId());
        AuthInfo authInfo = getAuthInfo();
        meetingMinutes.setUserId(authInfo.getUserId());
        List<MeetingMinutes> meetingMinutesList = meetingMinutesService.list(new LambdaQueryWrapperX<MeetingMinutes>().eq(MeetingMinutes::getMeetingId, meetingMinutesRequest.getMeetingId())
                .eq(MeetingMinutes::getUserId, authInfo.getUserId()));
        if(CollUtil.isNotEmpty(meetingMinutesList)){
            meetingMinutes = meetingMinutesList.get(0);
        }
        meetingMinutes.setMinutesContent(meetingMinutesRequest.getMinutesContent());
        meetingMinutes.setTemplateId(meetingMinutesRequest.getTemplateId());

        if(ObjectUtils.isEmpty(meetingMinutes.getPkid())){
            meetingMinutesService.save(meetingMinutes);
        }else{
            meetingMinutesService.updateById(meetingMinutes);
        }
        return ok(meetingMinutes);
    }

    /***获取会议纪要*/
    @PostMapping("minutes/get")
    public ResultBean getMeetingMinutes(@RequestBody MeetingMinutesRequest meetingMinutesRequest) {
        if(ObjectUtils.isEmpty(meetingMinutesRequest.getMeetingId())){
            return fail("会议参数不能为空");
        }
        AuthInfo authInfo = getAuthInfo();
        return ok(meetingMinutesService.list(new LambdaQueryWrapperX<MeetingMinutes>().eq(MeetingMinutes::getMeetingId, meetingMinutesRequest.getMeetingId()).eq(MeetingMinutes::getUserId, authInfo.getUserId())));
    }

}
