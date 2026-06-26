package com.deskmedia.api.meeting;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.*;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;
import com.deskmedia.business.assignment.service.TblAssignmentNodeExecuteService;
import com.deskmedia.business.mdmcontrol.entity.MdmControlMeetingRel;
import com.deskmedia.business.mdmcontrol.service.MdmControlMeetingRelService;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.notice.service.NoticeService;
import com.deskmedia.business.other.service.impl.JobService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomMeeting;
import com.deskmedia.business.room.entity.RoomUserRel;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.shout.service.ShoutSeverService;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.system.service.TcpConfigService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.Department;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.DepartmentService;
import com.deskmedia.business.user.service.RolePermissRelService;
import com.deskmedia.business.user.service.RoleUserService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.business.voice.service.VoiceParagraphService;
import com.deskmedia.business.vote.service.VoteExcludeService;
import com.deskmedia.business.vote.service.VoteHistoryService;
import com.deskmedia.business.vote.service.VoteItemService;
import com.deskmedia.business.vote.service.VoteService;
import com.deskmedia.dto.MeetingContainDetailDTO;
import com.deskmedia.dto.MeetingContainDetailVO;
import com.deskmedia.dto.MeetingDetailDTO;
import com.deskmedia.dto.MeetingStatusUpdateControlDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.FormatUtils;
import com.deskmedia.utils.IUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description:  会议管理
 *
 * @Author:guoxiongxiong
 * @Date:15:55 2018/8/27
 */
