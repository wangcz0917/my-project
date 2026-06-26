package com.deskmedia.api.external;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.RoomMeeting;
import com.deskmedia.business.vote.service.VoteItemService;
import com.deskmedia.dto.MeetingCopyDTO;
import com.deskmedia.dto.MeetingStatusUpdateControlDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.other.service.impl.JobService;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.business.vote.entity.VoteExclude;
import com.deskmedia.business.vote.entity.VoteHistory;
import com.deskmedia.business.vote.entity.VoteItem;
import com.deskmedia.business.vote.service.VoteExcludeService;
import com.deskmedia.business.vote.service.VoteHistoryService;
import com.deskmedia.business.vote.service.VoteService;
import com.deskmedia.dto.MeetingContainDetailDTO;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.IUtils;
import com.deskmedia.utils.TemplateUtils;
import com.deskmedia.utils.ZipUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.text.MessageFormat;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description:  会议对接接口
 *
 * @Author:zhouxiong
 * @Date:2022年6月16日16:47:36
 */
@Slf4j
@RestController
@RequestMapping("/external/meeting")
public class ExternalMeetingApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(ExternalMeetingApi.class);

    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private UserService userService;
    @Autowired
    private VoteService voteService;
    @Autowired
    private VoteItemService voteItemService;

    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private RoomMeetingService roomMeetingService;

    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private JobService jobService;
    @Autowired
    private CommentImageService commentImageService;
    @Autowired
    private VoteHistoryService voteHistoryService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private ThreadPoolTaskExecutor slicingThreadPool;
    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Resource
    private VoteExcludeService voteExcludeService;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private ThreadPoolTaskExecutor commonThreadPool;

    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;


    private static final String NONEED = "noNeed";


    @Value("${upload.root}")
    private String uploadRoot;
    @Value("#{'${check-pwd.extensions:}'.split(',')}")
    private List<String> checkPwdExtensionList;

    /**
     * 获取会议列表
     *
     * @return
     * @author zhouxiong
     * @date 2022/6/16
     */
    @PostMapping("/getMeetingInfo")
    public ResultBean getMeetingInfo(@RequestBody JSONObject params) {

        logger.info("OA获取会议列表接口传入参数：" + params);
        // 会议室名称
        String roomNo = ConstKit.DEFAULT_ROOMNO;
        // 对方会议id
        String guid = params.getString("meetingGuid");
        // 会议名称
//        String meetingName = params.getString("meetingName");
        // 查询会议信息
        List<Meeting> meetingList = meetingService.findExternalMeeting(roomNo, guid, null);
        Set<String> meetingIds = meetingList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        //获取会议创建人列表
        Map<String, User> userMap = userService.findUserListByUserIds(meetingList.parallelStream().map(Meeting::getCreator).collect(Collectors.toList())).parallelStream().collect(Collectors.toMap(User::getPkid, user -> user, ((user1, user2) -> user1)));
        //获取会议所属会议室
        Map<String, List<RoomMeeting>> meetingRoomListMap = roomMeetingService.list(new LambdaQueryWrapperX<RoomMeeting>()
                .eq(RoomMeeting::getMeetingId, meetingIds)).stream().collect(Collectors.groupingBy(RoomMeeting::getMeetingId));

        //返回数据
        JSONArray result = new JSONArray();
        //对返回数据进行处理
        List<RoomMeeting> emptyList = new ArrayList<>();
        for (Meeting meeting : meetingList) {
            List<RoomMeeting> roomMeetingList = Optional.ofNullable(meetingRoomListMap.get(meetingRoomListMap)).orElse(emptyList);

            JSONObject meetingInfo = new JSONObject();
            meetingInfo.put("Meetingguid", meeting.getExternalKey());
            meetingInfo.put("pkid", meeting.getPkid());
            meetingInfo.put("meetingName", meeting.getMeetingName());
            meetingInfo.put("MStatus", meeting.getStatus());
            meetingInfo.put("openTime", meeting.getOpenTime());
            meetingInfo.put("closeTime", meeting.getCloseTime());
            meetingInfo.put("creator", meeting.getCreator());
            meetingInfo.put("creatorName", Optional.ofNullable(userMap.get(meeting.getCreator())).orElseGet(User::new).getUserName());
            meetingInfo.put("introduction", meeting.getIntroduction());
            meetingInfo.put("roomNos", roomMeetingList.stream().map(RoomMeeting::getRoomNo).collect(Collectors.toSet()));
            result.add(meetingInfo);
        }
        // 返回数据
        return new ResultBean(result);
    }

    /**
     * 删除会议
     *
     * @return
     * @author zhouxiong
     * @date 2022/6/16
     */
    @PostMapping("/delete")
    public ResultBean deleteMeeting(@RequestBody JSONObject params) {

        logger.info("OA删除会议接口传入参数：" + params);

        List<String> meetingGuids = null;
        try{
            meetingGuids = Optional.ofNullable(params.getJSONArray("meetingGuids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
        }catch (Exception e){
            throw new OtherException("请检查参数是否正确。", e);
        }

        Set<String> meetingIds = new HashSet<>();
        // 查询每个编号的会议，如果会议正在进行就跳过
        for (String meetingGuid : meetingGuids) {
            // 判空
            if (StrUtil.isEmpty(meetingGuid)) {
                continue;
            }
            Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, meetingGuid));
            // 判断
            if (meeting == null) {
                return error("当前会议已删除！");
            }
            if (meeting.getStatus().equals(MeetingStatus.progress.getValue())) {
                return error("无法删除正在进行中的会议！");
            }
            meetingIds.add(meeting.getPkid());
        }
        meetingIds.forEach(e -> jobService.delMeetingStaticJob(e));
        meetingService.deleteByIds(meetingIds);

        return new ResultBean();
    }

    @PostMapping("/save")
    public ResultBean save(@RequestBody JSONObject params, HttpServletRequest request) {

        logger.info("OA创建会议接口传入参数：" + params);
        String newMeetingGuId = params.getString("newMeetingGuId");
        String roomNo = params.getString("roomNo");
        String meetingName = params.getString("meetingName");
        String participants = params.getString("participants");
        Date openTime = params.getDate("openTime");
        Integer encryptLevel = ConstKit.DEFAULT_TYPE_ONE;
        Integer encodeFileType = ConstKit.DEFAULT_TYPE_ZERO;
        String closeTimeStr = params.getString("closeTime");
        // 发起人id
        String originatorId = currSysUser().getPkid();
        // 发起人名称
        String originatorName = currSysUser().getNickname();
        //议题数据
        JSONArray meetingTopicList = params.getJSONArray("topicList");

        //会议参数判断
        if (newMeetingGuId == null || newMeetingGuId.equals("")) {
            return error("会议接入id不能为空！");
        }

        if (roomNo == null || roomNo.equals("")) {
            return error("会议室编号不能为空！");
        }

        if (meetingName == null || meetingName.equals("")) {
            return error("请输入会议名称！");
        }

        if (meetingName.length() > 80) {
            return error("会议名称最多80字！");
        }

        if (originatorId == null || originatorId.equals("") || originatorName == null || originatorName.equals("")) {
            return error("请选择会议发起人！");
        }

        if (openTime == null || openTime.equals("") || closeTimeStr == null || closeTimeStr.equals("")) {
            return error("请选择会议时间！");
        }

        Meeting oldMeeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, newMeetingGuId));
        if (oldMeeting != null) {
            return error("当前会议接入id已存在！");
        }

        //检查特殊字符
        Meeting.checkSpecialCharacter(meetingName);
        Meeting.checkSpecialCharacter(originatorName);


        //当前用户信息
        User user = currSysUser();


        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        if (boardroom == null) {
            throw new OtherException("未获取到会议室信息");
        }
        MeetingTemplate defaultMeetingTemplate = meetingTemplateService.list(new LambdaQueryWrapperX<MeetingTemplate>().eq(MeetingTemplate::getIsDefault, true).eq(MeetingTemplate::getTenantId, boardroom.getTenantId())).stream().findFirst().orElse(null);

        // 获取模板信息
        if (defaultMeetingTemplate == null) {
            throw new OtherException("请联系管理员设置默认会议模板");
        }


        //模板会议名称
        String templateMeetingId = defaultMeetingTemplate.getRelMeetingId();
        //会议发起人
        params.put("mainRoomNo", boardroom.getRoomNo());
        params.put("guid", newMeetingGuId);
        params.put("encryptLevel", encryptLevel);
        params.put("encodeFileType", encodeFileType);
        params.put("templateMeetingId", templateMeetingId);


        //会议复制信息
        MeetingCopyDTO meetingCopyDto = MeetingCopyDTO.converToMeetingCopy(params);
        meetingCopyDto.setCreator(user.getPkid());
        meetingCopyDto.setOriginator(user.getPkid());
        meetingCopyDto.setAutoBindRoom(true);
        meetingCopyDto.setParticipants(participants);

        //设置为议题单位
        Map<MeetingParamConfig, Object> meetingParamConfigMap = new HashMap<>();
        meetingParamConfigMap.put(MeetingParamConfig.MEETING_UNIT, MeetingUnitEnum.topic.getValue());
        meetingCopyDto.setMeetingParamConfigMap(meetingParamConfigMap);

        //复制会议模板中的信息
        if(CollUtil.isEmpty(meetingTopicList)){
            meetingCopyDto.setCheckUser(true);
            meetingCopyDto.setCheckTopic(true);
            meetingCopyDto.setCheckDatum(true);
            meetingCopyDto.setCheckVote(true);
        }else{
            meetingCopyDto.setCheckUser(false);
            meetingCopyDto.setCheckTopic(false);
            meetingCopyDto.setCheckDatum(false);
            meetingCopyDto.setCheckVote(false);
        }

        //新建会议信息
        Meeting newMeetingInfo = meetingService.createExternalMeetingInfo(meetingCopyDto, uploadRoot + FilePathEnum.cut_img_path.getValue(), uploadRoot + FilePathEnum.layout_template_path.getValue(), user, meetingTopicList, uploadRoot, checkPwdExtensionList, encodeFileType);


        return new ResultBean(newMeetingGuId);
    }

    @PostMapping("/update")
    public ResultBean updateMeeting(@RequestBody JSONObject params) {

        logger.info("OA修改会议接口传入参数：" + params.toString());
        String newMeetingGuId = params.getString("newMeetingGuId");
        String meetingName = params.getString("meetingName");
        Date openTime = params.getDate("openTime");
        Date closeTime = params.getDate("closeTime");
        String introduction = params.getString("introduction");
        String bigScreenWelcome = params.getString("bigScreenWelcome");
        String participants = params.getString("participants");

        Integer sort = params.getInteger("sort");


        //会议id不能为空
        if (StringUtils.isEmpty(newMeetingGuId)) {
            return error("会议接入id不能为空！");
        }

        Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, newMeetingGuId));
        if (meeting == null) {
            return error("未查询到对应会议id会议！");
        }

        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);


        if (StrUtil.isNotBlank(meetingName)) {
            Meeting.checkSpecialCharacter(meetingName);
            meeting.setMeetingName(meetingName);
        }

        boolean changeOpenTime = false;
        if (openTime != null) {
            changeOpenTime = !openTime.equals(meeting.getOpenTime());
            meeting.setOpenTime(openTime);
        }
        boolean changeCloseTime = false;
        if (closeTime != null) {
            changeCloseTime = !closeTime.equals(meeting.getCloseTime());
            meeting.setCloseTime(closeTime);
        }
        List<Integer> forbidUpdateDateStatuses = Arrays.asList(MeetingStatus.prepare.getValue(), MeetingStatus.progress.getValue(), MeetingStatus.SHZ.getValue());
        if(forbidUpdateDateStatuses.contains(meeting.getStatus()) && (changeOpenTime || changeCloseTime)){
            return error("当前会议正处于进行中或审核中，无法修改会议时间！");
        }

        if(sort != null){
            meeting.setSort(sort);
        }
        if (StrUtil.isNotBlank(introduction)) {
            Meeting.checkSpecialCharacter(introduction);
            meeting.setIntroduction(introduction);
        }

        // 大屏欢迎词，用于预开始会议大屏显示的内容
        if(StrUtil.isNotBlank(bigScreenWelcome)){
            meetingDetail.setBigScreenWelcome(bigScreenWelcome);
        }
        if(StrUtil.isNotBlank(participants)){
            meeting.setParticipants(participants);
        }

        meetingService.updateMeetingAndDetail(meeting, meetingDetail);
        jobService.updateMeetingStaticJob(meeting);

        return new ResultBean(meeting.getExternalKey());
    }


    @PostMapping("/update/status")
    public ResultBean updateMeetingStatus(@RequestBody JSONObject params) {

        logger.info("OA修改会议状态接口传入参数：" + params.toString());
        String meetingGuid = params.getString("meetingGuid");
        Integer status = params.getInteger("meetingStatus");

        //会议id不能为空
        if (StringUtils.isEmpty(meetingGuid)) {
            return error("会议接入id不能为空！");
        }

        Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, meetingGuid));
        if (meeting == null) {
            return error("未查询到对应会议id会议！");
        }

        MeetingStatus meetingStatus = Arrays.stream(MeetingStatus.values()).filter(e -> e.getValue().equals(status)).findFirst().orElse(null);

        if (meetingStatus == null) {
            return error("请输入正确的会议状态！");
        }

        MeetingStatusUpdateControlDTO controlDTO = new MeetingStatusUpdateControlDTO();
        controlDTO.setIsRefreshTable(true);
        meetingService.updateMeetingStatus(meeting.getPkid(), meetingStatus, controlDTO);

        return new ResultBean(meeting.getExternalKey());
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 会议导出
     *
     * @return
     * @Author:zhouxiong
     * @Date:2022年6月22日09:10:44
     */
    @GetMapping("/meetingPackage")
    public void meetingPackage(HttpServletResponse response, @RequestBody JSONObject param) {

        logger.info("OA会议导出接口传入参数：" + param);

        String meetingGuid = param.getString("meetingGuid");
        String exportContent = param.getString("exportContent");


        try (OutputStream responseOutputStream = response.getOutputStream()){

            Meeting meeting = meetingService.lambdaQuery().eq(Meeting::getExternalKey, meetingGuid).list().stream().findFirst().orElse(null);
            if(meeting == null){
                throw new OtherException("根据外部会议id未获取到对应的会议信息");
            }

            //获取响应流
            response.setContentType("application/octet-stream;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(meeting.getMeetingName(), "UTF-8") + ".zip");
            response.setHeader("Pragma", "no-cache");
            response.setHeader("Cache-Control", "no-cache");
            response.setDateHeader("Expires", 0);

            //生成会议打包文件
            meetingService.meetingPackage(meeting.getPkid(), exportContent,currSysUser());

            String meetingPackageTempPath = FilePathEnum.meeting_package.getValue() + "/" + meeting.getPkid() + ".zip";
            File file = new File(uploadRoot + meetingPackageTempPath);
            try(InputStream inputStream = Files.newInputStream(file.toPath())){
                IoUtil.copy(inputStream, responseOutputStream);
            }

        } catch (Exception e) {

            logger.error("导出会议失败", e);

        }


    }
}

