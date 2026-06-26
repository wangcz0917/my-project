package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.func.Consumer3;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aspose.words.*;
import com.aspose.words.Font;
import com.deskmedia.listener.handle.DataBaseTransferElasticSearchHandle;
import org.commonmark.parser.Parser;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.ext.gfm.tables.TablesExtension;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectService;
import com.deskmedia.business.mdmcontrol.service.MdmControlMeetingRelService;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.mapper.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.node.entity.PublicNode;
import com.deskmedia.business.node.mapper.NodeMapper;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.node.service.PublicNodeService;
import com.deskmedia.business.notice.entity.Notice;
import com.deskmedia.business.notice.mapper.NoticeMapper;
import com.deskmedia.business.notice.mapper.NoticeSendeeMapper;
import com.deskmedia.business.notice.service.NoticeService;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.business.other.service.impl.DatumUploadService;
import com.deskmedia.business.other.service.impl.JobService;
import com.deskmedia.business.other.service.impl.WebService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomMeeting;
import com.deskmedia.business.room.entity.RoomUserRel;
import com.deskmedia.business.room.mapper.BoardroomMapper;
import com.deskmedia.business.room.mapper.RoomMeetingMapper;
import com.deskmedia.business.room.mapper.RoomNodeRelMapper;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.screenlayout.service.impl.LayoutTemplateServiceImpl;
import com.deskmedia.business.shout.entity.ShoutSever;
import com.deskmedia.business.shout.mapper.ShoutSeverMapper;
import com.deskmedia.business.shout.service.ShoutSeverService;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.system.service.WebSocketService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.*;
import com.deskmedia.business.user.mapper.UserMeetingShowValueMapper;
import com.deskmedia.business.user.service.*;
import com.deskmedia.business.voice.service.VoiceParagraphService;
import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.business.vote.mapper.VoteHistoryMapper;
import com.deskmedia.business.vote.mapper.VoteItemMapper;
import com.deskmedia.business.vote.mapper.VoteMapper;
import com.deskmedia.business.vote.service.VoteService;
import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import com.deskmedia.business.workflow.entity.TblWorkflowManage;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import com.deskmedia.business.workflow.service.TblWorkflowApprovalService;
import com.deskmedia.business.workflow.service.TblWorkflowManageService;
import com.deskmedia.business.workflow.service.TblWorkflowNodeService;
import com.deskmedia.business.workflow.service.TblWorkflowRelationService;
import com.deskmedia.dto.*;
import com.deskmedia.dto.http.request.SlicingRequest;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.utils.*;
import com.deskmedia.vo.SysConst;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.entity.ContentType;
import org.commonmark.renderer.html.HtmlRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Slf4j
@Service
public class MeetingServiceImpl extends BaseServiceImpl<MeetingMapper, Meeting> implements MeetingService {

    @Autowired
    private MeetingMapper meetingMapper;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private MeetingLayoutTempService meetingLayoutTempService;
    @Autowired
    private UserService userService;
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private MeetingUserMapper meetingUserMapper;
    @Autowired
    private UserMeetingShowValueMapper userMeetingShowValueMapper;
    @Autowired
    private UserMeetingShowValueService userMeetingShowValueService;
    @Autowired
    private TopicUserMapper topicUserMapper;
    @Autowired
    private MeetingTopicMapper meetingTopicMapper;
    @Autowired
    private MeetingLayoutTempMapper meetingLayoutTempMapper;
    @Autowired
    private VoteMapper voteMapper;
    @Autowired
    private VoteService voteService;
    @Autowired
    private VoteHistoryMapper voteHistoryMapper;
    @Autowired
    private VoteItemMapper voteItemMapper;
    @Autowired
    private NoticeMapper noticeMapper;
    @Autowired
    private NoticeSendeeMapper noticeSendeeMapper;
    @Autowired
    private ShoutSeverMapper shoutSeverMapper;
    @Autowired
    private MeetingAbstractService meetingAbstractService;
    @Autowired
    private LayoutTemplateServiceImpl layoutTemplateService;
    @Autowired
    private MeetingUserService meetingUserService;
    @Autowired
    private BoardroomMapper boardroomMapper;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private RoomNodeRelMapper roomNodeRelMapper;
    @Autowired
    private RoomMeetingMapper roomMeetingMapper;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private NoticeService noticeService;
    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private NodeMapper nodeMapper;
    @Autowired
    private DatumMapper datumMapper;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private WebService webService;
    @Autowired
    private VoiceParagraphService voiceParagraphService;
    @Autowired
    private PublicNodeService publicNodeService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private UserDepartmentRelService userDepartmentRelService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private DatumUploadService datumUploadService;
    @Autowired
    private FileUtils fileUtils;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private TblWorkflowRelationService tblWorkflowRelationService;
    @Autowired
    private ExtendFieldPropertyService extendFieldPropertyService;
    @Autowired
    private ExtendFieldGroupRelationService extendFieldGroupRelationService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private MdmControlMeetingRelService mdmControlMeetingRelService;
    @Autowired
    private MdmControlCollectService mdmControlCollectService;
    @Autowired
    private TblWorkflowNodeService tblWorkflowNodeService;
    @Autowired
    private TblWorkflowApprovalService tblWorkflowApprovalService;
    @Autowired
    private TblWorkflowManageService tblWorkflowManageService;
    @Autowired
    private AttachmentService attachmentService;
    @Autowired
    private MeetingDatumCatalogueService meetingDatumCatalogueService;
    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private ShoutSeverService shoutSeverService;
    @Autowired
    private DatumService datumService;
    @Autowired
    private FileFormatService fileFormatService;
    @Autowired
    private MeetingDatumPageService meetingDatumPageService;
    @Autowired
    private DatumCommentDataService datumCommentDataService;
    @Autowired
    private CommentImageService commentImageService;
    @Autowired
    private MeetingMinutesService meetingMinutesService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Autowired
    private MeetingAbstractService MeetingAbstractService;
    @Autowired
    private DataBaseTransferElasticSearchHandle dataBaseTransferElasticSearchHandle;
    @Autowired
    private ThreadPoolTaskExecutor commonThreadPool;


    @Autowired
    private ThreadPoolTaskExecutor slicingThreadPool;
    @Value("${slicing.service.url}")
    private String slicingServiceUrl;
    @Autowired
    @Qualifier("quartzServiceImpl")
    private JobService jobService;

    private static final Logger logger = LoggerFactory.getLogger(MeetingServiceImpl.class);


    @Value("${upload.root}")
    private String uploadRoot;

    @Value("${upload.url}")
    private String uploadUrl;

    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;
    @Value("${voice.provider}")
    public String provider;

    /**
     * 切图压缩包存放路径
     */
    @Value("${meeting.zippages:/UploadFile/zippages}")
    private String zipPagePath;


    @Override
    public IPage<Meeting> findMeetingPage(Map<String, Object> params, int pageNo, Integer pageSize) {

        IPage<Meeting> page = new Page<>(pageNo, pageSize);
        // 条件查询会议集合数据
        IPage<Meeting> meetingList = meetingMapper.findMeetingListByParams(page, params);

        //发起人主键集合
        List<String> userIds = new ArrayList<>();
        userIds.addAll(meetingList.getRecords().parallelStream().map(Meeting::getOriginator).filter(BaseEntity::validPrimaryKey).collect(Collectors.toList()));
        userIds.addAll(meetingList.getRecords().parallelStream().map(Meeting::getCreator).filter(BaseEntity::validPrimaryKey).collect(Collectors.toList()));

        Map<String, User> userMap = userService.findByIds(userIds).parallelStream().collect(Collectors.toMap(BaseEntity::getPkid, u -> u, (u1, u2) -> u1));
        User emptyUser = new User();
        for (Meeting meeting : meetingList.getRecords()) {
            // 格式化会议名称放入会议名称
            meeting.setMeetingName(FormatUtils.formatMeetingName(meeting.getMeetingName()));
            User createUser = Optional.ofNullable(userMap.get(meeting.getCreator())).orElse(emptyUser);
            User originatorUser = Optional.ofNullable(userMap.get(meeting.getOriginator())).orElse(emptyUser);
            meeting.setCreatorName(createUser.getNickname());
            meeting.setOriginatorName(originatorUser.getNickname());

        }


        // 返回数据
        return meetingList;
    }


    @Override
    public List<Meeting> findMeetingListByParams(Map<String, Object> params) {
        IPage<Meeting> page = new Page<>(1, -1);
        return meetingMapper.findMeetingListByParams(page, params).getRecords();
    }

    @Override
    public List<Meeting> findMeetingListByMeetingDTO(MeetingDTO meetingDTO) {
        return meetingMapper.findMeetingListByMeetingDTO(meetingDTO);
    }

    @Override
    public Meeting findProceedMeetingByRoomNo(String roomNo) {

        Map<String, Object> params = new HashMap<>();
        params.put("roomNos", Collections.singletonList(roomNo));
        params.put("statuses", Arrays.asList(MeetingStatus.progress.getValue(), MeetingStatus.prepare.getValue()));
        params.put("type", MeetingTypeEnum.ORDINARY.getValue());
        IPage<Meeting> page = new Page<>(1, -1);
        return meetingMapper.findMeetingListByParams(page, params).getRecords().stream().findFirst().orElse(null);
    }

    @Override
    public void deleteByIds(Set<String> meetingIds) {
        if (CollUtil.isEmpty(meetingIds)) {
            return;
        }

        //获取议题
//        List<MeetingTopic> meetingTopicList = meetingTopicService.findByFieldValues(MeetingTopic.Fields.meetingId, meetingIds);
        List<MeetingTopic> meetingTopicList = meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                .in(MeetingTopic::getMeetingId, meetingIds));
        Set<String> meetingTopicIds = meetingTopicList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());

        //删除会议本身
//        super.deleteByIds(Meeting.class, meetingIds);
        super.removeByIds(meetingIds);

        //根据会议id删除多会议室的中间表
//        roomMeetingService.deleteByFieldValues(RoomMeeting.Fields.meetingId, meetingIds);
        roomMeetingService.remove(new LambdaQueryWrapperX<RoomMeeting>()
                .in(RoomMeeting::getMeetingId, meetingIds));
        //批量删除会议议题
        meetingTopicService.deleteByIds(meetingTopicIds);
        //删除会议详情
//        meetingDetailService.deleteByFieldValues(MeetingDetail.Fields.meetingId, meetingIds);
        meetingDetailService.remove(new LambdaQueryWrapperX<MeetingDetail>()
                .in(MeetingDetail::getMeetingId, meetingIds));
        //批量删除参会相关人员
//        meetingUserService.deleteByFieldValues(MeetingUser.Fields.meetingId, meetingIds);
        meetingUserService.remove(new LambdaQueryWrapperX<MeetingUser>()
                .in(MeetingUser::getMeetingId, meetingIds));
        //批量删除会议前后屏布局
//        meetingLayoutTempService.deleteByFieldValues(MeetingLayoutTemp.Fields.meetingId, meetingIds);
        meetingLayoutTempService.remove(new LambdaQueryWrapperX<MeetingLayoutTemp>()
                .in(MeetingLayoutTemp::getMeetingId, meetingIds));
        //批量删除人员参会前后屏显示各参数值
//        userMeetingShowValueService.deleteByFieldValues(UserMeetingShowValue.Fields.meetingId, meetingIds);
        userMeetingShowValueService.remove(new LambdaQueryWrapperX<UserMeetingShowValue>()
                .in(UserMeetingShowValue::getMeetingId, meetingIds));
        //批量删除会议通知
//        noticeService.deleteByFieldValues(Notice.Fields.meetingId, meetingIds);
        noticeService.remove(new LambdaQueryWrapperX<Notice>()
                .in(Notice::getMeetingId, meetingIds));
        //批量删除会议呼叫服务