@Slf4j
@RestController
@RequestMapping("/meeting")
public class MeetingApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(MeetingApi.class);

    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private UserService userService;
    @Autowired
    private DatumService datumService;
    @Autowired
    private FileFormatService fileFormatService;
    @Autowired
    private VoteService voteService;
    @Autowired
    private VoteItemService voteItemService;
    @Autowired
    private VoteHistoryService voteHistoryService;

    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private ShoutSeverService shoutSeverService;
    @Autowired
    private VoiceParagraphService voiceParagraphService;
    @Autowired
    private TcpConfigService tcConfigService;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private ExtendFieldGroupRelationService extendFieldGroupRelationService;
    @Autowired
    private JobService jobService;
    @Autowired
    private CommentImageService commentImageService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private NoticeService noticeService;
    @Autowired
    private RoleUserService roleUserService;
    @Resource
    private VoteExcludeService voteExcludeService;

    @Autowired
    private RolePermissRelService rolePermissRelService;

    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private TblAssignmentNodeExecuteService tblAssignmentNodeExecuteService;
    @Autowired
    private DatumCommentDataService datumCommentDataService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private MdmControlMeetingRelService mdmControlMeetingRelService;
    @Autowired
    private MeetingDatumPageService meetingDatumPageService;
    @Autowired
    private MeetingDatumCatalogueService meetingDatumCatalogueService;
    @Autowired
    private ThreadPoolTaskExecutor commonThreadPool;
    @Autowired
    private WebSocketConfigService webSocketConfigService;

    @Autowired
    private MeetingMinutesTemplateService meetingMinutesTemplateService;
    @Autowired
    private MeetingMinutesService meetingMinutesService;
    @Autowired
    private MeetingAbstractService meetingAbstractService;

    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    @Value("${voice.host}")
    public String voiceHost;

    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${upload.url}")
    private String uploadUrl;



    /***
     * 语音识别服务提供者
     */
    @Value("${voice.provider}")
    public String provider;


    @PostMapping(value = "list")
    @PreAuthorize("@ss.hasPermission('meeting:list:list')")
    public ResultBean list(@RequestBody JSONObject params) {

        //会议开始时间
        String openTime = params.getString("openTime");
        //会议结束时间
        String closeTime = params.getString("closeTime");

        //会议室编号
        List<String> roomNos = Optional.ofNullable(params.getJSONArray("roomNos")).map(arr -> arr.toJavaList(String.class)).orElseGet(ArrayList::new);
        //会议状态
        List<Integer> meetingStatusesList = Optional.ofNullable(params.getJSONArray("meetingStatuses")).map(arr -> arr.toJavaList(Integer.class)).orElseGet(ArrayList::new);

        //获取符合条件的会议
        Map<String, Object> meetingListParams = new HashMap<>();
        meetingListParams.put("roomNos", roomNos);
        meetingListParams.put("openDate", openTime);
        meetingListParams.put("closeDate", closeTime);
        meetingListParams.put("statuses", meetingStatusesList);
        meetingListParams.put("type", MeetingTypeEnum.ORDINARY.getValue());

        List<Meeting> meetingList = meetingService.findMeetingListByParams(meetingListParams);
        List<String> meetingIds = meetingList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        //获取每个会议所在的会议室
        Map<String, Set<String>> meetingRoomNosMap = roomMeetingService.findRoomMeetingListByMeetingIds(meetingIds).stream().collect(Collectors.groupingBy(RoomMeeting::getMeetingId, Collectors.mapping(RoomMeeting::getRoomNo, Collectors.toSet())));

        //隐藏保密会议名
        meetingService.shadowSecrecyMeetingName(meetingList);
        //转为响应结构
        List<JSONObject> meetingJsonList = new ArrayList<>();
        for (Meeting meeting : meetingList) {
            //当前会议所在会议室
            Set<String> meetingRoomNos = meetingRoomNosMap.get(meeting.getPkid());
            JSONObject meetingJson = new JSONObject();
            meetingJson.put("id", meeting.getPkid());
            meetingJson.put("name", meeting.getMeetingName());
            meetingJson.put("status", meeting.getStatus());
            meetingJson.put("openTime", meeting.getOpenTime() == null ? 0 : meeting.getOpenTime().getTime());
            meetingJson.put("closeTime", meeting.getCloseTime() == null ? 0 : meeting.getCloseTime().getTime());
            meetingJson.put("roomNos", meetingRoomNos);
            meetingJsonList.add(meetingJson);
        }

        return new ResultBean(meetingJsonList);
    }

    @Log(title = "获取会议分页列表", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/page")
    @PreAuthorize("@ss.hasPermission('meeting:list:list')")
    public ResultBean page(@RequestBody JSONObject params) {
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
        String roomNo = params.getString("roomNo");
        // 会议状态
        List<Integer> meetingStatuses = Optional.ofNullable(params.getJSONArray("meetingStatuses")).map(e -> e.toJavaList(Integer.class)).orElseGet(ArrayList::new);


        // 当前操作的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        // 参数对象
        Map<String, Object> searchData = new HashMap<>();
        // 放入会议模糊查询条件
        searchData.put("meetingSearch", meetingSearch);
        // 放入从时间条件
        searchData.put("openDate", openTime);
        // 放入到时间条件
        searchData.put("closeDate", endTime);
        // 查询会议状态限制
        searchData.put("statuses", meetingStatuses);
        // 不查询会议状态限制,不查询未启用的状态
        searchData.put("notStatuses", Arrays.asList(MeetingStatus.enabled.getValue(), MeetingStatus.disable.getValue()));
        // 会议类型是普通会议
        searchData.put("type", ConstKit.DEFAULT_TYPE_ONE);
        // 会议室编号
        searchData.put("roomNos", Collections.singletonList(boardroom.getRoomNo()));
        // 当前登录人员信息
        User contextUser = currSysUser();

        //查找当前会议室的管理人员
        List<String> roomUserRelIds = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                .eq(RoomUserRel::getRoomNo, roomNo)).stream().map(RoomUserRel::getUserId).collect(Collectors.toList());
        //非超管或系统管理员或会议室管理员只查看自己相关的会议
        if (!UserType.superManager.getValue().equals(contextUser.getUserType()) && !roomUserRelIds.contains(contextUser.getPkid())) {
            searchData.put("meetingOwnUserId", contextUser.getPkid());
        }

        // 分页条件查询
        IPage<Meeting> meetingIPage = meetingService.findMeetingPage(searchData, pageNo, pageSize);
        //获取会议详细信息
        Map<String, MeetingDetail> meetingDetailMap = meetingDetailService.findListByMeetingIds(meetingIPage.getRecords().stream().map(BaseEntity::getPkid).collect(Collectors.toList())).stream().collect(Collectors.toMap(MeetingDetail::getMeetingId, e -> e, (e1, e2) -> e1));

        for (Meeting meeting : meetingIPage.getRecords()) {
            Integer meetingPackageStatus = Optional.ofNullable(meetingDetailMap.get(meeting.getPkid())).map(MeetingDetail::getPackageStatus).orElse(MeetingPackageStatusEnum.unpackage.getValue());
            meeting.setMeetingPackageStatus(meetingPackageStatus);
        }


        //隐藏保密会议名
        meetingService.shadowSecrecyMeetingName(meetingIPage.getRecords());

        // 返回数据
        return new ResultBean(meetingIPage);
    }

    @Log(title = "保存会议", event = LogEvent.edit, module = MenuEnum.MEETING_MANAGE, methodFullName = "com.deskmedia.business.meeting.service.impl.MeetingServiceImpl.editMeetingLog")
    @PostMapping("/save")
    @PreAuthorize("@ss.hasPermission('meeting:list:list')")
    public ResultBean saveMeeting(@RequestBody MeetingContainDetailDTO params) {
        if (BaseEntity.validPrimaryKey(params.getPkid())) {
            String meetingId = params.getPkid();
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        }
        Meeting meeting = meetingService.saveManageMeeting(params);
        return new ResultBean(meeting);
    }


    @Log(title = "删除会议", event = LogEvent.del, module = MenuEnum.MEETING_MANAGE, methodFullName = "com.deskmedia.business.meeting.service.impl.MeetingServiceImpl.delMeetingLog")
    @PostMapping("/delete")
    @PreAuthorize("@ss.hasPermission('meeting:list:list')")
    public ResultBean delete(@RequestBody JSONObject params) {
        String deleteId = params.getString("deleteId");
        if (StrUtil.isEmpty(deleteId)) {
            throw new OtherException("请选择需要删除项！");
        }
        String[] deleteIdArray = deleteId.split(",");
        Set<String> deleteIdList = new HashSet<>();
        Collections.addAll(deleteIdList, deleteIdArray);

        boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(deleteIdList);
        if (!browseQualifiedForUser) {
            return error("您没有权限");
        }

        // 查询每个编号的会议，如果会议正在进行就跳过
        for (String meetingId : deleteIdList) {
            // 判空
            if (StrUtil.isEmpty(meetingId)) {
                continue;
            }
            // 查询
            Meeting meeting = this.meetingService.getById(meetingId);
            // 判断
            if (null != meeting && meeting.getStatus().equals(MeetingStatus.progress.getValue())) {
                return error("无法删除正在进行中的会议");
            }
            if (meeting.getStatus().equals(MeetingStatus.notStarted.getValue())) {
                noticeService.saveSendNoticeInfo(meeting, meeting.getOriginator(), NoticeType.meetingCancel, MeetingRemindEvent.MEETING_CANCEL);
            }
        }

        meetingService.deleteByIds(deleteIdList);

        return new ResultBean();
    }

    @PostMapping("/validationMeetingName")
    public ResultBean validationMeetingName(@RequestBody Meeting meeting) {
        Meeting oneByExample = meetingService.getOne(new LambdaQueryWrapperX<Meeting>()
                .eq(Meeting::getMeetingName, meeting.getMeetingName()));
        JSONObject info = new JSONObject();
        if (oneByExample == null) {
            info.put("status", 0);
        } else {
            info.put("status", 1);
        }
        return new ResultBean(info);
    }

    @PostMapping("/get")
    @PreAuthorize("@ss.hasPermission('meeting:list:list')")
    public ResultBean get(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        Meeting meeting = meetingService.getById(meetingId);

        if (meeting == null) {
            return error("未获取到会议信息，请检查参数");
        }

        //验证是否有会议访问资格
        boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
        if (!browseQualifiedForUser) {
            return error("您没有权限");
        }

        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);
        //转为响应结构
        MeetingContainDetailVO containDetailVO = MeetingContainDetailVO.generate(meeting, meetingDetail);
        //获取发起人
        User originatorUser = Optional.ofNullable(userService.getById(meeting.getOriginator())).orElseGet(User::new);
        containDetailVO.setOriginatorName(originatorUser.getNickname());

        //获取会议所在会议室的编号
        List<RoomMeeting> meetingBelongToRoomList = roomMeetingService.findRoomMeetingListByMeetingIds(Collections.singletonList(meeting.getPkid()));
        Set<String> meetingBelongToRoomNos = meetingBelongToRoomList.stream().map(RoomMeeting::getRoomNo).collect(Collectors.toSet());
        containDetailVO.setRoomNos(meetingBelongToRoomNos);

        // 返回数据
        return new ResultBean(containDetailVO);
    }


    @PostMapping("/meetingList")
    public ResultBean meetingList(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        if (StringUtils.isBlank(roomNo)) {
            return error("会议室编号不能为空");
        }
        //当前登录人员信息
        User contextUser = SystemContextHelper.getContextUser();

        Map<String, Object> sqlParams = new HashMap<>();
        sqlParams.put("type", MeetingTypeEnum.ORDINARY.getValue());
        sqlParams.put("roomNos", Collections.singletonList(roomNo));
        sqlParams.put("notStatuses", Arrays.asList(MeetingStatus.enabled.getValue(), MeetingStatus.disable.getValue()));

        //查找当前会议室的管理人员
//        RoomUserRel roomUserRel = new RoomUserRel();
//        roomUserRel.setRoomNo(roomNo);
        List<String> roomUserRelIds = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                .eq(RoomUserRel::getRoomNo, roomNo)).stream().map(RoomUserRel::getUserId).collect(Collectors.toList());
        //非超管或系统管理员或会议室管理员只查看自己相关的会议
        if (!UserType.superManager.getValue().equals(contextUser.getUserType()) && !roomUserRelIds.contains(contextUser.getPkid())) {
            sqlParams.put("meetingOwnUserId", contextUser.getPkid());
        }

        List<Meeting> meetingList = meetingService.findMeetingListByParams(sqlParams);
        //隐藏保密会议名
        meetingService.shadowSecrecyMeetingName(meetingList);
        for (Meeting meeting : meetingList) {
            meeting.setMeetingName(FormatUtils.formatMeetingName(meeting.getMeetingName()));
        }


        return new ResultBean(meetingList);
    }

    @PostMapping("/getCurentMeeting")
    public ResultBean getCurentMeeting(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        if (StringUtils.isBlank(roomNo)) {
            return error("获取会议室编号失败");
        }
        String meetingId = params.getString("meetingId");

        Meeting meeting = gethandleCurrentMeeting(meetingId, roomNo);
        if (meeting == null) {
            return new ResultBean();
        }

        boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meeting.getPkid()));
        if (!browseQualifiedForUser) {
            return error("您没有权限");
        }

        //处理保密会议
        meetingService.shadowSecrecyMeetingName(Collections.singletonList(meeting));

        //获取发起人
        User originatorUser = Optional.ofNullable(userService.getById(meeting.getOriginator())).orElseGet(User::new);
        meeting.setOriginatorName(originatorUser.getNickname());

        // 否则返回失败
        return new ResultBean(meeting);
    }

    @PostMapping("/getMeetingByRoom")
    public ResultBean getMeetingByRoom(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        Meeting meeting = roomMeetingService.getMeetingsByRoomNo(roomNo);
        return new ResultBean(meeting);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 中控获取会议信息
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/13 15:24
     */
    @PostMapping("/getMeetingInfo")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean getMeetingInfo(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();
        Meeting meeting;
        String roomNo = params.getString("roomNo");
        if (StringUtils.isBlank(roomNo)) {
            return error("会议室编号不能为空");
        }
        //当前操作的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        String meetingID = params.getString("meetingID");

        if (BaseEntity.invalidPrimaryKey(meetingID)) {
            Map<String, Object> progressMeetingParams = new HashMap<>();
            progressMeetingParams.put("roomNos", Collections.singletonList(boardroom.getRoomNo()));
            progressMeetingParams.put("statuses", Arrays.asList(MeetingStatus.progress.getValue(), MeetingStatus.prepare.getValue()));
            progressMeetingParams.put("type", MeetingTypeEnum.ORDINARY.getValue());
            Meeting ongoingMeeting = meetingService.findMeetingListByParams(progressMeetingParams).stream().findFirst().orElse(null);

            if (!ObjectUtils.isEmpty(ongoingMeeting)) {
                meeting = ongoingMeeting;
            } else {
                // 获取正在操作的会议
                Meeting currMeeting = meetingService.getById(meetingID);
                // 如果无正在进行的会议 去数据库找最新的会议
                if (null == currMeeting || BaseEntity.invalidPrimaryKey(currMeeting.getPkid())) {
                    // 未开始的最新会议
                    Map<String, Object> notStartedMeetingParams = new HashMap<>();
                    notStartedMeetingParams.put("roomNos", Collections.singletonList(boardroom.getRoomNo()));
                    notStartedMeetingParams.put("statuses", Collections.singletonList(MeetingStatus.notStarted.getValue()));
                    notStartedMeetingParams.put("type", MeetingTypeEnum.ORDINARY.getValue());
                    currMeeting = meetingService.findMeetingListByParams(notStartedMeetingParams).stream().findFirst().orElse(null);
                }
                // 如果无未开始的会议 去数据库中找已结束的会议
                if (ObjectUtils.isEmpty(currMeeting)) {
                    // 查询已结束的会议数据
                    Map<String, Object> endedMeetingParams = new HashMap<>();
                    endedMeetingParams.put("roomNos", Collections.singletonList(boardroom.getRoomNo()));
                    endedMeetingParams.put("statuses", Collections.singletonList(MeetingStatus.ended.getValue()));
                    endedMeetingParams.put("type", MeetingTypeEnum.ORDINARY.getValue());
                    currMeeting = meetingService.findMeetingListByParams(endedMeetingParams).stream().findFirst().orElse(null);
                }

                if (ObjectUtils.isEmpty(currMeeting)) {
                    throw new OtherException("请重新选择会议!");
                } else {
                    meeting = currMeeting;
                }
            }
        } else {
            Meeting _meeting = meetingService.getById(meetingID);
            if (!ObjectUtils.isEmpty(_meeting)) {
                meeting = _meeting;
            } else {
                return error("请重新选择会议");
            }
        }

        //根据会议配置隐藏会议名
        meetingService.shadowSecrecyMeetingName(Collections.singletonList(meeting));

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("meetingID", meeting.getPkid());
        resultMap.put("meetingStatus", meeting.getStatus());
        resultMap.put("meetingName", FormatUtils.formatMeetingName(meeting.getMeetingName()));
        resultMap.put("meetingType", meeting.getType());

        String _time = "未知";
        if (meeting.getOpenTime() != null) {
            _time = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(meeting.getOpenTime()) +
                    " — " + (meeting.getCloseTime() != null ? new SimpleDateFormat("HH:mm").format(meeting.getCloseTime()) : "待定");
        }

        //获取会议详细信息
        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);

        //获取创建人信息
        User user = userService.getById(meeting.getCreator());

        resultMap.put("meetingTime", _time);
        resultMap.put("creator", user != null ? user.getUserName() : "未知");

        //获取会议所在会议室的编号
        List<RoomMeeting> meetingBelongToRoomList = roomMeetingService.findRoomMeetingListByMeetingIds(Collections.singletonList(meeting.getPkid()));
        Set<String> meetingBelongToRoomNos = meetingBelongToRoomList.stream().map(RoomMeeting::getRoomNo).collect(Collectors.toSet());
        resultMap.put("meetingRoomNos", meetingBelongToRoomNos);
        resultMap.put("publicNodeIds", meetingDetail.getPublicNodeIds());
        resultMap.put("encryptLevel", meeting.getEncryptLevel());
        resultMap.put("creator", meeting.getCreator());
        resultMap.put("originator", meeting.getOriginator());
        result.setData(resultMap);

        return result;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取当前会议室所有会议，按状态、时间排
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/14 11:46
     */
    @PostMapping("/getAll")
    @PreAuthorize("@ss.hasPermission('meeting:list:list')")
    public ResultBean getAll(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();
        String roomNo = params.getString("roomNo");
        if (StringUtils.isBlank(roomNo)) {
            return error("会议室编号不能为空");
        }
        //当前操作的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        // 当前登录人员id
        String userId = currSysUser().getPkid();
        // 当前部门人员Id
        List<String> userIds = new ArrayList<>();
        try {
            //查找当前会议室的管理人员
            List<String> roomUserRelIds = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                    .eq(RoomUserRel::getRoomNo, boardroom.getRoomNo())).stream().map(RoomUserRel::getUserId).collect(Collectors.toList());
            //如果当前人员是会议管理人员，查询所有会议
            if (CollectionUtil.isNotEmpty(roomUserRelIds) && roomUserRelIds.contains(userId)) {
                // 当前用户人员id设置为空，查询所有的会议
                userId = null;
            } else {
                //判断当前用户是否是部门管理员
                boolean isDept = roleUserService.findUserToRolePermission(userId, ConstKit.DEPT_ADMIN);
                if (isDept) {
                    //查找当前人员所属部门
                    List<Department> departments = departmentService.getUserDepts(userId);

                    //判断当前人员是否有所属部门
                    if (CollectionUtil.isNotEmpty(departments)) {
                        List<String> deptIds = departments.stream().map(Department::getPkid).collect(Collectors.toList());
                        // 查询显示名称方式配置
                        ShowNameMethod showNameMethodConfig = paramConfigBusinessService.getShowNameMethodConfig(contextTenant.getPkid());

                        // 用户类型不取  UserType.superManager UserType.systemManager
                        String userTypes = IUtils.converString(String.valueOf(UserType.superManager.getValue()).concat(",").concat(String.valueOf(UserType.systemManager.getValue())));
                        //查找当前部门下的人员信息
                        List<User> users = userService.findUserByDeptIds(IUtils.convertListToString(deptIds), String.valueOf(UserStatus.normal.getValue()), userTypes, showNameMethodConfig.equals(ShowNameMethod.showName));
                        userIds = users.stream().map(User::getPkid).collect(Collectors.toList());
                        userId = null;
                    }
                }
            }


            Map<String, Object> queryParams = new HashMap<>();
            queryParams.put("meetingRelatedUserId", userId);
            queryParams.put("roomNos", Collections.singletonList(boardroom.getRoomNo()));
            queryParams.put("statuses", Arrays.asList(MeetingStatus.notStarted.getValue(), MeetingStatus.progress.getValue(), MeetingStatus.prepare.getValue()));
            queryParams.put("type", MeetingTypeEnum.ORDINARY.getValue());

            List<Meeting> meetingList = meetingService.findMeetingListByParams(queryParams);

            if (CollUtil.isNotEmpty(meetingList)) {
                Map<String, List<Meeting>> meetingMap = new LinkedHashMap<>();
                List<Meeting> otherMeeting = new ArrayList<>();

                meetingList.forEach(meetingEn -> {
                    if (meetingEn.getOpenTime() == null) {
                        otherMeeting.add(meetingEn);
                        return;
                    }
                    String mapKey = new SimpleDateFormat("yyyy-MM-dd").format(meetingEn.getOpenTime());
                    if (meetingMap.containsKey(mapKey)) {
                        if (meetingMap.get(mapKey) == null) {
                            meetingMap.put(mapKey, new ArrayList<>());
                        }
                        meetingMap.get(mapKey).add(meetingEn);
                    } else {
                        List<Meeting> meetings = new ArrayList<>();
                        meetings.add(meetingEn);
                        meetingMap.put(mapKey, meetings);
                    }
                });

                if (otherMeeting.size() > 0) {
                    meetingMap.put("#", otherMeeting);
                }

                List<Map<String, Object>> resultData = new ArrayList<>();
                for (Map.Entry<String, List<Meeting>> item : meetingMap.entrySet()) {
                    Map<String, Object> tempData = new HashMap<>();

                    tempData.put("meetingDate", item.getKey());

                    String week = "";
                    if (!"#".equals(item.getKey())) {
                        try {
                            Date date = new SimpleDateFormat("yyyy-MM-dd").parse(item.getKey());
                            week = new SimpleDateFormat("EEEE", Locale.SIMPLIFIED_CHINESE).format(date);
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                    }

                    tempData.put("week", week);

                    List<Map<String, Object>> meetings = new ArrayList<>();
                    item.getValue().forEach(meeting -> {
                        Map<String, Object> meetingData = new HashMap<>();

                        //获取创建人信息
                        User creator = userService.getById(meeting.getCreator());

                        meetingData.put("meetingID", meeting.getPkid());
                        meetingData.put("meetingName", FormatUtils.formatMeetingName(meeting.getMeetingName()));
                        meetingData.put("creator", creator != null ? creator.getUserName() : "未知");
                        meetingData.put("meetingStatus", meeting.getStatus());
                        SimpleDateFormat dataFormat = new SimpleDateFormat("HH:mm");

                        String _time = "未知";
                        if (meeting.getOpenTime() != null) {
                            _time = dataFormat.format(meeting.getOpenTime()) + " — "
                                    + (meeting.getCloseTime() != null ? dataFormat.format(meeting.getCloseTime()) : "待定");
                        }

                        meetingData.put("meetingTime", _time);

                        meetings.add(meetingData);
                    });

                    tempData.put("meetings", meetings);

                    resultData.add(tempData);
                }

                result.setData(resultData);
            } else {
                return error("当前会议室无会议");
            }
        } catch (Exception e) {
            throw new OtherException("服务执行出错！", e);
        }


        return result;
    }


    @Log(title = "更改会议状态", event = LogEvent.edit, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/updateMStatus")
    @PreAuthorize("@ss.hasPermission('meeting:list:list')")
    public ResultBean updateMeetingStatus(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();

        try {

            String meetingId = params.getString("meetingId");
            Integer meetingStatus = params.getInteger("meetingStatus");
            // 判空
            if (BaseEntity.invalidPrimaryKey(meetingId)) {
                return error("会议id不能为空");
            }

            //验证会议状态参数合法性
            MeetingStatus meetingStatusEnum = BaseEnum.getEnumByValue(MeetingStatus.class, meetingStatus);
            if (meetingStatusEnum == null) {
                return error("请输入正确的会议状态");
            }

            // 查找原来的会议状态
            Meeting oldMeeting = meetingService.getById(meetingId);
            // 原来的会议状态
            if (oldMeeting == null) {
                return error("未获取到会议信息");
            }
            if(meetingStatus.equals(MeetingStatus.ended.getValue())){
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
                    log.error("请求结束语音识别失败："+e.getMessage());
                }
            }
            MeetingStatusUpdateControlDTO controlDTO = new MeetingStatusUpdateControlDTO();
            controlDTO.setIsRefreshTable(true);
            meetingService.updateMeetingStatus(oldMeeting.getPkid(), meetingStatusEnum, controlDTO);

        } catch (OtherException otherException) {
            throw otherException;
        } catch (Exception e) {
            throw new OtherException("修改会议状态服务执行出错！", e);
        }

        return result;
    }


    @Log(title = "检查会议室是否空闲", event = LogEvent.edit, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("openCheck")
    public ResultBean openCheck(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        //验证会议所在会议室是否被占用
        List<RoomMeeting> meetingBelongToRoomList = roomMeetingService.findRoomMeetingListByMeetingIds(Collections.singletonList(meetingId));
        //将会议所在会议室中正在进行中/预开始的会议全部结束
        for (RoomMeeting roomMeeting : meetingBelongToRoomList) {
            Meeting proceedMeetingInTargetRoom = meetingService.findProceedMeetingByRoomNo(roomMeeting.getRoomNo());
            if (proceedMeetingInTargetRoom != null) {
                return new ResultBean(false);
            }
        }
        return new ResultBean(true);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议最大sort
     *
     * @Author:chenjiacheng
     * @Date:2018/11/22 15:04
     */
    @PostMapping("findMeetingMaxSort")
    public ResultBean findMeetingMaxSort(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        if (StringUtils.isBlank(roomNo)) {
            return error("会议室编号不能为空");
        }
        //当前操作的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        return new ResultBean(meetingService.findMeetingMaxSort(boardroom.getRoomNo()));
    }

    /**
     * 功能描述: 判断会议下是否存在议题
     *
     * @param: meetingId
     * @return:
     * @auther: huangqiang
     * @date:
     */
    @PostMapping("/meetingtopicexists")
    public ResultBean judegMeetingTopicExists(@RequestBody JSONObject params) {
        boolean result = false;
        String meetingId = params.getString("meetingId");
        //会议名称不能为空
        if (meetingId == null) {
            throw new OtherException("未获取到会议信息");
        }
//        MeetingTopic meetingTopic = new MeetingTopic();
//        meetingTopic.setMeetingId(meetingId);

        List<MeetingTopic> meetingTopics = meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                .eq(MeetingTopic::getMeetingId, meetingId));
        if (CollectionUtil.isEmpty(meetingTopics)) {
            result = true;
        }
        return new ResultBean(result);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 会议打包
     *
     * @return
     * @Author:chenjiacheng
     * @Date:2019/2/15 16:37
     */
    @PostMapping("/meetingPackage")
    @PreAuthorize("@ss.hasPermission('meeting:list:list')")
    public ResultBean meetingPackage(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");
        String exportContent = params.getString("exportContent");
        //更新为打包中
        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meetingId)).orElseGet(MeetingDetail::new);
        if(MeetingPackageStatusEnum.packaging.getValue().equals(meetingDetail.getPackageStatus())){
            return error("正在生成会议信息");
        }

        //更新为正在打包
        meetingDetail.setPackageStatus(MeetingPackageStatusEnum.packaging.getValue());
        meetingDetailService.saveOrUpdate(meetingDetail);

        //打包完成后发送websocket通知
        CompletableFuture<Void> packageFuture = CompletableFuture.runAsync(() -> meetingService.meetingPackage(meetingId, exportContent, currSysUser()), commonThreadPool).thenRunAsync(() -> {

            JSONObject socketInfo = new JSONObject();
            socketInfo.put("meetingId", meetingId);
            socketInfo.put("packageStatus", MeetingPackageStatusEnum.packaged.getValue());
            //通知后台
            String systemCommand = SocketSend.composeSendInfo("meetingPackage", socketInfo.toJSONString(), null, null, null, new Integer[]{ClientType.SYSTEM.getValue()});
            //获取websocket配置
            WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfigByMeetingId(meetingId);
            if (defaultWebSocketConfig == null) {
                return;
            }
            // 请求的websocket地址
            String address = defaultWebSocketConfig.getAddress();
            // 判断是否开启了内部ip地址配置
            if (defaultWebSocketConfig.getIsOpenInternalAddress() != null && ConstKit.DEFAULT_TYPE_ONE == defaultWebSocketConfig.getIsOpenInternalAddress()) {
                // 是开启则获取内部的websocketIP地址
                address = defaultWebSocketConfig.getInternalAddress();
            }
            // 后台可以下载会议导出文件
            SocketSend.sendSimple(address, systemCommand);
        });

        //打包失败，更新为未打包
        packageFuture.whenComplete((res, ex) -> {
            if(ex != null){
                log.error("会议打包失败", ex);
                meetingDetail.setPackageStatus(MeetingPackageStatusEnum.unpackage.getValue());
                meetingDetailService.saveOrUpdate(meetingDetail);
            }
        });


        return success("正在生成会议信息");
    }

    /**
     * 下载会议导出文件
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2025-02-12 16:01
     */
    @PostMapping("/meetingPackageDownload")
    @PreAuthorize("@ss.hasPermission('meeting:list:list')")
    public ResultBean meetingPackageDownload(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");
        Meeting meeting = meetingService.getById(meetingId);
        if(meeting == null){
            return error("未获取到会议信息");
        }
        String meetingPackageTempPath = FilePathEnum.meeting_package.getValue() + "/" + meeting.getMeetingName() + ".zip";
        if (minioEnabled){
            String realFilePath = uploadRoot + meetingPackageTempPath;
            fileUtils.downMinioFile(realFilePath);
        }
        File file = new File(uploadRoot + meetingPackageTempPath);
        if(!file.exists()){
            return error("请重新生成会议信息");
        }

        return new ResultBean(uploadUrl + meetingPackageTempPath);
    }

    /**
     * 会议延时
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author chenjh
     * @date 2021/6/28
     */
    @RequestMapping("delayMeeting")
    public ResultBean delayMeeting(@RequestBody(required = false) Meeting meeting) {
        if (org.springframework.util.StringUtils.isEmpty(meeting.getPkid())) {
            throw new OtherException("会议id不能为空！");
        }
        jobService.delMeetingStaticJob(meeting.getPkid());
        return new ResultBean();
    }


    /**
     * 会议列表
     * 待参加会议：展示当前登录人员待参加-未开始、已参加的会议-进行中，不查询自己申请但是未参加的会议，已取消的会议不展示
     * 历史会议：展示已结束的会议，不查询自己申请但是未参加的会议
     *
     * @param params
     * @return
     */
    @PostMapping("/attendMeeting/list")
    @PreAuthorize("@ss.hasPermission('meeting:list:list')")
    public ResultBean attendMeetingList(@RequestBody JSONObject params) {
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
        List<String> roomNos = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                .eq(RoomUserRel::getUserId, user.getPkid())).stream().map(RoomUserRel::getRoomNo).collect(Collectors.toList());
        // 判断当前人员是否是超级管理员或者系统管理员
        if (UserType.superManager.getValue().equals(user.getUserType())) {
            // 当前用户人员id设置为空，查询所有的会议
            searchData.put("userId", null);
        } else {
            // 若会议室编号大于零，则用户是会议室管理员，查询会议室下所有会议
            if (roomNos.size() > 0) {
                searchData.put("roomNos", roomNos);
            }
            // 当前用户人员id
            searchData.put("userId", user.getPkid());
            //人员密级(人员密级)
            searchData.put("userEncryptLevel", userEncryptLevel);
        }
        // 分页条件查询
        IPage<Meeting> meetingIPage = meetingService.findAttendMeetingPage(searchData, pageNo, pageSize);
        // 返回数据
        return new ResultBean(meetingIPage);
    }

    /**
     * 获取个人数据统计
     *
     * @param params
     * @return
     */
    @PostMapping("/getAllMeetingCount")
    public ResultBean getAllCount(@RequestBody JSONObject params) {
        JSONObject resultJson = new JSONObject();
        //查询会议数量
        String userId = params.getString("userId");
        if (userId == null) {
            userId = currSysUser().getPkid();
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
        return new ResultBean(resultJson);
    }

    @PostMapping("getMeetingStatistics")
    public ResultBean getMeetingStatistics(@RequestBody JSONObject params) {
        //如果userId则使用登陆者的userId
        String userId = params.getString("userId");
        if (userId == null) {
            userId = currSysUser().getPkid();
        }
        //获取累计参加的会议数
        Integer year = params.getInteger("year");
        List<Map<String, Integer>> mapList = topicUserService.getMeetingStatistics(userId, year);
        //获取累计完成的任务数
        return new ResultBean(mapList);
    }


    @PostMapping("mdm/updateCollectActive")
    public ResultBean mdmActiveCollect(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");
        String collectId = params.getString("collectId");
        Boolean active = params.getBoolean("active");

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return error("请输入会议id");
        }

        if (BaseEntity.invalidPrimaryKey(collectId)) {
            return error("请输入控制组id");
        }

        if (active == null) {
            return error("请输入控制组状态");
        }


        mdmControlMeetingRelService.saveMdmControlActive(meetingId, collectId, active);
        return new ResultBean();
    }

    @PostMapping("mdm/findSelectedCollect")
    public ResultBean mdmFindSelectedCollect(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return error("请输入会议id");
        }

        //会议与控制集合关联列表