//        shoutSeverService.deleteByFieldValues(ShoutSever.Fields.meetingId, meetingIds);
        shoutSeverService.remove(new LambdaQueryWrapperX<ShoutSever>()
                .in(ShoutSever::getMeetingId, meetingIds));
        // 删除该会议的前后屏模板文件
        layoutTemplateService.deleteLayoutTemp(meetingIds.toArray(new String[]{}), FilePathEnum.layout_template_path.getValue(), uploadRoot);
        //删除拓展字段关联及值
        extendFieldGroupRelationService.deleteExtendFieldGroupByRelationIds(new ArrayList<>(meetingIds));
        //删除mdm控制信息
        mdmControlMeetingRelService.deleteByMeetingIds(meetingIds);

        //删除全部会议流程流程
        for (String meetingId : meetingIds) {
            // 删除定时任务
            jobService.delMeetingStaticJob(meetingId);
            tblWorkflowRelationService.deleteALLByRelationId(meetingId);
        }
    }


    @Override
    public Meeting copyMeetingInfo(MeetingCopyDTO meetingCopyDto, String cutImgPath, String imgSavePath, User creator) throws OtherException {
        String templateMeetingId = meetingCopyDto.getTemplateMeetingId();
        boolean checkUser = meetingCopyDto.getCheckUser();
        boolean checkTopic = meetingCopyDto.getCheckTopic();
        boolean checkData = meetingCopyDto.getCheckDatum();
        boolean checkVote = meetingCopyDto.getCheckVote();
        boolean checkMdm = Optional.ofNullable(meetingCopyDto.getCheckMdmConfig()).orElse(Boolean.TRUE);
        //绑定会议室，默认不自动绑定
        boolean autoBindRoom = Optional.ofNullable(meetingCopyDto.getAutoBindRoom()).orElse(Boolean.FALSE);
        String mainRoomNo = meetingCopyDto.getMainRoomNo();
        List<String> branchRoomNos = meetingCopyDto.getBranchRoomNos();

        //指定的会议配置
        Map<MeetingParamConfig, Object> meetingParamConfigMap = meetingCopyDto.getMeetingParamConfigMap();
        //获取排序号
        Integer meetingMaxSort = super.selectNextMaxSort();
        //获取新会议信息
        Meeting newMeeting = new Meeting();
        //获取模板会议信息
        Meeting tempMeeting = this.getMeetingContainDetail(templateMeetingId);
        //模板会议信息不能为空
        if (tempMeeting == null) {
            return null;
        }
        //复制会议信息
        BeanUtil.copyProperties(meetingCopyDto, newMeeting);
        newMeeting.setPkid(null);
        newMeeting.setStatus(MeetingStatus.enabled.getValue());
        newMeeting.setType(MeetingTypeEnum.ORDINARY.getValue());
        newMeeting.setExternalKey(Optional.ofNullable(meetingCopyDto.getExternalKey()).filter(StrUtil::isNotBlank).orElse(UUIDUtils.getUUID()));
        newMeeting.setMeetingTemplateId(tempMeeting.getMeetingTemplateId());
        newMeeting.setNavigationId(tempMeeting.getNavigationId());
        newMeeting.setSort(meetingMaxSort);
        super.save(newMeeting);


        //新会议ID
        String meetingId = newMeeting.getPkid();

        //保存详情信息
        MeetingDetail meetingDetail = Optional.ofNullable(newMeeting.getMeetingDetail()).orElseGet(MeetingDetail::new);
        meetingDetailService.saveMeetingDetail(meetingId, meetingDetail);


        //复制参会人员
        if (checkUser) {
            meetingUserService.copyMeetingRelatedUserService(templateMeetingId, meetingId);
        }

        // 先判断是否复制议题
        if (checkTopic) {
            meetingTopicService.copyMeetingTopicInfo(templateMeetingId, meetingId, checkUser, checkData, checkVote);
        }
        //复制前后屏模板
        meetingLayoutTempService.copyMeetingTopicInfo(templateMeetingId, meetingId);
        //复制前后屏桌牌图片
        layoutTemplateService.copyLayoutTemp(templateMeetingId, meetingId, imgSavePath);

        //复制议题资料源文件
        if (checkData) {
            if (minioEnabled) {
                try {
                    fileUtils.downMinioFolder(cutImgPath + "/" + templateMeetingId);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            File oldFile = new File(cutImgPath + "/" + templateMeetingId);
            File newFile = new File(cutImgPath + "/" + meetingId);

            if (newFile.exists()) {
                newFile.delete();
            }

            if (oldFile.exists()) {

                try {
                    org.apache.commons.io.FileUtils.copyDirectory(oldFile, newFile);
                    if (minioEnabled) {
                        fileUtils.saveFolder(cutImgPath + "/" + meetingId);
                    }
                } catch (IOException e) {
                    throw new OtherException("复制会议资料失败", e);
                }

            }


            if (minioEnabled) {
                try {
                    if (oldFile.exists()) {
                        FileUtils.deleteLocalFolder(oldFile.getPath());
                    }
                    if (newFile.exists()) {
                        FileUtils.deleteLocalFolder(newFile.getPath());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        //复制模板会议的配置
        paramConfigBusinessService.createCopyMeetingTemplateParamConfig(newMeeting.getMeetingTemplateId(), newMeeting.getPkid());

        //复制模板中的mdm配置组
        if (checkMdm) {
            mdmControlMeetingRelService.saveMdmControlMeetingRelFromTemplate(newMeeting.getPkid(), templateMeetingId);
        }

        //更新为指定的配置
        if (CollUtil.isNotEmpty(meetingParamConfigMap)) {
            meetingParamConfigMap.forEach((k, v) -> paramConfigBusinessService.lambdaUpdate().eq(ParamConfigBusiness::getBusinessId, newMeeting.getPkid()).eq(ParamConfigBusiness::getConfigNo, k.name()).update(new ParamConfigBusiness().setConfigValue(v.toString())));
        }

        //绑定会议室
        if (autoBindRoom) {
            roomMeetingService.saveRoomMeeting(newMeeting.getPkid(), mainRoomNo, new HashSet<>(branchRoomNos));
        }

        return newMeeting;

    }

    @Override
    public Meeting completeMeeting(String meetingId, String userId) {


        Meeting meetingInfo = super.getById(meetingId);
        List<String> meetingRoomNos = roomMeetingService.getRoomNosByMeetingId(meetingInfo.getPkid());

        //验证普通会议时间是否冲突
        if (MeetingTypeEnum.ORDINARY.getValue().equals(meetingInfo.getType())) {
            Map<String, Object> params = new HashMap<>();
            params.put("roomNos", meetingRoomNos);
            params.put("openDate", DateUtil.format(meetingInfo.getOpenTime(), ConstKit.DEFAULT_DATE_FORMAT));
            params.put("closeDate", DateUtil.format(meetingInfo.getCloseTime(), ConstKit.DEFAULT_DATE_FORMAT));
            params.put("statuses", Meeting.MEETING_OCCUPIED_STATUSES);
            params.put("type", MeetingTypeEnum.ORDINARY.getValue());
            List<Meeting> meetingList = this.findMeetingListByParams(params);

            if (CollectionUtil.isNotEmpty(meetingList)) {
                throw new OtherException("当前会议时间已被占用，请返回第一步重新确定会议时间");
            }
        }

        List<Boardroom> boardroomList = new ArrayList<>();
        if (!meetingRoomNos.isEmpty()) {
            boardroomList = boardroomService.list(new LambdaQueryWrapperX<Boardroom>().in(Boardroom::getRoomNo, meetingRoomNos));
        }
        long count = boardroomList.stream().filter(e -> e.getCanAudit() != null && e.getCanAudit()).count();
        //需要审批
        if (count > 0) {

            TblWorkflowManage meetingWorkflowManage = tblWorkflowRelationService.createMeetingWorkFlow(meetingInfo);
            if (meetingWorkflowManage == null || WorkflowStatusEnum.COMPLETED.getValue().equals(meetingWorkflowManage.getWorkflowStatus())) {
                meetingInfo.setStatus(MeetingStatus.notStarted.getValue());
            } else {
                meetingInfo.setStatus(MeetingStatus.SHZ.getValue());
            }
            super.updateById(meetingInfo);
        } else {
            meetingInfo.setStatus(MeetingStatus.notStarted.getValue());
            super.updateById(meetingInfo);
        }


        // 发送通知
        if (meetingInfo.getType().equals(MeetingTypeEnum.ORDINARY.getValue())) {
            noticeService.saveSendNoticeInfo(meetingInfo, meetingInfo.getCreator(), NoticeType.meeting, MeetingRemindEvent.MEETING_START);
            noticeService.saveSendNoticeInfo(meetingInfo, meetingInfo.getCreator(), NoticeType.waitAudit, MeetingRemindEvent.MEETING_AUDIT);
        }


        if (meetingInfo.getType().equals(MeetingTypeEnum.ORDINARY.getValue())) {
            jobService.addMeetingStaticJob(meetingInfo);
        }


        return meetingInfo;

    }

    @Override
    public void setMeetingStatus(Meeting oldMeeting, MeetingDetail meetingDetail, String roomNo, String tempSavPath, String uploadRoot) throws IOException, InterruptedException {
        if (oldMeeting.getStatus().intValue() == MeetingStatus.progress.getValue()) {
            //将进行中的会议改为已结束  从逻辑上看，切换会议，原会议应该已经结束 from yhb
            meetingMapper.updateByStatus(roomNo, MeetingStatus.ended.getValue(), MeetingStatus.progress.getValue());
        }

        this.updateMeetingAndDetail(oldMeeting, meetingDetail);
    }


    @Override
    public Integer findMeetingMaxSort(String roomNo) {
        return meetingMapper.findMeetingMaxSort(roomNo);
    }


    @Override
    public void updateMeetingStatus(String meetingId, MeetingStatus meetingStatus, MeetingStatusUpdateControlDTO updateControlDTO) throws OtherException {


        Boolean isRefreshTable = Optional.ofNullable(updateControlDTO.getIsRefreshTable()).orElse(false);

        //修改会议状态
        if (meetingStatus != null) {

            try {

                Meeting meeting = super.getById(meetingId);
                if (meeting == null) {
                    throw new OtherException("未获取到会议信息");
                }

                MeetingStatus nowMeetingStatus = MeetingStatus.getMeetingStatusByValue(meeting.getStatus());
                if (MeetingStatus.progress.equals(meetingStatus) || MeetingStatus.prepare.equals(meetingStatus)) {
                    if (Meeting.MEETING_UNABLE_OPEN_STATUSES.contains(nowMeetingStatus.getValue())) {
                        throw new OtherException(MessageFormat.format("会议{0}失败，当前会议处于{1}状态", meetingStatus.getName(), nowMeetingStatus.getName()));
                    }
                }

                //修改为进行中
                if (MeetingStatus.progress.equals(meetingStatus)) {
                    this.updaterPogressMeeting(meeting);
                }
                //修改为预开始
                else if (MeetingStatus.prepare.equals(meetingStatus)) {
                    this.updatePrepareMeeting(meeting);
                }
                //修改为已结束
                else if (MeetingStatus.ended.equals(meetingStatus)) {
                    this.updateEndMeeting(meeting);
                }
                //修改为已取消
                else if (MeetingStatus.canceled.equals(meetingStatus)) {
                    this.updateCancelMeeting(meeting);

                }
                //其他状态
                else {

                    meeting.setStatus(meetingStatus.getValue());
                    updateById(meeting);
                }


                //刷桌牌
                if (isRefreshTable) {
                    if (MeetingStatus.progress.equals(meetingStatus) || MeetingStatus.prepare.equals(meetingStatus) || MeetingStatus.ended.equals(meetingStatus)) {
                        //是否开始会议，用于结束会议刷空白桌牌
                        boolean isStart = MeetingStatus.progress.equals(meetingStatus) || MeetingStatus.prepare.equals(meetingStatus);
                        //异步执行刷新桌牌任务
                        layoutTemplateService.asynchronousExecutionRefreshTablePlate(meetingId, isStart, uploadUrl);
                    }
                }


            } catch (OtherException otherException) {
                throw otherException;
            } catch (Exception e) {
                throw new OtherException("修改会议状态失败", e);
            }

        }
    }


    /**
     * 开始会议
     *
     * @param startMeeting
     * @return void
     * @author chenjc
     * @date 2024/4/25 16:00
     */
    private Meeting updaterPogressMeeting(Meeting startMeeting) {

        Date nowDate = new Date();

        //验证会议所在会议室是否被占用
        List<RoomMeeting> meetingBelongToRoomList = roomMeetingService.findRoomMeetingListByMeetingIds(Collections.singletonList(startMeeting.getPkid()));

        //将会议所在会议室中正在进行中/预开始的会议全部结束
        for (RoomMeeting roomMeeting : meetingBelongToRoomList) {
            Meeting proceedMeetingInTargetRoom = this.findProceedMeetingByRoomNo(roomMeeting.getRoomNo());
            if (proceedMeetingInTargetRoom != null) {

                MeetingStatusUpdateControlDTO meetingStatusUpdateControlDTO = new MeetingStatusUpdateControlDTO();
                meetingStatusUpdateControlDTO.setIsRefreshTable(false);
                this.updateMeetingStatus(proceedMeetingInTargetRoom.getPkid(), MeetingStatus.ended, meetingStatusUpdateControlDTO);
            }
        }

        //会议单位配置
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(startMeeting.getPkid());

        //修改指定会议状态为开始
        startMeeting.setRealOpenTime(nowDate);
        startMeeting.setRealCloseTime(null);
        startMeeting.setStatus(MeetingStatus.progress.getValue());
        updateById(startMeeting);

        // 查找当前会议是否有正在进行的议题  将该默认议题开始
        List<MeetingTopic> meetingTopicList = meetingTopicService.getSortedMeetingTopicsByMeetingId(startMeeting.getPkid());
        List<String> meetingTopicIds = meetingTopicList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());

        // 如果是会议模式则全部议题状态更改为正常
        if (MeetingUnitEnum.meeting.equals(meetingUnitConfig)) {
            meetingTopicMapper.changeToRegular(startMeeting.getPkid());
        } else {

            //将会议下所有议题改为未开始
            meetingTopicService.updateMeetingTopicStatusByIds(meetingTopicIds, MeetingTopicStatus.normal);

            // 将第一个默认议题 状态变成进行中
            if (CollUtil.isNotEmpty(meetingTopicList)) {
                // 获取第一个默认议题
                MeetingTopic thisMeetingTopic = meetingTopicList.get(0);
                // 将该议题状态设置成进行中
                thisMeetingTopic.setStatus(MeetingTopicStatus.progress.getValue());
                // 修改议题
                meetingTopicService.updateById(thisMeetingTopic);
            }
        }


        //会议开始后该会议室人员状态重置
        topicUserService.resetSignStatus(startMeeting.getPkid());
        //会议开始后把当前会议中人员之前的签到图片删除
        String meetingSignPath = uploadRoot + FilePathEnum.user_sign_path.getValue() + "/" + startMeeting.getPkid();
        File file = new File(meetingSignPath);
        fileUtils.deleteFoldersAndFiles(file);
        //会议结束后根据会议id删除该会议中的人员呼叫信息
        shoutSeverService.delContentOfCallByPkId(startMeeting.getPkid());

        try {
            //开始会议时同步主动数据到ES，防止出现建会时数据漏同步问题
            commonThreadPool.execute(() -> {
                Tenant contextTenant = SystemContextHelper.getContextTenant();
                User contextUser = SystemContextHelper.getContextUser();
                dataBaseTransferElasticSearchHandle.syncMeetingAllDataToEs(contextTenant.getPkid(), contextUser.getPkid(), startMeeting.getPkid());
            });
        } catch (Exception e) {
            log.error("开始会议时同步主动数据到ES失败", e);
        }


        return startMeeting;
    }


    /**
     * 预开始会议
     *
     * @param meeting
     * @return void
     * @author chenjc
     * @date 2024/4/25 16:00
     */
    private Meeting updatePrepareMeeting(Meeting meeting) {

        //验证会议所在会议室是否被占用
        List<RoomMeeting> meetingBelongToRoomList = roomMeetingService.findRoomMeetingListByMeetingIds(Collections.singletonList(meeting.getPkid()));

        //将会议所在会议室中正在进行中/预开始的会议全部结束
        for (RoomMeeting roomMeeting : meetingBelongToRoomList) {
            Meeting proceedMeetingInTargetRoom = this.findProceedMeetingByRoomNo(roomMeeting.getRoomNo());
            if (proceedMeetingInTargetRoom != null) {
                MeetingStatusUpdateControlDTO controlDTO = new MeetingStatusUpdateControlDTO();
                controlDTO.setIsRefreshTable(false);
                this.updateMeetingStatus(proceedMeetingInTargetRoom.getPkid(), MeetingStatus.ended, controlDTO);
            }
        }

        //修改指定会议状态为开始
        meeting.setStatus(MeetingStatus.prepare.getValue());
        updateById(meeting);


        return meeting;
    }

    /**
     * 结束会议
     *
     * @param meeting
     * @return void
     * @author chenjc
     * @date 2024/4/25 16:00
     */
    private Meeting updateEndMeeting(Meeting meeting) {

        Date nowDate = new Date();

        //修改指定会议状态为结束
        meeting.setRealCloseTime(nowDate);
        meeting.setStatus(MeetingStatus.ended.getValue());
        updateById(meeting);

        //获取并修改议题状态
        List<MeetingTopic> meetingTopicList = meetingTopicService.getSortedMeetingTopicsByMeetingId(meeting.getPkid());
        List<String> meetingTopicIds = meetingTopicList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        meetingTopicService.updateMeetingTopicStatusByIds(meetingTopicIds, MeetingTopicStatus.over);


        //结束会议下进行中的投票
//        Weekend<Vote> voteWeekend = Weekend.of(Vote.class);
//        WeekendCriteria<Vote, Object> voteObjectWeekendCriteria = voteWeekend.weekendCriteria();
//        voteObjectWeekendCriteria.andEqualTo(Vote::getMeetingId, meeting.getPkid());
//        voteObjectWeekendCriteria.andEqualTo(Vote::getStatus, VoteStatus.progress.getValue());
//        List<Vote> progressVoteList = voteService.findListByExample(voteWeekend);

        List<Vote> progressVoteList = voteService.list(new LambdaQueryWrapper<Vote>()
                .eq(Vote::getMeetingId, meeting.getPkid())
                .eq(Vote::getStatus, VoteStatus.progress.getValue()));

        for (Vote vote : progressVoteList) {
            voteService.changeStatus(vote.getPkid(), VoteStatus.ended.getValue());
        }
        String enableAbstract = paramConfigBusinessService.findValueOrEnumDefault(meeting.getTenantId(), TenantParamConfig.ENABLE_ABSTRACT);
        if (ObjectUtil.isNotNull(enableAbstract) && ConstKit.DEFAULT_INTEGER_TYPE_ONE.toString().equals(enableAbstract)) {
            new Thread(() -> {
                log.info("会议结束调用千问生成会议总结");
                //会议结束调用千问生成会议总结
                meetingAbstractService.getMeetingAbstract(meeting.getPkid(), meeting.getTenantId());
            }).start();
        }


        return meeting;
    }

    /**
     * 取消会议
     *
     * @param meeting
     * @return void
     * @author chenjc
     * @date 2024/4/25 16:00
     */
    private Meeting updateCancelMeeting(Meeting meeting) {

        Date nowDate = new Date();

        //修改指定会议状态为取消
        meeting.setRealCloseTime(nowDate);
        meeting.setStatus(MeetingStatus.canceled.getValue());
        updateById(meeting);

        //获取并修改议题状态
        List<MeetingTopic> meetingTopicList = meetingTopicService.getSortedMeetingTopicsByMeetingId(meeting.getPkid());
        List<String> meetingTopicIds = meetingTopicList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        meetingTopicService.updateMeetingTopicStatusByIds(meetingTopicIds, MeetingTopicStatus.over);

        //删除审核流程及记录，下次发起时重新生成
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("relationType", WorkflowRelationTypeEnum.MEETING_ID.getValue());
        queryParams.put("workflowType", String.valueOf(WorkflowRelationTypeEnum.MEETING_ID.getValue()));
        queryParams.put("relationId", meeting.getPkid());

        TblWorkflowRelation tblWorkflowRelations = tblWorkflowRelationService.findListByParams(queryParams).stream().findFirst().orElse(null);
        if (tblWorkflowRelations != null) {
            String workflowId = tblWorkflowRelations.getWorkflowId();
            tblWorkflowManageService.removeById(workflowId);
            tblWorkflowApprovalService.remove(new LambdaQueryWrapper<TblWorkflowApproval>().eq(TblWorkflowApproval::getWorkflowNodeId, workflowId));
            tblWorkflowNodeService.remove(new LambdaQueryWrapper<TblWorkflowNode>().eq(TblWorkflowNode::getWorkflowId, workflowId));
            tblWorkflowRelationService.removeById(tblWorkflowRelations.getRelationId());
//            tblWorkflowApprovalService.deleteByFieldValues(TblWorkflowApproval.Fields.workflowNodeId, Collections.singleton(workflowId));
//            tblWorkflowNodeService.deleteByFieldValues(TblWorkflowNode.Fields.workflowId, Collections.singleton(workflowId));
//            tblWorkflowRelationService.deleteById(tblWorkflowRelations.getRelationId());
        }

        return meeting;
    }


    private void sendSocketToRooms(List<String> rooms, String meetingId, String dataMarking) {
        Integer[] clientTypes = new Integer[]{ClientType.SYSTEM.getValue(), ClientType.ELEVATOR.getValue(), ClientType.PAD.getValue(),
                ClientType.ELEVATOR_BIG_SCREEN.getValue(), ClientType.PAD_BIG_SCREEN.getValue(),
                ClientType.DOORPLATE.getValue(), ClientType.TEA_ROOM.getValue(), ClientType.WAIT_ROOM.getValue()};

        if (rooms != null && !rooms.isEmpty()) {
            String[] roomStrings = rooms.toArray(new String[rooms.size()]);
            JSONObject dataContent = new JSONObject();
            dataContent.put("roomNos", Arrays.toString(roomStrings));
            String command = SocketSend.composeSendInfo(dataMarking, dataContent.toJSONString(), roomStrings, null, null, clientTypes);
            WebSocketConfig webSocketConfig = webSocketConfigService.findRoomWebSocketConfigByMeetingId(meetingId);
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

    @Override
    public void updateNavigationMeeting(Meeting meeting) {

        this.updateById(meeting);

        //更新会议详细信息
        MeetingDetail meetingDetail = meeting.getMeetingDetail();
        if (meetingDetail != null) {
            meetingDetailService.saveMeetingDetail(meeting.getPkid(), meetingDetail);
        }

        // 获取密级配置
        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
        if (systemLevelSwitch) {
            // 删除不符合密级的人员
            meetingUserService.deleteUsersWithEncrypt(meeting.getPkid(), meeting.getEncryptLevel());
        }
    }


    @Override
    public void cancelMeeting(Meeting meeting, String currentUserId) {
        meeting.setStatus(MeetingStatus.canceled.getValue());
        super.updateById(meeting);
    }


    @Override
    public Meeting saveClientSaveMeeting(MeetingSaveDto meetingSaveDto, String currentUserId, String cutImgPath, String layoutTemplatePath) {

        // 会议下的会议室信息
        Boardroom boardroom = boardroomMapper.findBoardroomByRoomNo(meetingSaveDto.getMainRoomNo());
        if (boardroom == null) {
            throw new OtherException("未获取到会议室信息");
        }

        List<String> meetingRoomNos = new ArrayList<>();
        meetingRoomNos.add(meetingSaveDto.getMainRoomNo());

        //转换日期格式
        Date startDateTime, endDateTime;
        try {
            startDateTime = DateUtil.parse(meetingSaveDto.getStartDate(), ConstKit.DEFAULT_DATE_FORMAT);
            endDateTime = DateUtil.parse(meetingSaveDto.getEndData(), ConstKit.DEFAULT_DATE_FORMAT);
        }
        //日期转换异常
        catch (Exception e) {
            throw new OtherException("日期转换异常，请检查参数", e);
        }

        Map<String, Object> params = new HashMap<>();
        params.put("roomNos", Collections.singletonList(meetingSaveDto.getMainRoomNo()));
        params.put("openDate", DateUtil.format(startDateTime, ConstKit.DEFAULT_DATE_FORMAT));
        params.put("closeDate", DateUtil.format(endDateTime, ConstKit.DEFAULT_DATE_FORMAT));
        params.put("statuses", Meeting.MEETING_OCCUPIED_STATUSES);
        params.put("type", MeetingTypeEnum.ORDINARY.getValue());
        List<Meeting> meetingList = this.findMeetingListByParams(params);
        meetingList.removeIf(e -> e.getPkid().equals(meetingSaveDto.getMeetingId()));
        if (!meetingList.isEmpty()) {
            throw new OtherException("该时间段已有会议存在");
        }

        Meeting meeting = null;
        boolean updateMeeting = BaseEntity.validPrimaryKey(meetingSaveDto.getMeetingId());
        //是否更新会议时间标记
        boolean updateMeetingTime = false;

        //创建会议
        if (!updateMeeting) {

            MeetingTemplate meetingTemplateParam = new MeetingTemplate();
            meetingTemplateParam.setTenantId(boardroom.getTenantId());
            meetingTemplateParam.setIsDefault(true);
//            MeetingTemplate defaultMeetingTemplate = meetingTemplateService.queryListByWhere(meetingTemplateParam).stream().findFirst().orElse(null);
            MeetingTemplate defaultMeetingTemplate = meetingTemplateService.getOne(new LambdaQueryWrapperX<MeetingTemplate>()
                    .eq(MeetingTemplate::getIsDefault, true)
                    .eq(MeetingTemplate::getTenantId, boardroom.getTenantId()));

            // 获取模板信息
            if (defaultMeetingTemplate == null) {
                throw new OtherException("请联系管理员设置默认会议模板");
            }


            //因为是基于模板创建会议所以要创建复制会议所需要的信息
            MeetingCopyDTO meetingCopyDto = new MeetingCopyDTO();
            MeetingDetailDTO meetingDetailDTO = new MeetingDetailDTO();
            meetingCopyDto.setMainRoomNo(meetingSaveDto.getMainRoomNo());
            meetingCopyDto.setMeetingName(meetingSaveDto.getMeetingName());
            // 会议安排
            meetingCopyDto.setMeetingSchedule(meetingSaveDto.getMeetingSchedule());
            meetingCopyDto.setOpenTime(startDateTime);
            meetingCopyDto.setCloseTime(endDateTime);
            meetingCopyDto.setIntroduction(meetingSaveDto.getIntroduction());
            // 大屏欢迎词，用于预开始会议大屏显示的内容
            meetingDetailDTO.setBigScreenWelcome(meetingSaveDto.getBigScreenWelcome());
            // 参会人员，手动输入的人员数据
            meetingCopyDto.setParticipants(meetingSaveDto.getParticipants());

            meetingCopyDto.setIntroduction(meetingSaveDto.getIntroduction());
            meetingCopyDto.setTemplateMeetingId(defaultMeetingTemplate.getRelMeetingId());
            meetingCopyDto.setOriginator(meetingSaveDto.getOriginatorId());
            // 添加会议提醒类型
            meetingCopyDto.setRemindType(meetingSaveDto.getRemindType());

            meetingCopyDto.setCreator(currentUserId);
            meetingCopyDto.setEncryptLevel(0);

            //客户端创建会议不复制会议模板下的信息
            meetingCopyDto.setCheckUser(false);
            meetingCopyDto.setCheckDatum(false);
            meetingCopyDto.setCheckVote(false);
            //如果指定了议题则不复制模板中的议题
            meetingCopyDto.setCheckTopic(CollUtil.isEmpty(meetingSaveDto.getTopicList()));

            User user = userService.getById(currentUserId);
            /**
             * ---------修改新版开始---------
             */
            //查询设备信息
            PublicNode publicNode = new PublicNode();
            publicNode.setDeleted(false);
//            List<PublicNode> publicNodes = publicNodeService.queryListByWhere(publicNode);
            List<PublicNode> publicNodes = publicNodeService.list(new LambdaQueryWrapperX<PublicNode>()
                    .eq(PublicNode::getDeleted, false));
            String ns = "";
            for (PublicNode pn : publicNodes) {
                ns += (pn.getPkid() + ",");
            }
            if (ns.length() > 0) {
                ns = ns.substring(0, ns.length() - 1);
            }
            meetingDetailDTO.setPublicNodeIds(ns);
            meetingCopyDto.setMeetingDetail(meetingDetailDTO);
            /**
             * ---------修改新版结束---------
             */
            Integer remindType = Optional.ofNullable(meetingSaveDto.getRemindTypes()).orElseGet(HashSet::new).stream().mapToInt(Integer::intValue).sum();
            meetingCopyDto.setRemindType(remindType);


            meeting = this.copyMeetingInfo(meetingCopyDto, cutImgPath, layoutTemplatePath, user);


            //添加会议自动开始定时任务
            jobService.addMeetingStaticJob(meeting);

        }
        //更新会议/重新发起
        else {

            meeting = this.getById(meetingSaveDto.getMeetingId());
            if (meeting == null) {
                throw new OtherException("未获取到会议信息");
            }

            //更新会议信息
            meeting.setMeetingName(meetingSaveDto.getMeetingName());
            meeting.setOpenTime(startDateTime);
            meeting.setCloseTime(endDateTime);
            meeting.setOriginator(meetingSaveDto.getOriginatorId());
            // 参会人员，手动输入的人员数据
            meeting.setParticipants(meetingSaveDto.getParticipants());
            meeting.setIntroduction(meetingSaveDto.getIntroduction());

            //重置实际会议时间
            meeting.setRealOpenTime(null);
            meeting.setRealCloseTime(null);

            //删除会议参会人员
//            TopicUser topicUser = new TopicUser();
//            topicUser.setMeetingId(meeting.getPkid());
//            topicUserService.delete(topicUser);
            topicUserService.remove(new LambdaQueryWrapperX<TopicUser>()
                    .eq(TopicUser::getMeetingId, meeting.getPkid()));

            //向导更新会议信息
            this.updateNavigationMeeting(meeting);

            //是否修改了会议时间
            updateMeetingTime = startDateTime.getTime() != meeting.getOpenTime().getTime() || endDateTime.getTime() != meeting.getCloseTime().getTime();
        }


        //创建与与会议室关联
        roomMeetingService.saveRoomMeeting(meeting.getPkid(), meetingSaveDto.getMainRoomNo(), null);

        //保存议题信息
        List<TopicSaveDTO> topicList = meetingSaveDto.getTopicList();
        if (CollUtil.isNotEmpty(topicList)) {
            Meeting finalMeeting = meeting;
            List<MeetingTopic> saveOrUpdateMeetingTopicList = topicList.stream().filter(t -> !Optional.ofNullable(t.getDeleted()).orElse(false)).map(t -> MeetingTopic.convertMeetingTopic(finalMeeting.getPkid(), t)).collect(Collectors.toList());
            //被删除的议题
            List<String> deleteMeetingTopicIds = topicList.stream().filter(t -> BaseEntity.validPrimaryKey(t.getId()) && t.getDeleted()).map(TopicSaveDTO::getId).collect(Collectors.toList());
            //新增的议题
            List<MeetingTopic> saveMeetingTopicList = saveOrUpdateMeetingTopicList.stream().filter(t -> BaseEntity.invalidPrimaryKey(t.getPkid())).collect(Collectors.toList());
            //修改的议题
            List<MeetingTopic> updateMeetingTopicList = saveOrUpdateMeetingTopicList.stream().filter(t -> BaseEntity.validPrimaryKey(t.getPkid())).collect(Collectors.toList());
            meetingTopicService.removeByIds(deleteMeetingTopicIds);
            meetingTopicService.saveBatch(saveMeetingTopicList);
            updateMeetingTopicList.forEach(t -> meetingTopicService.updateById(t));
        }


        //参会部门下的用户id集合
        Set<String> attendUserIds = Optional.ofNullable(meetingSaveDto.getAttendUserIds()).orElseGet(HashSet::new);
        Set<String> attendDepartmentIds = Optional.ofNullable(meetingSaveDto.getAttendDepartmentIds()).orElseGet(HashSet::new);
        Set<String> departmentUserIds = userDepartmentRelService.findByDepartmentIds(new ArrayList<>(attendDepartmentIds)).parallelStream().map(UserDepartmentRel::getUserId).collect(Collectors.toSet());
        //参会部门下的用户作为参会用户
        attendUserIds.addAll(departmentUserIds);

        //如果指定了参会人员，则添加会议参会人员
        topicUserService.saveUserAttendToMeeting(meeting.getPkid(), attendUserIds);

        //获取会议会场信息
//        List<Boardroom> boardroomList = boardroomService.findByFieldValues(Boardroom.Fields.roomNo, meetingRoomNos);
        List<Boardroom> boardroomList = boardroomService.list(new LambdaQueryWrapperX<Boardroom>()
                .in(Boardroom::getRoomNo, meetingRoomNos));
        long count = boardroomList.stream().filter(Boardroom::getCanAudit).count();
        //需要审批
        if (count > 0) {

            TblWorkflowManage meetingWorkflowManage = tblWorkflowRelationService.createMeetingWorkFlow(meeting);
            if (meetingWorkflowManage == null || WorkflowStatusEnum.COMPLETED.getValue().equals(meetingWorkflowManage.getWorkflowStatus())) {
                meeting.setStatus(MeetingStatus.notStarted.getValue());
            } else {
                meeting.setStatus(MeetingStatus.SHZ.getValue());
            }

            super.updateById(meeting);
        } else {
            meeting.setStatus(MeetingStatus.notStarted.getValue());
            super.updateById(meeting);
        }

        //会议通知
        noticeService.saveSendNoticeInfo(meeting, currentUserId, NoticeType.meeting, MeetingRemindEvent.MEETING_START);

        return meeting;
    }


    private void setUserIds(String depId, Set<String> userids, Map<String, List<Department>> map, Map<String, Set<String>> depUserMap) {
        List<Department> departments = map.get(depId);
        if (ObjectUtil.isNotNull(departments)) {
            for (Department department : departments) {
                setUserIds(department.getPkid(), userids, map, depUserMap);
            }
        }
        Set<String> ids = depUserMap.get(depId);
        if (ObjectUtil.isNotNull(ids)) {
            userids.addAll(ids);
        }
    }


    @Override
    public Meeting getMeeting(String id) {
        return meetingMapper.selectById(id);
    }


    @Override
    public String createMeetingMinutes(String meetingId, String currentUserId, String uploadRoot, String filePath) throws IOException, OtherException {

        Map<String, Object> params = new HashMap<>();
        Meeting meeting = super.getById(meetingId);

        if (meeting == null) {
            throw new OtherException("未获取到会议信息");
        }
        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);

        String fileName = meeting.getMeetingMinutesFileName();
        //密级会议在纪要文件名中插入系统密级
        if (meeting.getEncryptLevel() != null) {
            Map<Integer, String> systemLevelMap = paramConfigSystemService.findMeetingLevelConfigMap();
            boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
            String systemLevelName = systemLevelMap.get(meeting.getEncryptLevel());
            if (systemLevelSwitch && StrUtil.isNotBlank(systemLevelName)) {
                fileName = new StringBuffer(fileName).insert(fileName.lastIndexOf("."), "（" + systemLevelName + "）").toString();
            }
        }

        List<MeetingTopic> topics = meetingTopicService.findApiMeetingTopicByMeetingId(meetingId);

        String userNames = org.springframework.util.StringUtils.isEmpty(userService.getTuserName(meetingId)) ? "" : userService.getTuserName(meetingId);

        User writer = userService.getById(currentUserId);
        if (writer == null) {
            writer = new User();
        }

        Role roleByCode = roleService.getRoleByCode(ConstKit.CHAIRPERSON);
        User user = userService.getEmcee(meetingId, roleByCode.getPkid());
        if (user != null) {
            params.put("Emcee", user.getUserName());
        } else {
            params.put("Emcee", "");
        }
        params.put("MeetingName", IUtils.symbolConvert(meeting.getMeetingName()));
        params.put("MeetingTime", org.springframework.util.StringUtils.isEmpty(meeting.getOpenTime()) ? "" : meeting.getOpenTime());
        params.put("RoomName", IUtils.symbolConvert(org.springframework.util.StringUtils.isEmpty(meeting.getRoomNames()) ? "" : meeting.getRoomNames()));
        params.put("Introduction", IUtils.symbolConvert(org.springframework.util.StringUtils.isEmpty(meeting.getIntroduction()) ? "" : meeting.getIntroduction()));
        // 大屏欢迎词，用于预开始会议大屏显示的内容
        params.put("BigScreenWelcome", IUtils.symbolConvert(org.springframework.util.StringUtils.isEmpty(meetingDetail.getBigScreenWelcome()) ? "" : meetingDetail.getBigScreenWelcome()));
        params.put("TopicUsers", IUtils.symbolConvert(userNames));
        params.put("Writer", IUtils.symbolConvert(org.springframework.util.StringUtils.isEmpty(writer.getUserName()) ? "" : writer.getUserName()));
        // 转译特殊字符
        topics.forEach(topic -> {
                    topic.setTitle(IUtils.symbolConvert(topic.getTitle()));
                }
        );


        params.put("TopicTitle", org.springframework.util.StringUtils.isEmpty(topics) ? "" : topics);
        params.put("MeetingDate", new Date());
        params.put("paragraphJsons", voiceParagraphService.findVoiceParagraphExportStructure(meetingId));

        File dir = new File(uploadRoot + filePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try (FileOutputStream fileOutputStream = new FileOutputStream(uploadRoot + filePath + fileName);
             ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {

            TemplateUtils.exportFreemarkerTemplate(ConstKit.SUMMARY_NAME, byteArrayOutputStream, params);
            byteArrayOutputStream.writeTo(fileOutputStream);
        }
        if (minioEnabled) {
            fileUtils.saveFile(new FileInputStream(uploadRoot + filePath + fileName), uploadRoot + filePath + fileName);
        }

        return fileName;
    }

    @Override
    public String exportMeetingBulletin(String meetingId, String directoryAbsolutePathPath) throws IOException, OtherException {

        //获取会议
        Meeting meeting = getById(meetingId);

        Date nowDate = new Date();

        //需要导出的发言记录
        JSONArray voiceParagraphs = voiceParagraphService.findVoiceParagraphExportStructure(meetingId);

        for (int i = 0; i < voiceParagraphs.size(); i++) {

            JSONObject voiceParagraph = voiceParagraphs.getJSONObject(i);

            JSONArray speaks = voiceParagraph.getJSONArray("speaks");

            if (minioEnabled) {
                fileUtils.downMinioFile(directoryAbsolutePathPath + "/" + voiceParagraph.getString("topicTitle") + ConstKit.BULLETIN_NAME_SUFFIX);
            }
            //创建当前议题的简报文件
            File topicBulletinFile = new File(directoryAbsolutePathPath + "/" + voiceParagraph.getString("topicTitle") + ConstKit.BULLETIN_NAME_SUFFIX);

            File dir = new File(directoryAbsolutePathPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            try (FileOutputStream fileOutputStream = new FileOutputStream(topicBulletinFile);
                 ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {

                Map<String, Object> params = new HashMap<>();
                params.put("meetingName", meeting.getMeetingName());
                params.put("nowDate", nowDate);
                params.put("speaks", speaks);
                TemplateUtils.exportFreemarkerTemplate(ConstKit.BULLETIN_NAME, byteArrayOutputStream, params);
                byteArrayOutputStream.writeTo(fileOutputStream);
            }
            if (minioEnabled) {
                try {
                    if (topicBulletinFile.isFile() && topicBulletinFile.exists()) {
                        topicBulletinFile.delete();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        }


        return null;
    }

    @Override
    public void exportMeeting(String meetingId, String uploadRoot, String filePath, VoiceExportType type, HttpServletResponse response) {
//        获取会议
        Meeting meeting = getById(meetingId);
//        需要导出的发言记录
        JSONArray voiceParagraphs = voiceParagraphService.findVoiceParagraphExportStructure(meetingId);

//        创建临时文件夹
        String rootDirName = uploadRoot + filePath + UUIDUtils.getUUID();
        File rootDir = new File(rootDirName);
        rootDir.mkdirs();
//        创建会议文件夹
        String meetingDirName = rootDirName + "/" + meeting.getMeetingName();
        File meetingDir = new File(meetingDirName);
        meetingDir.mkdirs();

        for (Object voiceParagraph : voiceParagraphs) {
            JSONObject voiceParagraphJson = (JSONObject) voiceParagraph;
//            创建议题文件夹
            String topicDirName = meetingDirName + "/" + voiceParagraphJson.get("topicTitle");
            File topicDir = new File(topicDirName);
            topicDir.mkdirs();

//            获取speak内容
            Object speaksOBJ = voiceParagraphJson.get("speaks");
            JSONArray speaksArr = (JSONArray) speaksOBJ;
            for (Object speak : speaksArr) {
                JSONObject speakJson = (JSONObject) speak;
//                获取源文件
                String path = (String) speakJson.get(type.getValue());
                if (StringUtils.isBlank(path)) {
                    continue;
                }
                String sourcePath = uploadRoot + path;

                String nickname = (String) speakJson.get("nickname");
                String datetime = (String) speakJson.get("dateFile");
//                创建人员文件夹
                String userDirName = topicDirName + "/" + nickname;
                File userDir = new File(userDirName);
                if (!userDir.exists()) userDir.mkdirs();

//                创建目标文件
                String destPath = userDirName + "/" + nickname + "-" + datetime + type.getSuffix();

//                复制文件
                fileUtils.copyFile8(sourcePath, destPath);
            }
        }
//        文件夹打包
        String outPath = meetingDirName + ".zip";
        ZipUtils.zip(meetingDirName, outPath);

        //得到要下载的文件
        File file = new File(outPath);

        //如果文件不存在
        if (!file.exists()) {
            return;
        }

        InputStream inputStream = null;
        OutputStream outputStream = null;
        //创建缓冲区
        byte[] b = new byte[1024];
        int len = 0;
        try {
            //读取要下载的文件，保存到文件输入流
            inputStream = new FileInputStream(file);
            outputStream = response.getOutputStream();
            response.setContentType("application/force-download");
            String filename = file.getName();
            //设置响应头，控制浏览器下载该文件
            response.addHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(filename, "UTF-8"));
            response.setContentLength((int) file.length());
            //循环将输入流中的内容读取到缓冲区当中
            while ((len = inputStream.read(b)) != -1) {
                //输出缓冲区的内容到浏览器，实现文件下载
                outputStream.write(b, 0, len);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

//                    删除文件
            fileUtils.deleteFoldersAndFiles(rootDir);
        }
    }

    @Override
    public List<Meeting> findMeetingListByMeetingIds(List<String> meetingIds) {
        return meetingMapper.findMeetingListByMeetingIds(meetingIds);
    }


    @Override
    public List<Meeting> findExternalMeeting(String roomNo, String guid, String meetingName) {
        return meetingMapper.findExternalMeeting(roomNo, guid, meetingName);
    }


    @Override
    public Meeting createExternalMeetingInfo(MeetingCopyDTO meetingCopyDto, String cutImgPath, String imgSavePath, User creator, JSONArray meetingTopicList, String uploadRoot, List<String> checkPwdExtensionList, Integer encodeFileType) throws OtherException {

        String mainRoomNo = meetingCopyDto.getMainRoomNo();

        //创建会议
        Meeting newMeeting = this.copyMeetingInfo(meetingCopyDto, uploadRoot + FilePathEnum.cut_img_path.getValue(), uploadRoot + FilePathEnum.layout_template_path.getValue(), creator);

        //完善会议
        this.completeMeeting(newMeeting.getPkid(), creator.getPkid());

        //新会议ID
        String meetingId = newMeeting.getPkid();

        List<SlicingRequest.SlicingFile> slicingFileDTOList = new ArrayList<>();

        for (int i = 0; i < meetingTopicList.size(); i++) {

            JSONObject meetingTopicJson = (JSONObject) meetingTopicList.get(i);

            meetingTopicJson.put("meetingGuid", newMeeting.getExternalKey());

            //保存新的议题
            MeetingTopic meetingTopic = meetingTopicService.createExternalMeetingTopic(meetingTopicJson, creator);


            JSONArray topicUserList = meetingTopicJson.getJSONArray("userList");

            if (topicUserList != null && topicUserList.size() != 0) {

                for (int j = 0; j < topicUserList.size(); j++) {
                    JSONObject topicUserInfo = topicUserList.getJSONObject(j);
                    topicUserInfo.put("meetingId", newMeeting.getPkid());
                    topicUserInfo.put("topicId", meetingTopic.getPkid());
                    topicUserInfo.put("roomNo", mainRoomNo);
                    topicUserService.createExternalTopicUser(topicUserInfo);
                }
            }

            JSONObject fileList = meetingTopicJson.getJSONObject("fileList");

            if (fileList != null && fileList.size() != 0) {
                //文件id-占位，无实际用途
                String datumID = fileList.getString("fileGuid");
                //文件内容
                String datumMemo = fileList.getString("datumMemo");
                //查看文件人员-占位，无实际用途
                String userIds = fileList.getString("userIds");
                //文件列表数据
                JSONArray fileInfoList = fileList.getJSONArray("fileInfoList");
                //文件基础数据
                MeetingDatum meetingDatum = new MeetingDatum();

                meetingDatum.setMeetingId(newMeeting.getPkid());

                meetingDatum.setTopicId(meetingTopic.getPkid());
                Integer fileSort = meetingDatumService.findMeetingDatumMaxSort(meetingTopic.getPkid());
                meetingDatum.setSort(fileSort);


                //上传资料
                List<DatumUploadFileDTO> uploadFileInfoList = datumUploadService.uploadFileInfoList(fileInfoList, meetingDatum.getMeetingId(), uploadRoot, FilePathEnum.cut_img_path.getValue(), checkPwdExtensionList);

                //上传文件并返回需要切图的文件列表
                //封装文件控制信息
                DatumSaveControlInfoDTO datumSaveControlInfo = new DatumSaveControlInfoDTO();
                datumSaveControlInfo.setMeetingId(meetingDatum.getMeetingId());
                datumSaveControlInfo.setMeetingTopicId(meetingDatum.getTopicId());
                datumSaveControlInfo.setMeetingDatumId(meetingDatum.getDatumId());
                datumSaveControlInfo.setIsEditRemoveFile(false);
                datumSaveControlInfo.setModifyUserIds(userIds);
                datumSaveControlInfo.setDatumMemo(datumMemo);
                datumSaveControlInfo.setAccessLimit(meetingDatum.getAccessLimit());
                datumSaveControlInfo.setDatumId(datumID);
                datumSaveControlInfo.setEncryptLevel(meetingDatum.getEncryptLevel());
                datumSaveControlInfo.setHasRedHeaderFile(meetingDatum.getHasRedHeaderFile());
                datumSaveControlInfo.setClientNotDownLoad(meetingDatum.getClientNotDownLoad());
                List<MeetingDatum> meetingDatumList = meetingDatumService.saveMeetingDatumList(datumSaveControlInfo, uploadFileInfoList, creator.getPkid());

                // 过滤出需要切图的文件
                List<MeetingDatum> needSlicingMeetingDatumList = meetingDatumList.parallelStream().filter(item -> FileProcessStatusEnum.croping.getValue().equals(item.getProcessStatus())).collect(Collectors.toList());
                //转为切图所需信息
                slicingFileDTOList.addAll(meetingDatumService.getToSlicingFileInfo(needSlicingMeetingDatumList));

            }


        }

        //切图程序所需要的参数
        SlicingRequest slicingRequest = new SlicingRequest();
        //文件上传地址根路径
        slicingRequest.setUploadRootPath(uploadRoot);
        //切图文件夹路径
        slicingRequest.setSlicingFolderPath(FilePathEnum.cut_img_path.getValue());
        //上传的文件集合
        slicingRequest.setSlicingFileList(slicingFileDTOList);

        //判断是否有需要切图的程序
        if (CollectionUtil.isNotEmpty(slicingFileDTOList)) {
            //加入切图线程池开始切图
            slicingThreadPool.submit(() -> {
                //调用切图程序
                HttpUtil.post(slicingServiceUrl.concat(ConstKit.SLICING_URL), JSONObject.toJSONString(slicingRequest));
            });
        }


        return newMeeting;
    }

    @Override
    public ResultBean findMeetingUserMoreInfoByTopicuserId(String topicuserId, String meetingdatumId, String time) {
        Map<String, Object> map = new HashMap<>();
        //转换日期信息
        if (StringUtils.isNotEmpty(time)) {
            try {
                //日期格式转换
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
                Date date = sdf.parse(time);
                time = sdf2.format(date);
            } catch (Exception e) {

            }
            map.put("time", time);
        }
        //查询用户信息
        if (topicuserId != null) {
            TopicUser tu = topicUserService.getById(topicuserId);
            if (tu != null) {
                map.put("topicUser", tu);
                map.put("user", userService.getById(tu.getUserId()));
                map.put("meeting", getById(tu.getMeetingId()));
            }
        }
        //查询文件信息
        if (meetingdatumId != null) {
            MeetingDatum md = meetingDatumService.getById(meetingdatumId);
            if (md != null) {
                map.put("meetingdatum", md);
                map.put("datum", datumMapper.findJoinDatumInfoById(md.getDatumId()));
            }
        }
        return new ResultBean(map);
    }

    @Override
    public IPage<Meeting> findAttendMeetingPage(Map<String, Object> params, Integer pageNo, Integer pageSize) {

        IPage<Meeting> page = new Page<>(1, -1);
        //分页参数存在时开启分页
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        // 条件查询会议集合数据
        IPage<Meeting> meetingListByParams = meetingMapper.findAttendMeetingListByParamsNew(page, params);
        Set<String> meetingIds = meetingListByParams.getRecords().stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        List<String> originatorUserIds = meetingListByParams.getRecords().parallelStream().map(Meeting::getOriginator).collect(Collectors.toList());
        Map<String, User> originatorUserIdToUserMap = userService.findUserListByUserIds(originatorUserIds).parallelStream().collect(Collectors.toMap(BaseEntity::getPkid, u -> u, (u1, u2) -> u1));

        //每场会议的参会用户id
        Map<String, Set<String>> meetingAttendUserIdsMap = new HashMap<>();
        if (meetingIds.size() > 0) {
            meetingAttendUserIdsMap = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                            .in(TopicUser::getMeetingId, meetingIds))
                    .stream().collect(Collectors.groupingBy(TopicUser::getMeetingId, Collectors.mapping(TopicUser::getUserId, Collectors.toSet())));
        }

        // 循环查询的会议集合
        for (Meeting meeting : meetingListByParams.getRecords()) {
            // 获取会议下的参会人员总数
            meeting.setMeetingNum(Optional.ofNullable(meetingAttendUserIdsMap.get(meeting.getPkid())).map(Set::size).orElse(0));
            // 格式化会议名称放入会议名称
            meeting.setMeetingName(FormatUtils.formatMeetingName(meeting.getMeetingName()));
            // 判断是否有发起人
            if (null != meeting.getOriginator()) {
                // 查询发起人员数据
                User user = originatorUserIdToUserMap.get(meeting.getOriginator());
                // 发起人员不等于空
                if (user != null) {
                    // 设置发起人员名称
                    meeting.setOriginatorName(user.getUserName() == null ? user.getNickname() : user.getUserName());
                }
            }

        }

        // 返回数据
        return meetingListByParams;
    }


    @Override
    public Meeting getMeetingContainDetail(String meetingId) {

        Meeting meeting = super.getById(meetingId);

        if (meeting == null) {
            return null;
        }

        meeting.setMeetingDetail(meetingDetailService.findByMeetingId(meeting.getPkid()));
        return meeting;
    }

    @Override
    public void updateMeetingAndDetail(Meeting meeting, MeetingDetail meetingDetail) {

        super.updateById(meeting);
        meetingDetailService.saveMeetingDetail(meeting.getPkid(), meetingDetail);
    }

    @Override
    public void insertMeetingAndDetail(Meeting meeting, MeetingDetail meetingDetail) {
        super.updateById(meeting);
        meetingDetailService.saveMeetingDetail(meeting.getPkid(), meetingDetail);
    }

    @Override
    public List<Meeting> findMeetingListByIds(List<String> meetingIds) {

        if (CollUtil.isEmpty(meetingIds)) {
            return new ArrayList<>();
        }

        return meetingMapper.findMeetingListByIds(meetingIds);
    }

    @Override
    public List<Meeting> findMeetingListByRoomNosAndMeetingStatus(List<String> roomNos, List<Integer> statuses) {
        return meetingMapper.findMeetingListByRoomNosAndMeetingStatus(roomNos, statuses);
    }

    @Override
    public void updateMeetingStatusByIds(List<String> meetingIds, MeetingStatus status) {
        if (CollUtil.isEmpty(meetingIds)) {
            return;
        }
        meetingMapper.updateMeetingStatusByIds(meetingIds, status);
    }

    @Override
    public Meeting saveManageMeeting(MeetingContainDetailDTO params) {


        //会议名称不能为空
        if (StringUtils.isEmpty(params.getMeetingName())) {
            throw new OtherException("会议名称不能为空");
        }
        if (StringUtils.isBlank(params.getRoomNo())) {
            throw new OtherException("会议室编号不能为空");
        }


        Meeting meeting = new Meeting();

        //参数中会议id有效，表示修改会议
        if (BaseEntity.validPrimaryKey(params.getPkid())) {
            meeting = super.getById(params.getPkid());
            if (meeting == null) {
                throw new OtherException("修改失败，未获取到会议信息");
            }
        }

        //添加会议
        if (BaseEntity.invalidPrimaryKey(params.getPkid())) {

            MeetingDetail newMeetingDetail = new MeetingDetail();

            meeting.setStatus(MeetingStatus.notStarted.getValue());
            //默认普通会议
            meeting.setType(ConstKit.DEFAULT_TYPE_ONE);
            meeting.setStatus(params.getStatus());

            meeting.setMeetingName(params.getMeetingName());
            meeting.setOpenTime(params.getOpenTime());
            meeting.setCloseTime(params.getCloseTime());
            meeting.setSort(params.getSort());
            meeting.setMeetingSchedule(params.getMeetingSchedule());
            meeting.setIntroduction(params.getIntroduction());
            // 参会人员，手动输入的人员数据
            meeting.setParticipants(params.getParticipants());
            meeting.setStatus(params.getStatus());
            meeting.setEncryptLevel(params.getEncryptLevel());
            meeting.setMeetingPassword(params.getMeetingPassword());

            if (params.equals(MeetingStatus.progress.getValue())) {
                meeting.setRealOpenTime(new DateTime());
            }
            if (params.equals(MeetingStatus.ended.getValue())) {
                meeting.setRealCloseTime(new DateTime());
            }

            // 大屏欢迎词，用于预开始会议大屏显示的内容
            newMeetingDetail.setBigScreenWelcome(params.getBigScreenWelcome());
            newMeetingDetail.setPublicNodeIds(params.getPublicNodeIds());
            newMeetingDetail.setProjectionScreenCode(params.getProjectionScreenCode());

            this.insertMeetingAndDetail(meeting, newMeetingDetail);
        }
        //修改会议
        else {

            // 获取之前的会议状态
            Integer oldMeetingStatus = meeting.getStatus();
            Integer newMeetingStatus = params.getStatus();

            MeetingDetail oldMeetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(params.getPkid())).orElseGet(MeetingDetail::new);
            meeting.setMeetingName(params.getMeetingName());
            meeting.setOpenTime(params.getOpenTime());
            meeting.setCloseTime(params.getCloseTime());
            meeting.setSort(params.getSort());
            meeting.setMeetingSchedule(params.getMeetingSchedule());
            meeting.setIntroduction(params.getIntroduction());
            // 参会人员，手动输入的人员数据
            meeting.setParticipants(params.getParticipants());
            meeting.setStatus(params.getStatus());
            meeting.setEncryptLevel(params.getEncryptLevel());
            meeting.setMeetingPassword(params.getMeetingPassword());


            if (meeting.getStatus().equals(MeetingStatus.progress.getValue())) {
                meeting.setRealOpenTime(new DateTime());
            }
            if (meeting.getStatus().equals(MeetingStatus.ended.getValue())) {
                meeting.setRealCloseTime(new DateTime());
            }

            if (!newMeetingStatus.equals(oldMeetingStatus) && MeetingStatus.SHZ.getValue().equals(newMeetingStatus)) {
                throw new OtherException("会议状态不能修改为待审核状态");
            }

            // 判断修改的会议状态与之前的不相等并且修改的状态为进行中
            if (!newMeetingStatus.equals(oldMeetingStatus) && MeetingStatus.progress.getValue().equals(params.getStatus())) {
                // 是则 会议开始后该会议室参会人员签到状态重置
                topicUserService.resetSignStatus(params.getPkid());
                // 会议开始后把当前会议中人员之前的签到图片删除
                String meetingSignPath = uploadRoot + FilePathEnum.user_sign_path.getValue() + "/" + params.getPkid();
                // 读取文件签到路径
                File file = new File(meetingSignPath);
                // 删除文件夹与文件夹中的文件  先根遍历序递归删除文件夹
                fileUtils.deleteFoldersAndFiles(file);
            }

            // 大屏欢迎词，用于预开始会议大屏显示的内容
            oldMeetingDetail.setBigScreenWelcome(params.getBigScreenWelcome());
            oldMeetingDetail.setPublicNodeIds(params.getPublicNodeIds());
            //oldMeetingDetail.setIsFileEncry(params.getIsFileEncry());
            oldMeetingDetail.setProjectionScreenCode(params.getProjectionScreenCode());
            //oldMeetingDetail.setFileControlOpen(params.getFileControlOpen());

            try {
                this.setMeetingStatus(meeting, oldMeetingDetail, params.getRoomNo(), FilePathEnum.layout_template_path.getValue(), uploadRoot);
            } catch (IOException e) {
                throw new OtherException("保存会议出错", e);
            } catch (InterruptedException e) {
                throw new OtherException("保存会议出错", e);
            }
            // 上述操作对会议进行了更新，对于会议转变为进行中的会议  进行开启默认议题操作
            if (!params.getStatus().equals(oldMeetingStatus) && MeetingStatus.progress.getValue().equals(params.getStatus()) || MeetingStatus.prepare.getValue().equals(params.getStatus())) {
                // 查询该会议下的议题 按照 状态 -> sort -> pkId 排序
                List<MeetingTopic> secondMeetingTopics = this.meetingTopicService.getSortedMeetingTopicsByMeetingId(params.getPkid());
                // TODO 判断议题类型时默认议题状态 （数据库没有默认议题字段）
                // 判空
                if (secondMeetingTopics == null || secondMeetingTopics.size() < 1) {
                    return null;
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
                    // 获取要去开始的那个会议
                    MeetingTopic startTopic = secondMeetingTopics.get(0);
                    startTopic.setStatus(MeetingTopicStatus.progress.getValue());
                    this.meetingTopicService.updateById(startTopic);

                }
            }

            List<MeetingTopic> firstMeetingTopics = this.meetingTopicService.getSortedMeetingTopicsByMeetingId(params.getPkid());
            // 判空
            if (firstMeetingTopics == null || firstMeetingTopics.size() < 1) {
                return null;
            }

            MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(params.getPkid());
            // 会议室模式下
            if (MeetingUnitEnum.meeting.equals(meetingUnitConfig)) {
                // 只要会议状态不是进行中
                if (!params.getStatus().equals(MeetingStatus.progress.getValue())) {
                    // 所有议题状态重置为正常
                    firstMeetingTopics.forEach(thisMeetingTopic -> {
                        if (!MeetingTopicStatus.regular.getValue().equals(thisMeetingTopic.getStatus())) {
                            thisMeetingTopic.setStatus(MeetingTopicStatus.regular.getValue());
                            this.meetingTopicService.updateById(thisMeetingTopic);
                        }
                    });
                }
            } else {
                // 议题模式下修改议题状态
                if (params.getStatus().equals(MeetingStatus.notStarted.getValue())) {
                    // 会议状态未开始，所有议题状态也改成未开始
                    firstMeetingTopics.forEach(thisMeetingTopic -> {
                        if (!MeetingTopicStatus.normal.getValue().equals(thisMeetingTopic.getStatus())) {
                            thisMeetingTopic.setStatus(MeetingTopicStatus.normal.getValue());
                            this.meetingTopicService.updateById(thisMeetingTopic);
                        }
                    });
                } else if (params.getStatus().equals(MeetingStatus.ended.getValue())) {
                    // 会议状态未开始，所有议题状态也改成未开始
                    firstMeetingTopics.forEach(thisMeetingTopic -> {
                        if (!MeetingTopicStatus.over.getValue().equals(thisMeetingTopic.getStatus())) {
                            thisMeetingTopic.setStatus(MeetingTopicStatus.over.getValue());
                            this.meetingTopicService.updateById(thisMeetingTopic);
                        }
                    });
                } else if (params.getStatus().equals(MeetingStatus.progress.getValue())) {
                    // 会议状态进行中
                    firstMeetingTopics.forEach(thisMeetingTopic -> {
                        // 第一个议题状态为进行中
                        if (firstMeetingTopics.get(0).equals(thisMeetingTopic)) {
                            thisMeetingTopic.setStatus(MeetingTopicStatus.progress.getValue());
                        } else if (!MeetingTopicStatus.progress.getValue().equals(thisMeetingTopic.getStatus())) {
                            thisMeetingTopic.setStatus(MeetingTopicStatus.normal.getValue());
                        }
                        this.meetingTopicService.updateById(thisMeetingTopic);
                    });
                }
            }
            // 修改定时任务
            jobService.updateMeetingStaticJob(meeting);
        }


        //拓展字段-会议
        {
            //1获取输入的拓展属性及值
            List<ExtendFieldProperty.ExtendPropertyInfo> propertyValues = Optional.ofNullable(params.getExtendPropertyInfos()).orElseGet(ArrayList::new);
            //2保存议题拓展字段分组关联
            extendFieldGroupRelationService.saveMeetingExtendFieldGroupRelation(meeting);
            //3保存拓展属性及值
            extendFieldPropertyService.saveExtendFieldValue(meeting.getPkid(), propertyValues);
        }


        return meeting;
    }


    @Override
    public Meeting getScheduleMeeting(String dingScheduleId) {
        return meetingMapper.getScheduleMeeting(dingScheduleId);
    }

    @Override
    public synchronized Meeting saveMiniAppMeeting(MeetingSaveDto meetingSaveDto, String currentUserId, String cutImgPath, String layoutTemplatePath) {

        //转换日期格式
        Date startDateTime, endDateTime;
        try {
            startDateTime = DateUtil.parse(meetingSaveDto.getStartDate(), ConstKit.DEFAULT_DATE_FORMAT);
            endDateTime = DateUtil.parse(meetingSaveDto.getEndData(), ConstKit.DEFAULT_DATE_FORMAT);
        }
        //日期转换异常
        catch (Exception e) {
            throw new OtherException("日期转换异常，请检查参数", e);
        }


        Map<String, Object> params = new HashMap<>();
        params.put("roomNos", Collections.singletonList(meetingSaveDto.getMainRoomNo()));
        params.put("openDate", DateUtil.format(startDateTime, ConstKit.DEFAULT_DATE_FORMAT));
        params.put("closeDate", DateUtil.format(endDateTime, ConstKit.DEFAULT_DATE_FORMAT));
        params.put("statuses", Meeting.MEETING_OCCUPIED_STATUSES);
        params.put("type", MeetingTypeEnum.ORDINARY.getValue());
        List<Meeting> meetingList = this.findMeetingListByParams(params);
        meetingList.removeIf(e -> e.getPkid().equals(meetingSaveDto.getMeetingId()));
        if (!meetingList.isEmpty()) {
            throw new OtherException("该时间段已有会议存在");
        }

        Meeting meeting = new Meeting();


        //创建会议
        if (StringUtils.isEmpty(meetingSaveDto.getMeetingId())) {
            Boardroom boardroom = boardroomMapper.findBoardroomByRoomNo(meetingSaveDto.getMainRoomNo());

            //获取预约开关
            Boolean meetingAppointSwitch = MeetingAuditLimitEnum.OPEN.getCode().equals(boardroom.getCanAudit());

//            MeetingTemplate meetingTemplateParam = new MeetingTemplate();
//            meetingTemplateParam.setTenantId(boardroom.getTenantId());
//            meetingTemplateParam.setIsDefault(true);
//            MeetingTemplate defaultMeetingTemplate = meetingTemplateService.queryListByWhere(meetingTemplateParam).stream().findFirst().orElse(null);
            MeetingTemplate defaultMeetingTemplate = meetingTemplateService.getOne(new LambdaQueryWrapperX<MeetingTemplate>()
                    .eq(MeetingTemplate::getTenantId, boardroom.getTenantId())
                    .eq(MeetingTemplate::getIsDefault, true));

            // 获取模板信息
            if (defaultMeetingTemplate == null) {
                throw new OtherException("请联系管理员设置默认会议模板");
            }

            //因为是基于模板创建会议所以要创建复制会议所需要的信息
            MeetingCopyDTO meetingCopyDto = new MeetingCopyDTO();
            MeetingDetailDTO meetingDetailDTO = new MeetingDetailDTO();
            meetingCopyDto.setMainRoomNo(meetingSaveDto.getMainRoomNo());
            meetingCopyDto.setMeetingName(meetingSaveDto.getMeetingName());
            // 会议安排
            meetingCopyDto.setMeetingSchedule(meetingSaveDto.getMeetingSchedule());
            meetingCopyDto.setOpenTime(startDateTime);
            meetingCopyDto.setCloseTime(endDateTime);
            meetingCopyDto.setIntroduction(meetingSaveDto.getIntroduction());
            // 大屏欢迎词，用于预开始会议大屏显示的内容
            meetingDetailDTO.setBigScreenWelcome(meetingSaveDto.getBigScreenWelcome());
            // 参会人员，手动输入的人员数据
            meetingCopyDto.setParticipants(meetingSaveDto.getParticipants());

            meetingCopyDto.setTemplateMeetingId(defaultMeetingTemplate.getRelMeetingId());
            meetingCopyDto.setOriginator(meetingSaveDto.getOriginatorId());
            // 添加会议提醒类型
            meetingCopyDto.setRemindType(meetingSaveDto.getRemindType());

            meetingCopyDto.setCreator(currentUserId);
            meetingCopyDto.setEncryptLevel(0);

            meetingCopyDto.setCheckUser(false);
            meetingCopyDto.setCheckTopic(true);
            meetingCopyDto.setCheckDatum(true);
            meetingCopyDto.setCheckVote(true);

            meetingDetailDTO.setDingBookId(meetingSaveDto.getDingScheduleId());

            User user = userService.getById(currentUserId);
            /**
             * ---------修改新版开始---------
             */
            //查询设备信息
//            PublicNode publicNode = new PublicNode();
//            publicNode.setDeleted(false);
//            List<PublicNode> publicNodes = publicNodeService.queryListByWhere(publicNode);
            List<PublicNode> publicNodes = publicNodeService.list(new LambdaQueryWrapperX<PublicNode>()
                    .eq(PublicNode::getDeleted, false));
            String ns = "";
            for (PublicNode pn : publicNodes) {
                ns += (pn.getPkid() + ",");
            }
            if (ns.length() > 0) {
                ns = ns.substring(0, ns.length() - 1);
            }
            meetingDetailDTO.setPublicNodeIds(ns);
            meetingCopyDto.setMeetingDetail(meetingDetailDTO);
            /**
             * ---------修改新版结束---------
             */
            Integer remindType = Optional.ofNullable(meetingSaveDto.getRemindTypes()).orElseGet(HashSet::new).stream().mapToInt(Integer::intValue).sum();
            meetingCopyDto.setRemindType(remindType);
            Set<String> depIds = meetingSaveDto.getAttendDepartmentIds();
            Set<String> userids = meetingSaveDto.getAttendUserIds();
            if (ObjectUtil.isNotNull(depIds)) {
                List<Department> departments = departmentService.list();
                Map<String, List<Department>> depMap = departments.stream().collect(Collectors.groupingBy(Department::getParentId));
                List<UserDepartmentRel> userDepartmentRels = userDepartmentRelService.list();
                Map<String, Set<String>> depUserMap = userDepartmentRels.stream().collect(Collectors.groupingBy(UserDepartmentRel::getDepartmentId, Collectors.mapping(x -> x.getUserId(), Collectors.toSet())));
                for (String depId : depIds) {
                    setUserIds(depId, userids, depMap, depUserMap);
                }
            }

            //创建会议预约信息
            meeting = this.copyMeetingInfo(meetingCopyDto, cutImgPath, layoutTemplatePath, user);
            //更新状态为未开始
            meeting.setStatus(MeetingStatus.notStarted.getValue());
            meeting.setRemindType(remindType);
            super.updateById(meeting);
            //添加会议参会人员
            topicUserService.saveUserAttendToMeeting(meeting.getPkid(), meetingSaveDto.getAttendUserIds());
            //创建与与会议室关联
            roomMeetingService.saveRoomMeeting(meeting.getPkid(), meetingCopyDto.getMainRoomNo(), null);
            //会议通知
            noticeService.saveSendNoticeInfo(meeting, currentUserId, NoticeType.meeting, MeetingRemindEvent.MEETING_START);
            //通知设备刷新
            jobService.addMeetingStaticJob(meeting);

        }
        //更新会议/重新发起
        else {

            meeting = this.updateMiniAppMeeting(meetingSaveDto, true);
        }

        return meeting;
    }

    @Override
    public Meeting updateMiniAppMeeting(MeetingSaveDto meetingSaveDto, boolean isSendRemind) throws OtherException {

        String meetingId = meetingSaveDto.getMeetingId();
        Meeting meeting = this.getById(meetingId);
        if (meeting == null) {
            throw new OtherException("未获取到会议信息");
        }

        //转换日期格式
        Date startDateTime, endDateTime;
        try {
            startDateTime = DateUtil.parse(meetingSaveDto.getStartDate(), ConstKit.DEFAULT_DATE_FORMAT);
            endDateTime = DateUtil.parse(meetingSaveDto.getEndData(), ConstKit.DEFAULT_DATE_FORMAT);
        }
        //日期转换异常
        catch (Exception e) {
            throw new OtherException("日期转换异常，请检查参数", e);
        }

        //是否更新会议时间标记
        boolean isUpdateDatetime = startDateTime.getTime() != meeting.getOpenTime().getTime() || endDateTime.getTime() != meeting.getCloseTime().getTime();

        //更新会议信息
        meeting.setMeetingName(meetingSaveDto.getMeetingName());
        meeting.setOpenTime(startDateTime);
        meeting.setCloseTime(endDateTime);
        meeting.setOriginator(meetingSaveDto.getOriginatorId());
        // 参会人员，手动输入的人员数据
        meeting.setParticipants(meetingSaveDto.getParticipants());
        meeting.setIntroduction(meetingSaveDto.getIntroduction());


        //更新会议通知方式
        Integer remindType = Optional.ofNullable(meetingSaveDto.getRemindTypes()).orElseGet(HashSet::new).stream().mapToInt(Integer::intValue).sum();
        meeting.setRemindType(remindType);

        //删除会议参会人员
        topicUserService.remove(new LambdaQueryWrapperX<TopicUser>()
                .eq(TopicUser::getMeetingId, meeting.getPkid()));


        Set<String> depIds = meetingSaveDto.getAttendDepartmentIds();
        Set<String> userids = meetingSaveDto.getAttendUserIds();
        if (ObjectUtil.isNotNull(depIds)) {
            List<Department> departments = departmentService.list();
            Map<String, List<Department>> depMap = departments.stream().collect(Collectors.groupingBy(Department::getParentId));
            List<UserDepartmentRel> userDepartmentRels = userDepartmentRelService.list();
            Map<String, Set<String>> depUserMap = userDepartmentRels.stream().collect(Collectors.groupingBy(UserDepartmentRel::getDepartmentId, Collectors.mapping(x -> x.getUserId(), Collectors.toSet())));
            for (String depId : depIds) {
                setUserIds(depId, userids, depMap, depUserMap);
            }
        }
        //添加会议参会人员
        topicUserService.saveUserAttendToMeeting(meeting.getPkid(), meetingSaveDto.getAttendUserIds());

        //创建与与会议室关联
        roomMeetingService.saveRoomMeeting(meeting.getPkid(), meetingSaveDto.getMainRoomNo(), null);

        // 会议下的会议室信息
        Boardroom boardroom = boardroomMapper.findBoardroomByRoomNo(meetingSaveDto.getMainRoomNo());

        User user = userService.getById(meetingSaveDto.getOriginatorId());

        //重新发起时需清空会议表相关审核数据（注：审核后无法编辑，所以编辑的时候，会议审核相关数据必须为空）
        meeting.setAuditInfo(null);
        //会议重新发起，请空会议实际开始时间实际结束时间
        if (ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(meetingSaveDto.getIsReissue())) {
            meeting.setRealOpenTime(null);
            meeting.setRealCloseTime(null);
        }

        // 获取会议室的是否开启预约开关
        Boolean meetingAppointSwitch = boardroom.getCanAudit().equals(MeetingAuditLimitEnum.OPEN.getCode());
        // 判断是否开启预约会议开关
        if (meetingAppointSwitch) {
            // 开启则设置会议状态更新为待审核
            meeting.setStatus(MeetingStatus.SHZ.getValue());
        } else {
            // 未开启则更新状态为未开始
            meeting.setStatus(MeetingStatus.notStarted.getValue());
        }
        //会议预约信息
        //MeetingAppoint meetingAppoint = new MeetingAppoint();
        //meetingAppoint.setMeetingId(clientMeetingSaveDto.getMeetingId());
//        meetingAppoint = meetingAppointService.queryOne(meetingAppoint);

        // 会议审核信息
        //MeetingAuditRecord meetingAuditRecord = new MeetingAuditRecord();
        // 设置修改的会议id
        //meetingAuditRecord.setMeetingId(clientMeetingSaveDto.getMeetingId());

        //判断当前会议是否审核(创建审核会议后，编辑、重新发起可修改会议室为无需预约审核或需要预约审核)
        if (meetingAppointSwitch) {
            //meetingAppointService.delete(meetingAppoint);

//            meetingAppoint.setBoardroomId(clientMeetingSaveDto.getRoomId());
//            meetingAppoint.setStatus(MeetingAppointStatus.auditing.getValue());
//            meetingAppoint.setUpdateTime(new Date());
//            meetingAppoint.setBoardroomId(clientMeetingSaveDto.getRoomId());
//            meetingAppoint.setDeleted(false);
//            meetingAppoint.setInitiatorUserId(clientMeetingSaveDto.getOriginatorId());
//            meetingAppoint.setAuditStatus(MeetingAuditStatus.wait.getValue()); // 审核中
//            meetingAppoint.setOpenTime(startDateTime);
//            meetingAppoint.setCloseTime(endDateTime);
//            meetingAppoint.setCreateTime(new Date());
//            if (user != null) {
//                meetingAppoint.setInitiatorName(user.getNickname());
//                meetingAppoint.setCreator(user.getPkid());
//            }
//            meetingAppoint.setBoardroomId(boardroom.getPkid());
            //meetingAppointService.save(meetingAppoint);

            //meeting.setMeetingAppoint(meetingAppoint);

                /*// 查询当前会议下审核的信息
                List<MeetingAuditRecord> meetingAuditRecords = meetingAuditRecordService.queryListByWhere(meetingAuditRecord);
                // 循环修改审核信息
                for (MeetingAuditRecord auditRecord : meetingAuditRecords) {
                    // 设置默认状态待审批
                    auditRecord.setStatus(MeetingAuditStatus.wait.getValue());
                    // 设置时间
                    auditRecord.setUpdateTime(new Date());
                    // 修改
                    meetingAuditRecordService.update(auditRecord);
                }*/
            //清空会议审核表全部数据，重新添加
            //meetingAuditRecordService.delete(meetingAuditRecord);
            //创建审批记录
            //List<User> superiorUsers = meetingAuditRecordMapper.findAuditUsers(meetingAppoint.getMeetingId(),null);
            // 筛选出人员id集合并去重
            //List<String> userIds = superiorUsers.stream().map(BaseEntity::getPkid).distinct().collect(Collectors.toList());
            // 根据人员id组装数据返回集合
            //List<MeetingAuditRecord> nextAuditRecords = userIds.stream().map(userId -> MeetingAuditRecord.generateMeetingAuditRecord(meetingId, userId, ConstKit.START_AUDIT_LEVEL, new Date())).collect(Collectors.toList());
            // 保存审核记录
            //meetingAuditRecordService.saveList(nextAuditRecords);

            //重新发起会议，会议审核通知
            if (ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(meetingSaveDto.getIsReissue())) {
                noticeService.saveSendNoticeInfo(meeting, user.getPkid(), NoticeType.waitAudit, MeetingRemindEvent.MEETING_AUDIT);
            }
        } else {
            //重新发起会议，会议开始通知
            if (ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(meetingSaveDto.getIsReissue())) {
                //会议通知
                noticeService.saveSendNoticeInfo(meeting, user.getPkid(), NoticeType.meeting, MeetingRemindEvent.MEETING_START);
            }

            //修改为普通会议
            //meetingAppointService.delete(meetingAppoint);
            //meetingAuditRecordService.delete(meetingAuditRecord);
        }
        //编辑会议发送会议变更通知
        if (!ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(meetingSaveDto.getIsReissue())) {
            //如果修改了会议时间则发送通知提醒
            if (isSendRemind && isUpdateDatetime) {

                //发送给参会人和审核人
                meeting.getNoticeReceiveUsers().addAll(topicUserService.findDistinctSimpleAttendUserInfoByMeetingId(meeting.getPkid()).stream().filter(topicUserLoop -> topicUserLoop.getUser() != null).map(TopicUser::getUser).collect(Collectors.toList()));
                //meeting.getNoticeReceiveUsers().addAll(meetingAuditRecordService.findAuditUsers(meeting.getPkid(), MeetingAuditStatus.wait.getValue()));

//                    MeetingAppoint finalMeetingAppoint = meetingAppoint;
                new Thread(() -> noticeService.sendMeetingRemind(meeting, MeetingRemindEvent.MEETING_CHANGE)).start();
                //通知设备刷新
                //webSocketService.sendWebscoketClient(MeetingOperationWarEnum.MANAGE, meeting.getRoomNo(), ReturnSocketTypeEnum.UPDATE_MEETING);
            }
        }

        //向导更新会议信息
        this.updateNavigationMeeting(meeting);

        return meeting;
    }

    @Override
    public void shadowSecrecyMeetingName(List<Meeting> meetingList) {
        //获取会议的保密配置
        List<String> meetingIds = meetingList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
        Map<String, ParamConfigBusiness> enableSecrecyMeetingMap = paramConfigBusinessService.findList(meetingIds, MeetingParamConfig.ENABLE_SECRECY_MEETING.name()).stream().collect(Collectors.toMap(ParamConfigBusiness::getBusinessId, item -> item, (item1, item2) -> item1));

        User contextUser = SystemContextHelper.getContextUser();
        for (Meeting meetingItem : meetingList) {
            if (contextUser != null) {

                if (contextUser.getPkid().equals(meetingItem.getCreator()) || contextUser.getPkid().equals(meetingItem.getOriginator())) {
                    continue;
                }

            }
            //保密会议隐藏会议名
            Boolean enableSecrecyMeeting = Optional.ofNullable(enableSecrecyMeetingMap.get(meetingItem.getPkid())).map(config -> BooleanUtil.toBoolean(config.getConfigValue())).orElse(false);
            if (enableSecrecyMeeting) {
                meetingItem.setMeetingName(SysConst.DEFAULT_MEEINTING_NAME);
            }
        }
    }

    @Override
    public List<Meeting> findProgressListByNodeIds(List<String> nodeIds) {
        if (CollUtil.isEmpty(nodeIds)) {
            return new ArrayList<>();
        }

        return meetingMapper.findProgressListByStatusAndNodeIds(Arrays.asList(MeetingStatus.progress.getValue(), MeetingStatus.prepare.getValue()), nodeIds);
    }

    @Override
    public boolean getBrowseQualifiedForUser(String meetingId, String userId) {

        User user = userService.getById(userId);

        //如果有简报员权限，则不验证创建人
        boolean containsBulletinRole = roleUserService.findUserToRolePermission(userId, ConstKit.BULLETIN_FLAG);
        if (containsBulletinRole) {
            return true;
        }

        // 判断当前人员是否是超级管理员
        if (UserType.superManager.getValue().equals(user.getUserType())) {
            // 当前用户人员id设置为空，查询所有的会议
            return true;
        }

        Meeting meeting = super.getById(meetingId);
        List<TopicUser> topicUserList = topicUserService.findTopicUserListByMeetingId(meeting.getPkid());
        //会议相关用户
        List<String> meetingRelationUserIds = new ArrayList<>();
        meetingRelationUserIds.add(meeting.getCreator());
        meetingRelationUserIds.add(meeting.getOriginator());
        meetingRelationUserIds.addAll(topicUserList.parallelStream().map(TopicUser::getUserId).collect(Collectors.toSet()));
        return meetingRelationUserIds.contains(user.getPkid());
    }


    @Override
    public Meeting createMeetingByZip(MultipartFile multipartFile, NavigationImportMeetingDTO params, List<String> checkPwdExtensionList) {

        User contextUser = userService.getById(SystemContextHelper.getContextUser().getPkid());
        Tenant contextTenant = SystemContextHelper.getContextTenant();

        if (multipartFile == null) {
            throw new OtherException("请选择需要导入的会议文件");
        }

        if (params == null) {
            throw new OtherException("请检查参数");
        }
        if (StrUtil.isBlank(params.getMainRoomNo())) {
            throw new OtherException("未获取到主会议室编号，请检查参数");
        }
        if (StrUtil.isBlank(params.getMeetingTemplateId())) {
            throw new OtherException("未获取到会议模板id，请检查参数");
        }
        if (params.getOpenDateTime() == null) {
            throw new OtherException("未获取到会议开始时间，请检查参数");
        }
        if (params.getCloseDateTime() == null) {
            throw new OtherException("未获取到会议结束时间，请检查参数");
        }

        //验证参数合法性
        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(params.getMainRoomNo());
        if (boardroom == null) {
            throw new OtherException("未获取到会议室信息，请检查参数");
        }
        MeetingTemplate meetingTemplate = meetingTemplateService.getById(params.getMeetingTemplateId());
        if (meetingTemplate == null) {
            throw new OtherException("未获取到会议模板信息，请检查参数");
        }
        boolean systemLevelSwitch = true;
        SystemParamConfig.MeetingLevelConfig meetingLevelConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.MEETING_LEVEL_CONFIG), SystemParamConfig.MeetingLevelConfig.class);
        TreeMap<Integer, String> meetingLevelConfigMap = MapUtil.sort(meetingLevelConfig.getLevelConfigOptinosList().stream().collect(Collectors.toMap(SystemParamConfig.MeetingLevelOptionConfig::getOptionValue, SystemParamConfig.MeetingLevelOptionConfig::getOptionName)));
        //最小等级
        SystemParamConfig.MeetingLevelOptionConfig minimumMeetingLevel = meetingLevelConfig.getLevelConfigOptinosList().stream().sorted((e1, e2) -> e2.getOptionValue().compareTo(e1.getOptionValue())).findFirst().orElse(null);

        //解析出的会议级别
        Integer analysisMeetingLevel = null;
        if (systemLevelSwitch) {
            ParamConfigSystem systemLevel = paramConfigSystemService.findOne(SystemParamConfig.SYSTEM_LEVEL.name());
            SystemParamConfig.SystemLevelConfig systemLevelConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.SYSTEM_LEVEL_CONFIG), SystemParamConfig.SystemLevelConfig.class);
            SystemParamConfig.SystemLevelOptionConfig systemLevelOptionConfig = systemLevelConfig.getLevelConfigOptinosList().stream().filter(e -> e.getOptionValue().toString().equals(systemLevel.getConfigValue())).findAny().orElse(null);
            SystemParamConfig.MeetingLevelOptionConfig meetingLevelOptionConfig = meetingLevelConfig.getLevelConfigOptinosList().stream().filter(e -> multipartFile.getOriginalFilename().contains(e.getOptionName())).findFirst().orElse(null);
            if (meetingLevelOptionConfig == null) {
                meetingLevelOptionConfig = meetingLevelConfig.getLevelConfigOptinosList().stream().filter(e -> e.getOptionValue().equals(params.getMeetingEncryptLevel())).findFirst().orElse(null);
            }

            if (meetingLevelOptionConfig == null) {
                throw new OtherException("请选择会议等级");
            }
            List<Integer> systemAllowMeetingLevel = Arrays.stream(systemLevelOptionConfig.getAllowMeetingValue().split(",")).map(Integer::valueOf).collect(Collectors.toList());


            List<Integer> meetingAllowUserLevel = Arrays.stream(meetingLevelOptionConfig.getAllowUserValue().split(",")).map(Integer::valueOf).collect(Collectors.toList());
            SystemParamConfig.MeetingLevelOptionConfig finalMeetingLevelOptionConfig = meetingLevelOptionConfig;
            analysisMeetingLevel = systemAllowMeetingLevel.stream().filter(e -> finalMeetingLevelOptionConfig.getOptionValue().equals(e)).findFirst().orElse(null);
            if (analysisMeetingLevel == null) {
                throw new OtherException("会议等级过高不允许导入");
            }
            if (!meetingAllowUserLevel.contains(contextUser.getEncryptLevel())) {
                throw new OtherException("会议等级过高不允许导入");
            }
        }

        Map<String, Integer> meetingLevelConfigInverseMap = MapUtil.inverse(meetingLevelConfigMap);


        String meetingPackageName = FileUtils.getFileName("zip");
        String meetingPackagePath = FilePathEnum.meeting_import_temp_path.getValue() + "/" + meetingPackageName;
        String meetingPackageAbsolutePath = uploadRoot + meetingPackagePath;
        //解压目录
        String meetingUnPackageFolderName = meetingPackageName.substring(0, meetingPackageName.lastIndexOf("."));
        String meetingUnPackageFolderPath = FilePathEnum.meeting_import_temp_path.getValue() + "/" + meetingUnPackageFolderName;
        String meetingUnPackageFolderAbsolutePath = uploadRoot + meetingUnPackageFolderPath;

        Meeting meeting;

        try (InputStream inputStream = multipartFile.getInputStream()) {
            FileUtil.writeFromStream(inputStream, meetingPackageAbsolutePath);
            //使用低级编码，有些zip不支持utf8
            ZipUtil.unzip(meetingPackageAbsolutePath, meetingUnPackageFolderAbsolutePath, Charset.forName("GBK"));

            //创建议题及资料
            File meetingUnPackageFolderFile = new File(meetingUnPackageFolderAbsolutePath);
            File[] topicList = meetingUnPackageFolderFile.listFiles();

            //验证会议资料目录深度
            Integer meetingDatumCatalogueMaxDepth = Integer.valueOf(paramConfigBusinessService.findValueOrEnumDefault(contextTenant.getPkid(), TenantParamConfig.MEETING_DATUM_CATALOGUE_MAX_DEPTH));
            //定义一个验证目录是否超出最大深度的方法
            Consumer3<File, AtomicInteger, Consumer3> validateMaxDepth = (e1, e2, e3) -> {
                if (e2.get() > meetingDatumCatalogueMaxDepth) {
                    throw new OtherException("超出最大目录深度：" + meetingDatumCatalogueMaxDepth);
                }
                e2.incrementAndGet();
                Optional.ofNullable(e1.listFiles()).ifPresent((temp) -> Arrays.stream(temp).forEach(e -> e3.accept(e, e2, e3)));
                e2.decrementAndGet();
            };

            //验证目录是否超出最大深度（从议题目录开始）
            Arrays.stream(topicList).parallel().forEach(e -> validateMaxDepth.accept(e, new AtomicInteger(0), validateMaxDepth));

            //创建会议
            String originalFilename = multipartFile.getOriginalFilename();
            String meetingName = originalFilename.substring(0, originalFilename.lastIndexOf("."));
            String meetingTemplateId = params.getMeetingTemplateId();
            MeetingCopyDTO meetingCopyDto = new MeetingCopyDTO();
            //优先使用指定的会议名称，若为空则使用压缩包的会议名
            meetingCopyDto.setMeetingName(Optional.ofNullable(params.getMeetingName()).filter(StrUtil::isNotBlank).orElse(meetingName));
            meetingCopyDto.setMainRoomNo(params.getMainRoomNo());
            meetingCopyDto.setEncryptLevel(analysisMeetingLevel == null ? params.getMeetingEncryptLevel() : analysisMeetingLevel);
            meetingCopyDto.setBranchRoomNos(meetingCopyDto.getBranchRoomNos());
            meetingCopyDto.setCreator(contextUser.getPkid());
            meetingCopyDto.setOpenTime(new Date(params.getOpenDateTime()));
            meetingCopyDto.setCloseTime(new Date(params.getCloseDateTime()));
            meetingCopyDto.setTemplateMeetingId(meetingTemplate.getRelMeetingId());
            meetingCopyDto.setOriginator(Optional.ofNullable(params.getMeetingOriginatorId()).filter(BaseEntity::validPrimaryKey).orElse(contextUser.getPkid()));
            meetingCopyDto.setCheckUser(true);
            meetingCopyDto.setCheckTopic(false);
            meetingCopyDto.setCheckDatum(false);
            meetingCopyDto.setCheckVote(true);
            meeting = this.copyMeetingInfo(meetingCopyDto, uploadRoot + FilePathEnum.cut_img_path.getValue(), uploadRoot + FilePathEnum.layout_template_path.getValue(), contextUser);

            //创建与与会议室关联
            roomMeetingService.saveRoomMeeting(meeting.getPkid(), params.getMainRoomNo(), null);


            //压缩包内总目录列表
            List<MeetingDatumCatalogue> meetingDatumCatalogueTotalList = new ArrayList<>();
            //压缩包内总资料列表
            List<MeetingDatum> meetingDatumTotalList = new ArrayList<>();

            IntStream.range(0, topicList.length).forEach(index -> {

                File topicFolder = topicList[index];

                //设置Fork/Join上下文对象信息
                SystemContextHelper.setContextUser(contextUser);
                SystemContextHelper.setContextTenant(contextTenant);
                MeetingTopicDTO meetingTopicDTO = new MeetingTopicDTO();
                meetingTopicDTO.setMeetingId(meeting.getPkid());
                meetingTopicDTO.setTitle(topicFolder.getName());
                meetingTopicDTO.setSort(index);
                MeetingTopic meetingTopic = meetingTopicService.mergeTopicAndTpvalue(null, meetingTopicDTO);

                //议题内总目录列表
                List<MeetingDatumCatalogue> meetingDatumCatalogueTopicTotalList = new ArrayList<>();
                //定义目录解析函数
                Consumer3<File, MeetingDatumCatalogue, Consumer3> consumer = (catalogueFolderFile, parentCatalogue, e3) -> {
                    //目录
                    if (catalogueFolderFile.isDirectory()) {
                        MeetingDatumCatalogue meetingDatumCatalogue = new MeetingDatumCatalogue();
                        meetingDatumCatalogue.setSelfPrimaryKey();
                        meetingDatumCatalogue.setTitle(catalogueFolderFile.getName());
                        meetingDatumCatalogue.setMeetingId(meeting.getPkid());
                        meetingDatumCatalogue.setTopicId(meetingTopic.getPkid());
                        meetingDatumCatalogue.setParentId(parentCatalogue.getPkid());
                        meetingDatumCatalogue.setPath(parentCatalogue.getPath() + "/" + parentCatalogue.getPkid());
                        meetingDatumCatalogue.setSort(Optional.ofNullable(parentCatalogue.getSort()).map(e -> ++e).orElse(1));
                        meetingDatumCatalogueTopicTotalList.add(meetingDatumCatalogue);
                        Optional.ofNullable(catalogueFolderFile.listFiles()).ifPresent((temp) -> Arrays.stream(temp).forEach(e -> e3.accept(e, meetingDatumCatalogue, e3)));
                        meetingDatumCatalogue.setSort(Optional.ofNullable(parentCatalogue.getSort()).map(e -> --e).orElse(1));

                    }
                    //文件
                    else {
                        List<File> childFileList = parentCatalogue.getChildFileList();
                        if (CollUtil.isEmpty(childFileList)) {
                            childFileList = new ArrayList<>();
                            parentCatalogue.setChildFileList(childFileList);
                        }
                        childFileList.add(catalogueFolderFile);
                    }
                };
                //议题资料目录
                for (int i = 1; i <= topicFolder.listFiles().length; i++) {
                    //从顶级目录开始
                    MeetingDatumCatalogue parentMeetingDatumCatalogue = new MeetingDatumCatalogue();
                    parentMeetingDatumCatalogue.setPkid(MeetingDatumCatalogue.LEVEL_PARENT_ID);
                    parentMeetingDatumCatalogue.setPath("");
                    parentMeetingDatumCatalogue.setSort(i);
                    consumer.accept(topicFolder.listFiles()[i - 1], parentMeetingDatumCatalogue, consumer);
                }
                //集中起来，等待批量保存
                meetingDatumCatalogueTotalList.addAll(meetingDatumCatalogueTopicTotalList);

                //封装文件控制信息
                DatumSaveControlInfoDTO datumSaveControlInfo = new DatumSaveControlInfoDTO();
                datumSaveControlInfo.setMeetingId(meeting.getPkid());
                datumSaveControlInfo.setMeetingTopicId(meetingTopic.getPkid());
                datumSaveControlInfo.setIsEditRemoveFile(false);

                Map<String, List<File>> topicFileMap = new HashMap<>();

                //获取议题下的文件
                topicFileMap.put(MeetingDatumCatalogue.LEVEL_PARENT_ID, Arrays.asList(topicFolder.listFiles()).stream().filter(File::isFile).collect(Collectors.toList()));
                //获取议题每个目录下的资料
                Map<String, List<File>> catalogueFileMap = meetingDatumCatalogueTopicTotalList.parallelStream().collect(Collectors.toMap(BaseEntity::getPkid, e -> Optional.ofNullable(e.getChildFileList()).orElse(Collections.EMPTY_LIST)));
                topicFileMap.putAll(catalogueFileMap);
                //上传文件
                topicFileMap.forEach((catalogueId, fileList) -> {
                    if (CollUtil.isEmpty(fileList)) {
                        return;
                    }

                    List<MultipartFile> multipartFileList = new ArrayList<>();
                    for (File file : fileList) {

                        //导入的资料级别不能大于会议的级别
                        SystemParamConfig.MeetingLevelOptionConfig datumLevelOptionConfig = meetingLevelConfig.getLevelConfigOptinosList().stream().filter(e -> file.getName().contains(e.getOptionName())).findFirst().orElse(minimumMeetingLevel);
                        if (systemLevelSwitch) {
                            if (datumLevelOptionConfig == null || datumLevelOptionConfig.getOptionValue() < meetingCopyDto.getEncryptLevel()) {
                                continue;
                            }
                        }

                        try (FileInputStream ins = new FileInputStream(file)) {
                            MultipartFile mockMultipartFile = new MockMultipartFile(file.getName(), file.getName(), ContentType.MULTIPART_FORM_DATA.getMimeType(), ins);
                            multipartFileList.add(mockMultipartFile);
                        } catch (Exception e) {
                            throw new OtherException("导入失败", e);
                        }
                    }

                    if (CollUtil.isNotEmpty(multipartFileList)) {
                        //上传资料
                        List<DatumUploadFileDTO> uploadFileInfoList = datumUploadService.findUploadFileInfoList(multipartFileList.toArray(multipartFileList.toArray(new MultipartFile[multipartFileList.size()])), meeting.getPkid(), uploadRoot, FilePathEnum.cut_img_path.getValue(), checkPwdExtensionList);
                        if (systemLevelSwitch) {
                            for (DatumUploadFileDTO datumUploadFileDTO : uploadFileInfoList) {
                                SystemParamConfig.MeetingLevelOptionConfig datumLevelOptionConfig = meetingLevelConfig.getLevelConfigOptinosList().stream().filter(e -> datumUploadFileDTO.getSourceName().contains(e.getOptionName())).findFirst().orElse(minimumMeetingLevel);
                                datumUploadFileDTO.setEncryptLevel(datumLevelOptionConfig.getOptionValue());
                            }
                            uploadFileInfoList.removeIf(e -> e.getEncryptLevel() == null || e.getEncryptLevel() < meetingCopyDto.getEncryptLevel());
                        } else {
                            uploadFileInfoList.forEach(e -> e.setEncryptLevel(null));
                        }
                        if (CollUtil.isNotEmpty(uploadFileInfoList)) {
                            //设置资料的目录id
                            datumSaveControlInfo.setCatalogueId(catalogueId);
                            //上传文件并返回文件列表
                            List<MeetingDatum> meetingDatumList = meetingDatumService.saveMeetingDatumList(datumSaveControlInfo, uploadFileInfoList, contextUser.getPkid());
                            meetingDatumTotalList.addAll(meetingDatumList);
                        }
                    }

                });
            });

            //批量保存所有目录
            meetingDatumCatalogueService.saveBatch(meetingDatumCatalogueTotalList);

            // 过滤出需要切图的文件
            List<MeetingDatum> needSlicingMeetingDatumList = meetingDatumTotalList.parallelStream().filter(item -> FileProcessStatusEnum.croping.getValue().equals(item.getProcessStatus())).collect(Collectors.toList());
            meetingDatumService.meetingDatumSlicing(needSlicingMeetingDatumList);
        } catch (Exception e) {
            throw new OtherException("导入失败", e);
        } finally {

            //删除临时文件
            FileUtil.del(meetingPackageAbsolutePath);
            FileUtil.del(meetingUnPackageFolderAbsolutePath);
        }


        return meeting;
    }

    @Override
    public Meeting getNavigationMeetingInfo(String meetingId, Boolean isCopy) {
        Meeting meetingInfo = super.getById(meetingId);
        if (meetingInfo == null) {
            MeetingTemplate meetingTemplate = meetingTemplateService.getOne(new LambdaQueryWrapperX<MeetingTemplate>()
                    .eq(MeetingTemplate::getIsDefault, true));
            meetingInfo = super.getById(meetingTemplate.getRelMeetingId());
        }
        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meetingInfo.getPkid())).orElseGet(MeetingDetail::new);
        if (meetingInfo != null) {
            Date opent = meetingInfo.getOpenTime();
            Date colest = meetingInfo.getCloseTime();

            if (isCopy || meetingInfo.getType().equals(ConstKit.DEFAULT_TYPE_TWO)) {
                opent = new Date();
                Calendar instance = Calendar.getInstance();
                instance.add(Calendar.HOUR, 2);
                colest = instance.getTime();
                meetingInfo.setPkid("");


                if (isCopy) {
                    meetingInfo.setMeetingName(meetingInfo.getMeetingName() + "-复制");
                }

                if (meetingInfo.getType().equals(ConstKit.DEFAULT_TYPE_TWO)) {
                    meetingInfo.setMeetingName("");
                }

            }


            meetingInfo.setOpenTime(opent);
            meetingInfo.setCloseTime(colest);
            meetingInfo.setEncryptLevel(FormatUtils.formatEncryptLevel(meetingInfo.getEncryptLevel()));
            meetingInfo.setMeetingDetail(meetingDetail);

            User originatorUser = Optional.ofNullable(userService.getById(meetingInfo.getOriginator())).orElseGet(User::new);

            //会议发起人id
            meetingInfo.setOriginator(originatorUser.getPkid());
            //会议发起人昵称
            meetingInfo.setOriginatorName(originatorUser.getNickname());

        }

        return meetingInfo;
    }

    /**
     * 1、如果是超级管理员，则有所有权限
     * 2、如果当前用户类型是管理员，且查询的会议类型是模板会议，则有权限操作所有会议
     * 3、如果当前用户类型不是管理员，则只有会议创建人或会议发起人才有权限操作会议
     * 4、如果当前用户是会议室管理员，则有权限操作会议室下的所有会议
     * 防止查询的会议id中有没权限操作的会议。
     *
     * @param meetingIds
     * @return
     */
    @Override
    public Boolean validateUserMeetingOperationPermission(Set<String> meetingIds) {
        // 如果不传会议ID直接返回false，不在此接口内做数据权限校验
        if (CollectionUtil.isEmpty(meetingIds)) {
            return false;
        }
        User user = SystemContextHelper.getContextUser();
        // 如果是超级管理员，则有所有权限
        if (UserType.superManager.getValue().equals(user.getUserType())) {
            return true;
        }
        // 获取所有会议数据
        List<Meeting> meetings = super.listByIds(meetingIds);
        // 当前用户类型是管理员,且查询的会议类型是模板会议，则代表有权限操作，否则代表无权限操作。防止查询的会议id中有没权限操作的会议。
        List<Meeting> tempMeetings = meetings.stream().filter(item -> MeetingTypeEnum.TEMPLATE.getValue().equals(item.getType())).collect(Collectors.toList());
        // 如果传入的会议是模板会议，则所有用户都有权限操作，因为就算是普通用户创建会议也会查询模板会议信息
        if (tempMeetings.size() == meetings.size()) {
            return true;
        }
        // 当前用户创建或发起的会议
        List<Meeting> userMeetings = meetings.stream().filter(item -> user.getPkid().equals(item.getCreator()) || user.getPkid().equals(item.getOriginator())).collect(Collectors.toList());
        // 如果要查询的会议数量和用户创建或发起的会议数量一致，则代表有权限操作，否则代表无权限操作。防止查询的会议id中有没权限操作的会议。
        if (userMeetings.size() == meetings.size()) {
            return true;
        }

        //获取会议相关的审批流程
        List<TblWorkflowRelation> tblWorkflowRelationList = tblWorkflowRelationService.lambdaQuery().eq(TblWorkflowRelation::getRelationType, WorkflowRelationTypeEnum.MEETING_ID.getValue()).in(TblWorkflowRelation::getRelationId, meetingIds).list();
        Set<String> meetingWorkflowIds = tblWorkflowRelationList.stream().map(TblWorkflowRelation::getWorkflowId).collect(Collectors.toSet());
        //获取用户对这些流程的审批信息
        List<TblWorkflowApproval> list = tblWorkflowApprovalService.lambdaQuery().in(TblWorkflowApproval::getWorkflowId, meetingWorkflowIds).like(TblWorkflowApproval::getApprovalUser, "%" + user.getPkid() + "%").list();
        Set<String> userApprovalWorkflowIds = list.stream().map(TblWorkflowApproval::getWorkflowId).collect(Collectors.toSet());
        //剔除用户未参与的流程
        tblWorkflowRelationList.removeIf(e -> !userApprovalWorkflowIds.contains(e.getWorkflowId()));
        //获取用户参与流程的会议id
        Set<String> userApprovalMeetingIds = tblWorkflowRelationList.stream().map(TblWorkflowRelation::getRelationId).collect(Collectors.toSet());
        //用户对传入的会议具有审批权限
        if (CollUtil.isEmpty(CollUtil.disjunction(meetingIds, userApprovalMeetingIds))) {
            return true;
        }

        // 如果有会议不是当前用户创建或发起的，且当前用户不是此会议室的管理员，返回false。
        List<Meeting> notUserMeetings = CollUtil.newArrayList(CollUtil.disjunction(meetings, userMeetings));
        // 获取这些会议的会议室信息
        List<String> notUserMeetingIds = notUserMeetings.stream().map(Meeting::getPkid).collect(Collectors.toList());
        // 查询非用户管理的会议室编号
        List<RoomMeeting> roomMeetings = roomMeetingService.list(new LambdaQueryWrapperX<RoomMeeting>().in(RoomMeeting::getMeetingId, notUserMeetingIds));
        // 如果没有关联的会议室，则代表无权限操作。
        if (CollUtil.isEmpty(roomMeetings)) {
            return false;
        }
        Set<String> roomNos = roomMeetings.stream().map(RoomMeeting::getRoomNo).collect(Collectors.toSet());
        // 将会议室和会议关联数据转换成map，key为meetingId，values为roomNo集合。
        Map<String, List<String>> roomMeetingMap = roomMeetings.stream()
                .collect(Collectors.groupingBy(
                        RoomMeeting::getMeetingId,  // 按 meetingId 分组
                        Collectors.mapping(RoomMeeting::getRoomNo, Collectors.toList()) // 获取对应的 roomNo 列表
                ));
        // 用户管理的会议室
        List<RoomUserRel> roomUserRels = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                .in(RoomUserRel::getRoomNo, roomNos)
                .eq(RoomUserRel::getUserId, user.getPkid()));
        Set<String> manageRoomNos = roomUserRels.stream().map(RoomUserRel::getRoomNo).collect(Collectors.toSet());
        // 过滤会议室和会议关联数据，只保留那些会议室和会议关联数据中存在用户管理的会议室。
        Map<String, List<String>> filteredMap = roomMeetingMap.entrySet().stream()
                .filter(entry -> {
                    // 使用 retainAll 计算交集
                    Set<String> intersection = new HashSet<>(entry.getValue());
                    intersection.retainAll(manageRoomNos);
                    // 判断是否有交集，有则返回true
                    return !intersection.isEmpty();
                })
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        // 如果过滤后的集合数量和原始集合数量一致，则代表有权限操作，否则代表无权限操作。防止查询的会议id中有没权限操作的会议。
        return filteredMap.size() == roomMeetingMap.size();
    }

    @Override
    public Boolean validateUserAttendMeetingPermission(Set<String> meetingIds) {
        // 如果不传会议ID直接返回false，不在此接口内做数据权限校验
        if (CollectionUtil.isEmpty(meetingIds)) {
            return false;
        }
        User user = SystemContextHelper.getContextUser();
        // 获取用户自己创建的会议和自己管理的会议
        List<Meeting> meetings = meetingMapper.getUserAttendMeetingList(meetingIds, user.getPkid());
        // 如果查询出来的会议数量和传入的会议数量一致，则返回true，如果不一致则代表有无权限操作的会议，返回false
        return meetingIds.size() == meetings.size();
    }


    @Override
    public MeetingDetailDTO getNavigationMeetingDetail(String meetingId) {

        Meeting meeting = this.getById(meetingId);

        if (meeting == null) {
            throw new OtherException("未获取到会议信息，请检查参数");
        }
        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);


        Set<String> userIds = new HashSet<>();
        userIds.add(meeting.getCreator());
        userIds.add(meeting.getOriginator());
        Map<String, User> userMap = userService.listByIds(userIds).stream().collect(Collectors.toMap(BaseEntity::getPkid, u -> u, (u1, u2) -> u1));

        //转为JSON（只返回需要的字段）
        JSONObject meetingJson = new JSONObject();
        MeetingDetailDTO detail = new MeetingDetailDTO();

        //基础的会议信息
        {
            //创建人
            User createUser = Optional.ofNullable(userMap.get(meeting.getCreator())).orElseGet(User::new);
            //发起人
            User originatorUser = Optional.ofNullable(userMap.get(meeting.getOriginator())).orElseGet(User::new);
            //会议室
            Boardroom boardroom = Optional.ofNullable(meeting.getBoardroom()).orElseGet(Boardroom::new);

            detail.setMeetingName(meeting.getMeetingName());
            detail.setRoomName(boardroom.getRoomName());
            detail.setOriginatorName(originatorUser.getNickname());
            detail.setCreateName(createUser.getNickname());
            detail.setOpenTime(meeting.getOpenTime());
            detail.setCloseTime(meeting.getCloseTime());
            detail.setCreateTime(meeting.getCreateTime());
            // 实际开始会议时间
            detail.setRealOpenTime(meeting.getRealOpenTime());
            // 实际结束会议时间
            detail.setRealCloseTime(meeting.getRealCloseTime());
            //
            detail.setIntroduction(meeting.getIntroduction());
            // 大屏欢迎词，用于预开始会议大屏显示的内容
            detail.setBigScreenWelcome(meetingDetail.getBigScreenWelcome());
            // 会议安排
            detail.setMeetingSchedule(meeting.getMeetingSchedule());
            detail.setMeetingPassword(meeting.getMeetingPassword());
            detail.setEncryptLevel(meeting.getEncryptLevel());
            ParamConfigBusiness paramConfigBusiness = paramConfigBusinessService.findOne(boardroom.getPkid(), ConstKit.PROJECTION_SCREEN);
            String projectionScreenCode = "";
            if (paramConfigBusiness != null && ConstKit.DEFAULT_BOOLEAN_TYPE_TRUE.equals(paramConfigBusiness.getConfigValue())) {
                projectionScreenCode = meetingDetail.getProjectionScreenCode();
            }

            detail.setProjectionScreenCode(projectionScreenCode);
            detail.setCreator(meeting.getCreator());
            detail.setOriginator(meeting.getOriginator());
        }


        return detail;
    }

    @Override
    public IPage<Meeting> getMyMeetingListPage(Map<String, Object> params, Integer pageNo, Integer pageSize) {

        IPage<Meeting> page = new Page<>(1, -1);
        //分页参数存在时开启分页
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        // 条件查询会议集合数据
        IPage<Meeting> meetingListByParams = meetingMapper.findMyMeetingListPageByParams(page, params);
        Set<String> meetingIds = meetingListByParams.getRecords().stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        List<String> originatorUserIds = meetingListByParams.getRecords().parallelStream().map(Meeting::getOriginator).collect(Collectors.toList());
        Map<String, User> originatorUserIdToUserMap = userService.findUserListByUserIds(originatorUserIds).parallelStream().collect(Collectors.toMap(BaseEntity::getPkid, u -> u, (u1, u2) -> u1));

        //每场会议的参会用户id
        Map<String, Set<String>> meetingAttendUserIdsMap = new HashMap<>();
        if (meetingIds.size() > 0) {
            meetingAttendUserIdsMap = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                            .in(TopicUser::getMeetingId, meetingIds))
                    .stream().collect(Collectors.groupingBy(TopicUser::getMeetingId, Collectors.mapping(TopicUser::getUserId, Collectors.toSet())));
        }

        // 循环查询的会议集合
        for (Meeting meeting : meetingListByParams.getRecords()) {
            // 获取会议下的参会人员总数
            meeting.setMeetingNum(Optional.ofNullable(meetingAttendUserIdsMap.get(meeting.getPkid())).map(Set::size).orElse(0));
            // 格式化会议名称放入会议名称
            meeting.setMeetingName(FormatUtils.formatMeetingName(meeting.getMeetingName()));
            // 判断是否有发起人
            if (null != meeting.getOriginator()) {
                // 查询发起人员数据
                User user = originatorUserIdToUserMap.get(meeting.getOriginator());
                // 发起人员不等于空
                if (user != null) {
                    // 设置发起人员名称
                    meeting.setOriginatorName(user.getUserName() == null ? user.getNickname() : user.getUserName());
                }
            }

        }

        // 返回数据
        return meetingListByParams;
    }

    @Override
    public void meetingPackage(String meetingId, String exportContent, User optUser) {

        long old = System.currentTimeMillis();
        //"1">签到  "2">投票  "3">文件 "4">会议记录 "5">会议语音 "6">会议批示 "7">会议简报 "8">电子白板 根据选择的导出内容而导出
        //是否导出签到
        boolean isSignIn = exportContent.contains("1");
        //是否导出投票
        boolean isVote = exportContent.contains("2");
        //是否导出文件
        boolean isFile = exportContent.contains("3");
        //是否导出会议记录
        boolean isMinutes = exportContent.contains("4");
//        是否导出语音
        boolean isVoice = exportContent.contains("5");
//        是否导出批示
        boolean isComment = exportContent.contains("6");
//        是否导出简报
        boolean isBulletin = exportContent.contains("7");
        // 是否导出电子白板
        boolean isWhiteboard = exportContent.contains("8");
        // 是否导出个人会议纪要
        boolean isSelfMinutes = exportContent.contains("9");

        boolean isAbstract = true;//exportContent.contains("10");

        String outPathRoot = uploadRoot + FilePathEnum.meeting_package.getValue();

        boolean browseQualifiedForUser = this.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
        if (!browseQualifiedForUser) {
            throw new OtherException("导出会议失败， 当前用户没有权限");

        }


        //获取会议
        Meeting curentMeeting = this.getById(meetingId);

        //获取会议文件加密配置
        MeetingParamConfig.DatumEncryptConfig datumEncryptConfig = JSONObject.parseObject(paramConfigBusinessService.findValueOrEnumDefault(meetingId, MeetingParamConfig.DATUM_ENCRYPT_CONFIG), MeetingParamConfig.DatumEncryptConfig.class);


        // 特殊字符转译
        curentMeeting.setMeetingName(IUtils.symbolConvert(curentMeeting.getMeetingName()).replaceAll("[\\\\\\\\/:*?\\\"<>|]", ""));

        if (curentMeeting == null) {
            throw new OtherException("导出会议失败， 未获取到指定会议");
        }

        //创建存放会议信息导出的临时目录
        String meetingOutPath = outPathRoot + "/" + curentMeeting.getPkid();

        //创建存放会议信息打包的临时文件目录

        String meetingPackageTempPath = outPathRoot + "/" + curentMeeting.getMeetingName() + ".zip";

        //zip输入流
        InputStream zipFileInputStream = null;

        try {


            //获取会议单位
            MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(curentMeeting.getPkid());
            boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);

            //是否导出签到
            if (isSignIn) {
                // 签到目录
                File signFile = new File(meetingOutPath + "/签到");
                // 创建文件夹
                signFile.mkdirs();

                // 根据会议室模式还是议题模式查询当前会议下议题人员签到列表数据
                List<MeetingTopic> meetingTopicList = meetingTopicService.findMeetingTopicSortByMeetingId(curentMeeting.getPkid());

                if (isMeetingUnit && CollUtil.isNotEmpty(meetingTopicList)) {
                    //议题模式只获取第一个议题
                    MeetingTopic firstMeetingTopic = meetingTopicList.stream().findFirst().orElse(null);
                    if (firstMeetingTopic != null) {
                        meetingTopicList = Collections.singletonList(firstMeetingTopic);
                    }
                }
                List<TopicUser> topicUserList = topicUserService.list(new LambdaQueryWrapperX<TopicUser>().in(TopicUser::getTopicId, meetingTopicList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet())));
                Map<String, List<TopicUser>> topicUserMap = topicUserList.stream().collect(Collectors.groupingBy(TopicUser::getTopicId));
                meetingTopicList.forEach(e -> e.setTopicUsers(Optional.ofNullable(topicUserMap.get(e.getPkid())).orElseGet(ArrayList::new)));
                Set<String> userIds = topicUserList.stream().map(TopicUser::getUserId).collect(Collectors.toSet());
                Map<String, User> userMap = userService.getMapByIds(userIds);
                topicUserList.parallelStream().forEach(e -> e.setUser(userMap.get(e.getUserId())));


                // 用户列表添加手写签到图片地址
                meetingTopicList.forEach(item -> {
                    // 循环议题人员信息集合
                    item.getTopicUsers().forEach(item1 -> {
                        if(item1.getUserSignStatus() == null || UserSignTypeEnum.SignIn.equals(item1.getUserSignStatus())){
                            return;
                        }
                        // 定义图片路径
                        String signImgPath = uploadRoot + FilePathEnum.user_sign_path.getValue() + "/" + meetingId + "/" + item1.getUserId() + ".png";
                        // 读取图片
                        File file = new File(signImgPath);
                        if (minioEnabled) {
                            fileUtils.downMinioFile(signImgPath);
                        }
                        // 如果图片存在
                        if (file.exists()) {
                            // 设置人员手写签到图片地址
                            item1.setSignImgPath(signImgPath);
                        }
                    });
                });

                //生成会议签到表
                try {
                    // 模板位置
                    TemplateUtils.exportAsposeSignTemplate(curentMeeting.getMeetingName(), signFile.getPath() + "/" + curentMeeting.getMeetingName() + ".doc", meetingTopicList, isMeetingUnit);
                } catch (Exception e) {

                    logger.error("导出会议时， 生成会议签到表失败", e);
                }
            }


            //是否导出投票
            if (isVote) {
                File voteFile = new File(meetingOutPath + "/投票");
                voteFile.mkdirs();

                //获取会议下全部投票和投票项信息
                List<Vote> voteList = voteService.findVotesByMeetingIds(Collections.singletonList(curentMeeting.getPkid()));
                for (Vote vote : voteList) {
                    String file = voteFile.getPath() + "/" + vote.getTitle() + ".xls";
                    try (FileOutputStream os = new FileOutputStream(new File(file));
                         ByteArrayOutputStream outputStream = voteService.exportExcel(vote)) {
                        outputStream.writeTo(os);
                        os.flush();
                    }
                }
            }


            //是否导出文件
            if (isFile) {
                File datumFile = new File(meetingOutPath + "/文件");
                datumFile.mkdirs();

                String datumSaveMethod = paramConfigBusinessService.findValueOrEnumDefault(meetingId, MeetingParamConfig.DATUM_SAVE_METHOD);

                //获取会议议题及资料信息
                List<MeetingTopic> meetingTopicList = meetingTopicService.lambdaQuery().eq(MeetingTopic::getMeetingId, meetingId).list();
                List<MeetingDatum> meetingDatumList = meetingDatumService.list(new LambdaQueryWrapperX<MeetingDatum>().eq(MeetingDatum::getMeetingId, meetingId));
                List<Datum> datumList = datumService.listByIds(meetingDatumList.stream().map(MeetingDatum::getDatumId).collect(Collectors.toSet()));
                Map<String, FileFormat> fileFormatMap = fileFormatService.getMapByIds(datumList.stream().map(Datum::getFileFormatId).collect(Collectors.toSet()));
                Map<String, Datum> datumMap = datumList.stream().collect(Collectors.toMap(BaseEntity::getPkid, datum -> datum, (d1, d2) -> d1));
                datumList.parallelStream().forEach(e -> e.setFileFormatInfo(fileFormatMap.get(e.getFileFormatId())));
                meetingDatumList.parallelStream().forEach(e -> e.setDatum(datumMap.get(e.getDatumId())));
                Map<String, List<MeetingDatum>> meetingTopicDatumMap = meetingDatumList.stream().collect(Collectors.groupingBy(MeetingDatum::getTopicId));
                meetingTopicList.parallelStream().forEach(e -> e.setMeetingDatums(Optional.ofNullable(meetingTopicDatumMap.get(e.getPkid())).orElseGet(ArrayList::new)));

                Set<String> meetingDatumIds = meetingTopicList.stream().filter(e -> CollUtil.isNotEmpty(e.getMeetingDatums())).flatMap(e -> e.getMeetingDatums().stream()).map(e -> e.getPkid()).collect(Collectors.toSet());
                //获取资料页
                Map<String, List<MeetingDatumPage>> datumPageMap = meetingDatumPageService.list(new LambdaQueryWrapperX<MeetingDatumPage>()
                                .in(MeetingDatumPage::getMeetingDatumId, meetingDatumIds))
                        .stream().collect(Collectors.groupingBy(MeetingDatumPage::getMeetingDatumId));
                //每页的批注数据
                Map<String, List<DatumCommentData>> datumPageCommentMap = datumCommentDataService.list(new LambdaQueryWrapperX<DatumCommentData>()
                                .in(DatumCommentData::getMeetingDatumId, meetingDatumIds))
                        .stream().collect(Collectors.groupingBy(DatumCommentData::getDatumPageId));

                //获取会议议题资料目录
                List<MeetingDatumCatalogue> meetingDatumCatalogueList = meetingDatumCatalogueService.list(new LambdaQueryWrapperX<MeetingDatumCatalogue>().eq(MeetingDatumCatalogue::getMeetingId, meetingId));
                Map<String, MeetingDatumCatalogue> meetingDatumCatalogueMap = meetingDatumCatalogueList.stream().collect(Collectors.toMap(BaseEntity::getPkid, e -> e));

                //会议资料创建人
                Set<String> meetingDatumCreateUserIds = meetingTopicList.parallelStream().filter(e -> CollUtil.isNotEmpty(e.getMeetingDatums())).flatMap(e -> e.getMeetingDatums().stream()).map(BaseEntity::getCreator).collect(Collectors.toSet());
                //会议资料批注人
                Set<String> allMeetingDatumCommentUserIds = datumPageCommentMap.values().stream().flatMap(Collection::stream).map(BaseEntity::getCreator).collect(Collectors.toSet());
                Map<String, User> userMap = userService.getMapByIds(Stream.of(meetingDatumCreateUserIds, allMeetingDatumCommentUserIds).flatMap(Collection::stream).collect(Collectors.toSet()));
                //复制会议资料到临时目录
                for (MeetingTopic meetingTopic : meetingTopicList) {
                    // 文件夹去除特殊字符
                    meetingTopic.setTitle(IUtils.removerSpecial(meetingTopic.getTitle()));

                    //创建议题目录
                    File topicFile = new File(datumFile.getPath() + "/" + meetingTopic.getTitle());

                    topicFile.mkdir();

                    List<MeetingDatum> meetingDatums = meetingTopic.getMeetingDatums();

                    if (CollectionUtil.isEmpty(meetingDatums)) {
                        continue;
                    }


                    for (MeetingDatum meetingDatum : meetingDatums) {

                        Datum datum = meetingDatum.getDatum();
                        Integer processResult = meetingDatum.getProcessResult();
                        String catalogueId = Optional.ofNullable(meetingDatum.getCatalogueId()).orElse(MeetingDatumCatalogue.LEVEL_PARENT_ID);
                        MeetingDatumCatalogue meetingDatumCatalogue = meetingDatumCatalogueMap.get(catalogueId);
                        //资料目录文件夹
                        String catalogueFolder = topicFile.getPath();
                        if (meetingDatumCatalogue != null) {
                            List<String> parentIds = Arrays.asList(meetingDatumCatalogue.getPath().split("/"));
                            List<String> parentTitles = parentIds.stream().map(meetingDatumCatalogueMap::get).filter(e -> e != null && StrUtil.isNotBlank(e.getTitle())).map(e -> "/".concat(e.getTitle())).collect(Collectors.toList());
                            parentTitles.add("/".concat(meetingDatumCatalogue.getTitle()));
                            catalogueFolder = catalogueFolder + String.join("", parentTitles);
                        }


                        //资料不能为空
                        if (datum == null) {
                            continue;
                        }

                        // ofd文件导出pdf
                        if (ArrayUtils.contains(FileUtils.OFD_EXTENSION, datum.getFileExt())) {
                            datum.setInitPath(datum.getInitPath().replace("." + datum.getFileExt(), ".pdf"));
                            datum.setTitle(datum.getTitle().replace("." + datum.getFileExt(), ".pdf"));
                        }

                        //源文件
                        File datumSourceFile = new File(uploadRoot + datum.getInitPath());


                        //目标文件
                        File targetFile = new File(catalogueFolder + "/原始文件/" + datum.getTitle());
                        ;

                        //复制文件
                        try {
                            if (minioEnabled) {
                                fileUtils.downMinioFile(datumSourceFile.getPath());
                            }
                            //判断源文件是否存在
                            if (!datumSourceFile.exists()) {
                                continue;
                            }

                            //判断目标文件父级目录是否存在
                            if (!targetFile.getParentFile().exists()) {
                                targetFile.getParentFile().mkdirs();
                            }

                            //仅导出源文件
                            if (!DatumAccessLimitEnum.NEW_FILE.getValue().equals(meetingDatum.getAccessLimit()) && BaseEntity.invalidPrimaryKey(meetingDatum.getUpdateSourceId())) {
                                Files.copy(datumSourceFile.toPath(), targetFile.toPath());
                                //对导出后的源文件进行解密
                                if (datumEncryptConfig.isEnable()) {
                                    SM4Utils.decryptFile(SM4Utils.encryptMeetingDatumKey(meetingDatum.getPkid()).getBytes(), new File(targetFile.getAbsolutePath()), datumEncryptConfig);
                                }
                            }

                            List<MeetingDatumPage> meetingDatumPages = Optional.ofNullable(datumPageMap.get(meetingDatum.getPkid())).orElseGet(ArrayList::new);

                            //针对该文件的批注用户id集合
                            Set<String> singleMeetingDatumCommentUserIds = new HashSet<>();

                            //个人新文件，导出时每个用户的批注导出到自己单独的文件中
                            if (DatumSaveWay.NEW_FILE.getValue().equals(datumSaveMethod)) {
                                //获取这份资料所有页的的批注用户id
                                singleMeetingDatumCommentUserIds = datumPageCommentMap.values().stream().flatMap(Collection::stream).filter(e -> e.getMeetingDatumId().equals(meetingDatum.getPkid())).map(BaseEntity::getCreator).collect(Collectors.toSet());
                            }
                            //覆盖源文件，导出时每个用户的批注导出到原始文件中
                            else {
                                //假设一个不存在的用户，作为所有用户批注的所有者
                                singleMeetingDatumCommentUserIds.add(BaseEntity.PRIMARY_KEY_INVALID_VALUE);
                            }

                            if (CollUtil.isNotEmpty(singleMeetingDatumCommentUserIds)) {

                                //插入批注前先解密


                                for (String commentUserId : singleMeetingDatumCommentUserIds) {

                                    //针对当前资料，如果用户已经通过修改源文件产生了个人新文件，则不导出用户对源文件的批注
                                    MeetingDatum personalFile = meetingDatums.parallelStream().filter(e -> DatumAccessLimitEnum.NEW_FILE.getValue().equals(e.getAccessLimit()) && meetingDatum.getPkid().equals(e.getUpdateSourceId()) && e.getCreator().equals(commentUserId)).findAny().orElse(null);
                                    if (personalFile != null) {
                                        continue;
                                    }

                                    //导出时每个用户的批注导出到自己单独的文件中
                                    if (!commentUserId.equals(BaseEntity.PRIMARY_KEY_INVALID_VALUE)) {
                                        User user = userMap.get(commentUserId);
                                        if (user == null) {
                                            continue;
                                        }

                                        String exportPersonalFileName = datum.getTitle();
                                        //在个人新文件模式下，如果只批注但没有通过修改源文件产生个人新文件则导出时创建个人新文件，也就是将源文件重命名为个人新文件
                                        if (DatumSaveWay.NEW_FILE.getValue().equals(datumSaveMethod) && personalFile == null && BaseEntity.invalidPrimaryKey(meetingDatum.getUpdateSourceId())) {
                                            exportPersonalFileName = new StringBuffer(exportPersonalFileName).insert(exportPersonalFileName.lastIndexOf("."), "-".concat(user.getNickname())).toString();
                                        }

                                        //在源文件上级目录创建用户的个人新文件
                                        targetFile = new File(catalogueFolder + "/" + exportPersonalFileName);

                                        //将源文件复制一份作为用户的个人文件
                                        Files.copy(datumSourceFile.toPath(), targetFile.toPath());
                                        //对导出后的用户的个人文件进行解密
                                        if (datumEncryptConfig.isEnable()) {
                                            SM4Utils.decryptFile(SM4Utils.encryptMeetingDatumKey(meetingDatum.getPkid()).getBytes(), new File(targetFile.getAbsolutePath()), datumEncryptConfig);
                                        }

                                    }

                                    List<String> listPic = new ArrayList<>();
                                    List<Integer> listIndex = new ArrayList<>();

                                    try {

                                        for (MeetingDatumPage meetingDatumPage : meetingDatumPages) {

                                            //这里根据配置，获取指定用户的批注或所有用户的批注
                                            List<DatumCommentData> datumCommentDataList = Optional.ofNullable(datumPageCommentMap.get(meetingDatumPage.getPkid())).orElseGet(ArrayList::new).stream().filter(e -> BaseEntity.PRIMARY_KEY_INVALID_VALUE.equals(commentUserId) || commentUserId.equals(e.getCreator())).collect(Collectors.toList());
                                            if (CollUtil.isEmpty(datumCommentDataList)) {
                                                continue;
                                            }


                                            //将每个用户对这一页的批注图片合并为一张图片
                                            File datumPageCommentImageFile = new File(targetFile.getParentFile() + "/" + meetingDatumPage.getPkid() + ".png");

                                            BufferedImage datumPageCommentImage = null;
                                            Graphics2D datumPageCommentImageGraphics = null;
                                            for (DatumCommentData datumCommentData : datumCommentDataList) {
                                                String exportImage = datumCommentData.getExportImage();
                                                if (StrUtil.isBlank(exportImage)) {
                                                    continue;
                                                }
                                                if (minioEnabled) {
                                                    fileUtils.downMinioFile(uploadRoot + exportImage);
                                                }
                                                File exportImageFile = new File(uploadRoot + exportImage);
                                                if (exportImageFile.exists()) {
                                                    if (datumPageCommentImage == null) {
                                                        datumPageCommentImage = ImgUtil.read(exportImageFile);
                                                        datumPageCommentImageGraphics = datumPageCommentImage.createGraphics();
                                                    }
                                                    datumPageCommentImageGraphics.drawImage(ImageIO.read(exportImageFile), 0, 0, null);
                                                }
                                            }

                                            if (datumPageCommentImage != null && datumPageCommentImageGraphics != null) {
                                                datumPageCommentImageGraphics.dispose();
                                                ImageIO.write(datumPageCommentImage, "PNG", datumPageCommentImageFile);

                                                listPic.add(datumPageCommentImageFile.getPath());
                                                listIndex.add(meetingDatumPage.getPageNum() - 1);
                                            }
                                        }


                                        if (CollUtil.isNotEmpty(listPic) && CollUtil.isNotEmpty(listIndex)) {

                                            String writeFilePath = targetFile.getPath();

                                            if ("ppt".equals(datum.getFileExt())) {
                                                //默认旗舰版项目操作
                                                fileUtils.asposepptInsertImage(writeFilePath, writeFilePath, listPic, listIndex);
                                            } else if ("pptx".equals(datum.getFileExt())) {
                                                //默认旗舰版项目操作
                                                fileUtils.asposepptxInsertImageStandard(writeFilePath, writeFilePath, listPic, listIndex);
                                            } else if ("pdf".equals(datum.getFileExt())) {
                                                fileUtils.pdfInsertImage(writeFilePath, writeFilePath, listPic, listIndex);
                                            } else if ("doc".equals(datum.getFileExt())) {
                                                //只会原文件写入
                                                fileUtils.wordInsertImage(writeFilePath, writeFilePath, listPic, listIndex);
                                            } else if ("docx".equals(datum.getFileExt())) {
                                                //只会原文件写入
                                                fileUtils.wordInsertImageTodocx(writeFilePath, writeFilePath, listPic, listIndex);
                                            } else if ("ofd".equals(datum.getFileExt())) {
                                                String ofdInitPath = writeFilePath;
                                                fileUtils.pdfInsertImage(writeFilePath.substring(0, writeFilePath.length() - 3) + "pdf", ofdInitPath.substring(0, ofdInitPath.length() - 3) + "pdf", listPic, listIndex);
                                            } else if ("wps".equals(datum.getFileExt())) {
                                                //只会原文件写入
                                                fileUtils.wordInsertImage(writeFilePath, writeFilePath, listPic, listIndex);
                                            }
                                        }

                                    } finally {
                                        //删除合并后的图片文件
                                        listPic.parallelStream().forEach(FileUtil::del);
                                    }

                                }

                            } else {
                                //没有批注，但生成了个人新文件，直接降个人新文件导出
                                if (BaseEntity.validPrimaryKey(meetingDatum.getUpdateSourceId())) {

                                    //在源文件上级目录创建用户的个人新文件
                                    targetFile = new File(catalogueFolder + "/" + datum.getTitle());
                                    //将源文件复制一份作为用户的个人文件
                                    Files.copy(datumSourceFile.toPath(), targetFile.toPath());
                                    //对导出后的用户的个人文件进行解密
                                    if (datumEncryptConfig.isEnable()) {
                                        SM4Utils.decryptFile(SM4Utils.encryptMeetingDatumKey(meetingDatum.getPkid()).getBytes(), new File(targetFile.getAbsolutePath()), datumEncryptConfig);
                                    }
                                }

                            }


                        } catch (IOException e) {

                            logger.error("导出会议时， 复制议题资料到临时目录失败", e);

                        }

                        // 查询大图是否转了小图
                        boolean convertSmallPicture = FileProcessMethodEnum.contain(FileProcessMethodEnum.CONVERT_SMALL_PICTURE, processResult);

                        if (convertSmallPicture && datum.getFileFormatInfo().getModel().equals(FileFormatModel.image.getValue())) {
                            try {

                                List<CommentImage> commentImageList = commentImageService.list(new LambdaQueryWrapperX<CommentImage>()
                                        .eq(CommentImage::getMeetingDatumId, meetingDatum.getPkid()));
                                Map<String, User> commentImageUserMap = userService.getMapByIds(commentImageList.stream().map(BaseEntity::getCreator).collect(Collectors.toSet()));

                                for (CommentImage commentImage : commentImageList) {

                                    User commentImageUser = commentImageUserMap.get(commentImage.getCreator());
                                    //图片批注用户不能为空
                                    if (commentImageUser == null) {
                                        continue;
                                    }
                                    File commentFile = new File(topicFile.getPath() + "/批注图片/" + datum.getTitle().replace("." + datum.getFileExt(), "") + "/" + commentImageUser.getNickname() + "/");
                                    commentFile.mkdirs();
                                    //源文件
                                    File sourceCommentFile = new File(uploadRoot + commentImage.getFilePath());
                                    //目标文件
                                    File targetCommentFile = new File(commentFile.getPath() + "/" + commentImage.getName());
                                    if (minioEnabled) {
                                        fileUtils.downMinioFile(sourceCommentFile.getPath());
                                    }
                                    //判断源文件是否存在
                                    if (!sourceCommentFile.exists()) {
                                        continue;
                                    }
                                    //判断目标文件父级目录是否存在
                                    if (!targetCommentFile.getParentFile().exists()) {
                                        targetCommentFile.getParentFile().mkdir();
                                    }
                                    Files.copy(sourceCommentFile.toPath(), targetCommentFile.toPath());
                                }
                            } catch (IOException e) {
                                logger.error("导出会议时， 复制批注图片到临时目录失败", e);
                            }
                        }
                    }
                }
            }


            //是否导出会议记录
            if (isMinutes) {
                File minutesFile = new File(meetingOutPath + "/会议记录/");
                minutesFile.mkdirs();
                // 源文件目录
                File sourceDataDirectory = new File(uploadRoot + FilePathEnum.meeting_minutes_store_path.getValue() + curentMeeting.getPkid());
                // 源文件
                File sourceDataFile = new File(uploadRoot + FilePathEnum.meeting_minutes_store_path.getValue() + curentMeeting.getPkid());

                if (sourceDataFile.exists()) {
                    // 文件赋值 @yhb 7-11
                    org.apache.commons.io.FileUtils.copyDirectory(sourceDataFile, minutesFile);
                }
                //会议纪要不存在则创建
//                if (!sourceDataFile.exists()) {
                String filePath = FilePathEnum.meeting_minutes_store_path.getValue() + meetingId + "/";
                this.createMeetingMinutes(meetingId, null, uploadRoot, filePath);
//                }

                // 文件赋值 @yhb 7-11
                org.apache.commons.io.FileUtils.copyDirectory(sourceDataDirectory, minutesFile);
            }


            //是否导出简报
            if (isBulletin) {
                File bulletinFile = new File(meetingOutPath + "/简报/");
                bulletinFile.mkdirs();


                //简报如果存在则先删除
                if (bulletinFile.exists()) {
                    bulletinFile.delete();
                }

                this.exportMeetingBulletin(meetingId, bulletinFile.getAbsolutePath());

            }

            //是否导出会议语音
            if (isVoice) {
                File minutesFile = new File(meetingOutPath + "/语音/");
                minutesFile.mkdirs();

                //        需要导出的发言记录
                JSONArray voiceParagraphs = voiceParagraphService.findVoiceParagraphExportStructure(meetingId);
                for (Object voiceParagraph : voiceParagraphs) {
                    JSONObject voiceParagraphJson = (JSONObject) voiceParagraph;
                    // 文件路径地址
                    String topicDirName = minutesFile.getPath();
                    // 判断当前会议最小单位是否是议题模式
                    if (!isMeetingUnit) {
                        // 是则创建会议议题文件夹
                        // 创建议题文件夹
                        topicDirName = minutesFile.getPath() + "/" + voiceParagraphJson.get("topicTitle");
                        // 读取文件路径
                        File topicDir = new File(topicDirName);
                        // 判断文件是否不存在
                        if (!topicDir.exists()) {
                            // 创建目录
                            topicDir.mkdirs();
                        }
                    }

//                      获取speak内容
                    Object speaksOBJ = voiceParagraphJson.get("speaks");
                    JSONArray speaksArr = (JSONArray) speaksOBJ;
                    for (Object speak : speaksArr) {
                        JSONObject speakJson = (JSONObject) speak;
//                          获取源文件
                        String path = (String) speakJson.get(VoiceExportType.voice.getValue());

                        if (StringUtils.isBlank(path)) {
                            continue;
                        }
                        String sourcePath = uploadRoot + path;

//                          创建目标文件
                        String nickname = (String) speakJson.get("nickname");
                        String datetime = (String) speakJson.get("dateFile");
                        String destPath = topicDirName + "/" + nickname + "~" + datetime + VoiceExportType.voice.getSuffix();
                        fileUtils.downMinioFile(sourcePath);
//                          复制文件
                        fileUtils.copyFile8(sourcePath, destPath);
                    }
                }
            }

//            是否导出会议批示
            if (isComment) {
                File minutesFile = new File(meetingOutPath + "/批示/");
                minutesFile.mkdirs();

                //        需要导出的发言记录
                JSONArray voiceParagraphs = voiceParagraphService.findVoiceParagraphExportStructure(meetingId);

                for (Object voiceParagraph : voiceParagraphs) {
                    JSONObject voiceParagraphJson = (JSONObject) voiceParagraph;
//                      创建议题文件夹
                    String topicDirName = minutesFile.getPath() + "/" + voiceParagraphJson.get("topicTitle");
                    File topicDir = new File(topicDirName);
                    topicDir.mkdirs();

//                      获取speak内容
                    Object speaksOBJ = voiceParagraphJson.get("speaks");
                    JSONArray speaksArr = (JSONArray) speaksOBJ;
                    for (Object speak : speaksArr) {
                        JSONObject speakJson = (JSONObject) speak;
//                          获取源文件
                        String path = (String) speakJson.get(VoiceExportType.Comment.getValue());
                        if (minioEnabled) {
                            fileUtils.saveFile(new FileInputStream(path), path);
                        }
                        if (StringUtils.isBlank(path)) {
                            continue;
                        }
                        String sourcePath = uploadRoot + path;

                        String nickname = (String) speakJson.get("nickname");
                        String datetime = (String) speakJson.get("dateFile");
//                      创建人员文件夹
                        String userDirName = topicDirName + "/" + nickname;
                        File userDir = new File(userDirName);
                        if (!userDir.exists()) userDir.mkdirs();
//                          创建目标文件
                        String destPath = userDirName + "/" + nickname + "~" + datetime + VoiceExportType.Comment.getSuffix();

//                          复制文件
                        fileUtils.copyFile8(sourcePath, destPath);
                    }
                }
            }
            // 是否导出电子白板
            if (isWhiteboard) {
                // 读取电子白板临时路劲
                File whiteboardFile = new File(meetingOutPath + "/电子白板");
                // 创建路径
                whiteboardFile.mkdirs();

                // 源文件
                File sourceDataFile = new File(uploadRoot + FilePathEnum.white_board_background.getValue() + "/" + curentMeeting.getPkid());
                // 文件赋值
                if (minioEnabled) {
                    fileUtils.downMinioFolder(sourceDataFile.getPath());
                }
                // 判断源文件存在
                if (sourceDataFile.exists()) {
                    org.apache.commons.io.FileUtils.copyDirectory(sourceDataFile, whiteboardFile);
                }
            }

            // 是否导出个人会议纪要
            if (isSelfMinutes) {
                //
                File SelfMinutesFile = new File(meetingOutPath + "/会议纪要");
                // 创建路径
                SelfMinutesFile.mkdirs();


                //获取个人会议纪要
                List<MeetingMinutes> meetingMinutesList = meetingMinutesService.getMeetingMinutesByMeetingId(meetingId);
                if (!ObjectUtils.isEmpty(meetingMinutesList)) {
                    for (MeetingMinutes minutes : meetingMinutesList) {
                        // 源文件
                        File sourceDataFile = new File(meetingOutPath + "/会议纪要" + "/" + curentMeeting.getMeetingName() + "-" + minutes.getNickname() + ".docx");

                        sourceDataFile.createNewFile();
                        //创建Word Document对象
                        Document document = new Document(sourceDataFile.getAbsolutePath());

                        DocumentBuilder builder = new DocumentBuilder(document);
                        //通过insertHtml功能插入html片段(此处通过读取网页内容方式实现）
                        builder.insertHtml(minutes.getMinutesContent());
                        //保存word文件
                        document.save(sourceDataFile.getAbsolutePath(), SaveFormat.DOCX);
                    }

                }
//                //通过insertHtml功能插入html片段(此处通过读取网页内容方式实现），实际可根据项目从库中获取
//                builder.insertHtml("<div class=\"ql-editor\" data-gramm=\"false\" contenteditable=\"true\" data-placeholder=\"写点什么吧 ~\"><p style=\"margin-bottom: 11px; text-align: center;\"><strong>菜市场上厕所会议通知</strong></p><p style=\"margin-bottom: 8px;\">一、会议时间：2024-12-06 23:30:00</p><p style=\"margin-bottom: 8px;\">二、会议地点：</p><p style=\"margin-bottom: 8px;\">三、会议形式： 现场会 </p><p style=\"margin-bottom: 8px;\">四、参会人员：</p><p style=\"margin-bottom: 8px;\"><br></p><p style=\"margin-bottom: 8px;\"><br></p><p style=\"margin-bottom: 8px;\">五、会议议程：</p><p style=\"margin-bottom: 8px;\">1、默认议题</p><p style=\"margin-bottom: 8px;\">腾讯会议直播链接：</p><p style=\"margin-bottom: 8px;\">Teams会议直播链接：</p></div><div class=\"ql-clipboard\" contenteditable=\"true\" tabindex=\"-1\"></div>");
//                //保存word文件
//                document.save(sourceDataFile.getAbsolutePath(), SaveFormat.DOCX);

            }


            // 是否导出会议摘要
            if (isAbstract) {
                //获取个人会议纪要
                List<MeetingAbstract> meetingAbstracts = MeetingAbstractService.list(new LambdaQueryWrapperX<MeetingAbstract>()
                        .eq(MeetingAbstract::getMeetingId, meetingId));
                if (!ObjectUtils.isEmpty(meetingAbstracts)) {
                    //
                    File SelfMinutesFile = new File(meetingOutPath + "/会议摘要");
                    // 创建路径
                    SelfMinutesFile.mkdirs();

                    // 源文件
                    File sourceDataFile = new File(meetingOutPath + "/会议摘要" + "/" + curentMeeting.getMeetingName() + "-会议摘要.docx");

                    sourceDataFile.createNewFile();
                    //创建Word Document对象
                    Document document = new Document(sourceDataFile.getAbsolutePath());

                    DocumentBuilder builder = new DocumentBuilder(document);
                    //写入文本并保留原始格式

                    // 解析 Markdown 并转换为 HTML
                    Parser parser = Parser.builder()
                            .extensions(Arrays.asList(TablesExtension.create()))
                            .build();
                    Node content = parser.parse(meetingAbstracts.get(0).getContent());
                    HtmlRenderer renderer = HtmlRenderer.builder().build();
                    String htmlContent = renderer.render(content);
                    builder.insertHtml(htmlContent);
                    //保存word文件
                    document.save(sourceDataFile.getAbsolutePath(), SaveFormat.DOCX);


                }

            }

            //将临时目录打包（适配网络路径）
            ZipUtils.zip(meetingOutPath, meetingPackageTempPath);
            if (minioEnabled) {
                File file = new File(meetingPackageTempPath);
                try (FileInputStream fileInputStream = new FileInputStream(file)) {
                    fileUtils.saveFile(fileInputStream, meetingPackageTempPath);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            //更新为已打包
            MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meetingId)).orElseGet(MeetingDetail::new);
            meetingDetail.setPackageStatus(MeetingPackageStatusEnum.packaged.getValue());
            meetingDetailService.saveOrUpdate(meetingDetail);

        } catch (Exception e) {
            throw new OtherException("导出会议失败", e);
        } finally {

            if (zipFileInputStream != null) {
                try {
                    zipFileInputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            //删除临时文件
            fileUtils.delete(meetingOutPath);
            if (minioEnabled) {
                try {
                    FileUtils.deleteLocalFolder(uploadRoot + FilePathEnum.white_board_background.getValue());
                    FileUtils.deleteLocalFolder(uploadRoot + FilePathEnum.cut_img_path.getValue());
                    FileUtils.deleteLocalFolder(uploadRoot + FilePathEnum.meeting_minutes_store_path.getValue());
                    FileUtils.deleteLocalFolder(uploadRoot + "/UploadFile" + "/" + "UserImg");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }


    }

    public List<String> saveCopyMeetingLog(JSONObject params) {
        String meetingName = params.getString("meetingName");
        Date openTime = params.getDate("openTime");
        Integer encryptLevel = params.getInteger("encryptLevel");
        String originatorId = params.getString("originator");
        String closeTimeStr = params.getString("closeTime");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        StringBuffer detailedLog = new StringBuffer("会议名称：" + meetingName + ";时间段：" + sdf.format(openTime) + "~" + closeTimeStr + ";发起人：" + userService.getById(originatorId).getUserName());
        if (encryptLevel != null && encryptLevel != 0) {
            detailedLog.append(";会议密级：" + paramConfigSystemService.getMeetingEncryptName(encryptLevel));
        }
        List<String> list = new ArrayList<>();
        String title = "向导添加会议";
        String data = detailedLog.toString();
        list.add(title);
        list.add(data);
        return list;
    }

    public List<String> delMeetingLog(JSONObject params) {
        String deleteId = params.getString("deleteId");
        if (StrUtil.isEmpty(deleteId)) {
            throw new OtherException("请选择需要删除项！");
        }
        String[] deleteIdArray = deleteId.split(",");
        // 日志详情
        StringBuffer detailedLog = new StringBuffer("删除会议名称：");
        // 查询每个编号的会议，如果会议正在进行就跳过
        for (String meetingId : deleteIdArray) {
            // 判空
            if (StrUtil.isEmpty(meetingId)) {
                continue;
            }
            // 查询
            Meeting meeting = this.getById(meetingId);
            // 判断
            if (null != meeting && meeting.getStatus() == MeetingStatus.progress.getValue()) {
                return null;
            }
            detailedLog.append(meeting.getMeetingName() + "(" + paramConfigSystemService.getMeetingEncryptName(meeting.getEncryptLevel()) + ")" + ",");
            if (meeting.getStatus().equals(MeetingStatus.notStarted.getValue())) {
                noticeService.saveSendNoticeInfo(meeting, meeting.getOriginator(), NoticeType.meetingCancel, MeetingRemindEvent.MEETING_CANCEL);
            }
        }

        List<String> list = new ArrayList<>();
        String title = "删除会议";
        String data = detailedLog.deleteCharAt(detailedLog.length() - 1).toString();
        list.add(title);
        list.add(data);
        return list;
    }

    public List<String> updateMeetingStatusLog(JSONObject params) {
        Integer optStatus = params.getInteger("optStatus");
        String meetingId = params.getString("meetingId");
        Meeting oldMeeting = this.getById(meetingId);
        String detailedLog = "";
        String title = "";
        if (optStatus == 1) {//开始
            detailedLog = "会议名称：" + oldMeeting.getMeetingName() + "(" + paramConfigSystemService.getMeetingEncryptName(oldMeeting.getEncryptLevel()) + ")";
            title = "开始会议";
        } else {
            detailedLog = "会议名称：" + oldMeeting.getMeetingName() + "(" + paramConfigSystemService.getMeetingEncryptName(oldMeeting.getEncryptLevel()) + ")";
            title = "结束会议";
        }

        List<String> list = new ArrayList<>();
        String data = detailedLog.toString();
        list.add(title);
        list.add(data);
        return list;
    }

    public List<String> editMeetingLog(JSONObject params) {
        String pkid = params.getString("pkid");
        String title = "";
        String data = "";
        Meeting newMeeting = JSON.parseObject(params.toJSONString(), Meeting.class);
        if (StrUtil.isNotEmpty(pkid)) {
            Meeting meeting = this.getById(pkid);
            title = "修改\"" + meeting.getMeetingName() + "\"会议";
            data = com.deskmedia.utils.ObjectUtil.compare(newMeeting, meeting);
        } else {
            title = "新建\"" + params.getString("meetingName") + "\"会议";
            data = com.deskmedia.utils.ObjectUtil.toString(params);
        }
        List<String> list = new ArrayList<>();
        list.add(title);
        list.add(data);
        return list;
    }


    @Override
    public List<UserMeetingStatisticsDayDTO> findUserMeetingStatisticsDay(String userId, String startDate, String endDate) {


        List<UserMeetingStatisticsDayDTO> dayMeetingCountList = new ArrayList<>();
        LambdaQueryWrapperX<TopicUser> wrapperX = new LambdaQueryWrapperX<>();
        wrapperX.select(TopicUser::getMeetingId);
        wrapperX.eq(TopicUser::getUserId, userId);
        wrapperX.between(BaseEntity::getCreateTime, startDate.concat(" 00:00:00"), endDate.concat(" 23:59:59"));
        Set<String> attendMeetingIds = topicUserService.list(wrapperX).stream().map(TopicUser::getMeetingId).collect(Collectors.toSet());
        if (CollUtil.isNotEmpty(attendMeetingIds)) {
            LambdaQueryWrapperX<Meeting> meetingLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
            meetingLambdaQueryWrapperX.in(Meeting::getPkid, attendMeetingIds);
            meetingLambdaQueryWrapperX.eq(Meeting::getType, MeetingTypeEnum.ORDINARY.getValue());
            meetingLambdaQueryWrapperX.in(Meeting::getStatus, Arrays.asList(MeetingStatus.notStarted.getValue(), MeetingStatus.progress.getValue(), MeetingStatus.ended.getValue(), MeetingStatus.prepare.getValue()));
            meetingLambdaQueryWrapperX.between(Meeting::getOpenTime, startDate.concat(" 00:00:00"), endDate.concat(" 23:59:59"));

            List<Meeting> meetingList = super.list(meetingLambdaQueryWrapperX);
            Map<String, List<Meeting>> monthlyMeetingMap = meetingList.stream().collect(Collectors.groupingBy(e -> DateUtil.format(e.getOpenTime(), "yyyy-MM-dd")));

            monthlyMeetingMap.forEach((day, v) -> {
                UserMeetingStatisticsDayDTO userMeetingStatisticsDay = new UserMeetingStatisticsDayDTO();
                userMeetingStatisticsDay.setDay(day);
                userMeetingStatisticsDay.setCount(v.size());
                dayMeetingCountList.add(userMeetingStatisticsDay);
            });
        }

        return dayMeetingCountList;
    }

    @Override
    public List<UserMeetingStatisticsMonthDTO> findUserMeetingStatisticsMonth(String userId, String year) {

        List<UserMeetingStatisticsMonthDTO> monthlyMeetingCountList = new ArrayList<>();


        //参与会议数量
        LambdaQueryWrapperX<TopicUser> topicUserLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        topicUserLambdaQueryWrapperX.select(TopicUser::getMeetingId);
        topicUserLambdaQueryWrapperX.eq(TopicUser::getUserId, userId);
        topicUserLambdaQueryWrapperX.between(BaseEntity::getCreateTime, year.concat("-01-01 00:00:00"), year.concat("-12-31 23:59:59"));

        Set<String> attendMeetingIds = topicUserService.list(topicUserLambdaQueryWrapperX).stream().map(TopicUser::getMeetingId).collect(Collectors.toSet());
        if (CollUtil.isNotEmpty(attendMeetingIds)) {
            LambdaQueryWrapperX<Meeting> meetingLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
            meetingLambdaQueryWrapperX.in(Meeting::getPkid, attendMeetingIds);
            meetingLambdaQueryWrapperX.eq(Meeting::getType, MeetingTypeEnum.ORDINARY.getValue());
            meetingLambdaQueryWrapperX.in(Meeting::getStatus, Arrays.asList(MeetingStatus.notStarted.getValue(), MeetingStatus.progress.getValue(), MeetingStatus.ended.getValue(), MeetingStatus.prepare.getValue()));
            meetingLambdaQueryWrapperX.between(Meeting::getOpenTime, year.concat("-01-01 00:00:00"), year.concat("-12-31 23:59:59"));

            List<Meeting> meetingList = super.list(meetingLambdaQueryWrapperX);
            Map<String, List<Meeting>> monthlyMeetingMap = meetingList.stream().collect(Collectors.groupingBy(e -> DateUtil.format(e.getOpenTime(), "MM")));

            monthlyMeetingMap.forEach((month, v) -> {
                UserMeetingStatisticsMonthDTO userMeetingStatisticsMonth = new UserMeetingStatisticsMonthDTO();
                userMeetingStatisticsMonth.setMonth(month);
                userMeetingStatisticsMonth.setCount(v.size());
                monthlyMeetingCountList.add(userMeetingStatisticsMonth);
            });
        }

        return monthlyMeetingCountList;
    }
}