//        MdmControlMeetingRel mdmControlMeetingRelParam = new MdmControlMeetingRel();
//        mdmControlMeetingRelParam.setMeetingId(meetingId);
        List<MdmControlMeetingRel> mdmControlMeetingRelList = mdmControlMeetingRelService.list(new LambdaQueryWrapperX<MdmControlMeetingRel>()
                .eq(MdmControlMeetingRel::getMeetingId, meetingId));
        return new ResultBean(mdmControlMeetingRelList);
    }

    @PostMapping("meetingRoomRels")
    public ResultBean meetingRoomRels(@RequestBody JSONObject params) {

        List<String> meetingIds = Optional.ofNullable(params.getJSONArray("meetingIds")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);

        if (CollUtil.isEmpty(meetingIds)) {
            return error("请输入会议id");
        }

        List<RoomMeeting> roomMeetingList = roomMeetingService.list(new LambdaQueryWrapperX<RoomMeeting>()
                .in(RoomMeeting::getMeetingId, meetingIds));

        Set<String> roomNos = roomMeetingList.stream().map(RoomMeeting::getRoomNo).collect(Collectors.toSet());
        Map<String, Boardroom> boardroomMap = boardroomService.list(new LambdaQueryWrapperX<Boardroom>()
                .in(Boardroom::getRoomNo, roomNos)).stream().collect(Collectors.toMap(Boardroom::getRoomNo, e -> e, (e1, e2) -> e1));

        List<JSONObject> roomMeetingJsonList = new ArrayList<>();
        for (RoomMeeting roomMeeting : roomMeetingList) {
            Boardroom boardroom = boardroomMap.get(roomMeeting.getRoomNo());

            if (boardroom == null) {
                continue;
            }

            JSONObject roomMeetingJson = new JSONObject();
            roomMeetingJson.put("meetingId", roomMeeting.getMeetingId());
            roomMeetingJson.put("roomNo", roomMeeting.getRoomNo());
            roomMeetingJson.put("roomName", boardroom.getRoomName());
            roomMeetingJsonList.add(roomMeetingJson);
        }

        return new ResultBean(roomMeetingJsonList);
    }

    /**
     * 获取会议详情
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/6/1 13:56
     */
    @PostMapping("/audit/detail")
    @PreAuthorize("@ss.hasPermission('meeting:list:list')")
    public ResultBean auditDetail(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");
        if (meetingId == null) {
            return error("会议id不能为空");
        }
        //验证是否有会议访问资格
        boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
        Boolean attendMeeting = meetingService.validateUserAttendMeetingPermission(Collections.singleton(meetingId));
        if (!browseQualifiedForUser && !attendMeeting) {
            return error("您没有权限");
        }

        MeetingDetailDTO navigationMeetingDetail = meetingService.getNavigationMeetingDetail(meetingId);

        //获取会议预约记录
        return new ResultBean(navigationMeetingDetail);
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


    /***删除会议纪要模板*/
    @PostMapping("minutesTemplate/del")
    public ResultBean delMinutesTemplate(@RequestBody JSONObject param) {
        String pkid = param.getString("pkid");
        if(ObjectUtils.isEmpty(pkid)){
            throw new OtherException("缺少必要参数");
        }
        return new ResultBean(meetingMinutesTemplateService.removeByIds( Arrays.asList(pkid.split(","))));
    }

    /***保存会议纪要模板*/
    @PostMapping("minutesTemplate/save")
    public ResultBean saveMinutesTemplate(String minutesName,String minutesContent,String pkid,Boolean isDefault, @RequestParam(required = false) MultipartFile file) {
        if(ObjectUtils.isEmpty(minutesName) || ObjectUtils.isEmpty(minutesContent)){
            throw new OtherException("名称与内容不能为空");
        }
        if(ObjectUtils.isEmpty(pkid) && ObjectUtils.isEmpty(file)){
            throw new OtherException("新增模板时缩略图不能为空");
        }

        meetingMinutesTemplateService.saveMinutesTemplate(pkid,minutesName,minutesContent,file,uploadRoot, isDefault);
        return new ResultBean();
    }
    /***保存会议纪要*/
    @PostMapping("minutes/save")
    public ResultBean saveMeetingMinutes(@RequestBody JSONObject meetingMinutesRequest) {
        String  minutesContent = meetingMinutesRequest.getString("minutesContent");
        String  meetingId = meetingMinutesRequest.getString("meetingId");
        String  templateId = meetingMinutesRequest.getString("templateId");
        String  pkid = meetingMinutesRequest.getString("pkid");
        if(ObjectUtils.isEmpty(meetingId)){
            throw new OtherException("会议参数不能为空");
        }
        if(ObjectUtils.isEmpty(templateId)){
            throw new OtherException("模板参数不能为空");
        }
        if(ObjectUtils.isEmpty(minutesContent)){
            throw new OtherException("内容不能为空");
        }
        MeetingMinutes meetingMinutes = new MeetingMinutes();
        if(!ObjectUtils.isEmpty(pkid)){
            meetingMinutes = meetingMinutesService.getById(pkid);
            if(ObjectUtils.isEmpty(meetingMinutes)){
                throw new OtherException("会议纪要不存在");
            }
            if(!meetingMinutes.getMeetingId().equals(meetingId)){
                throw new OtherException("会议纪要主键与会议主键不匹配");
            }
        }
        meetingMinutes.setMeetingId(meetingId);
        meetingMinutes.setUserId(currSysUser().getPkid());

        List<MeetingMinutes> meetingMinutesList = meetingMinutesService.list(new LambdaQueryWrapperX<MeetingMinutes>().eq(MeetingMinutes::getMeetingId, meetingId)
                .eq(MeetingMinutes::getUserId, currSysUser().getPkid()));
        if(CollUtil.isNotEmpty(meetingMinutesList)){
            meetingMinutes = meetingMinutesList.get(0);
        }
        meetingMinutes.setMinutesContent(minutesContent);
        meetingMinutes.setTemplateId(templateId);

        if(ObjectUtils.isEmpty(meetingMinutes.getPkid())){
            meetingMinutesService.save(meetingMinutes);
        }else{
            meetingMinutesService.updateById(meetingMinutes);
        }
        return new ResultBean(meetingMinutes);
    }

    /***获取会议纪要*/
    @PostMapping("minutes/get")
    public ResultBean getMeetingMinutes(@RequestBody JSONObject meetingMinutesRequest) {
        String  meetingId = meetingMinutesRequest.getString("meetingId");
        if(ObjectUtils.isEmpty(meetingId)){
            throw new OtherException("会议参数不能为空");
        }

        return new ResultBean(meetingMinutesService.list(new LambdaQueryWrapperX<MeetingMinutes>().eq(MeetingMinutes::getMeetingId, meetingId).eq(MeetingMinutes::getUserId, currSysUser().getPkid())));
    }

    /***获取会议纪要*/
    @PostMapping("meetingAbstract")
    public ResultBean getmeetingAbstract(@RequestBody JSONObject meetingMinutesRequest) {
        String  meetingId = meetingMinutesRequest.getString("meetingId");
        if(ObjectUtils.isEmpty(meetingId)){
            throw new OtherException("会议参数不能为空");
        }
        Meeting meeting = meetingService.getById(meetingId);
        if(ObjectUtils.isEmpty( meeting)){
            throw new OtherException("会议不存在");
        }
        meetingAbstractService.getMeetingAbstract(meetingId,meeting.getTenantId());
        return new ResultBean();
    }


}

