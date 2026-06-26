package com.deskmedia.listener.handle;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.assignment.entity.TblAssignment;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;
import com.deskmedia.business.assignment.entity.TblAssignmentRelation;
import com.deskmedia.business.assignment.service.TblAssignmentNodeExecuteService;
import com.deskmedia.business.assignment.service.TblAssignmentNodeService;
import com.deskmedia.business.assignment.service.TblAssignmentRelationService;
import com.deskmedia.business.assignment.service.TblAssignmentService;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.tasktopic.service.TaskTopicService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.business.vote.entity.VoteExclude;
import com.deskmedia.business.vote.service.VoteExcludeService;
import com.deskmedia.business.vote.service.VoteService;
import com.deskmedia.core.service.*;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enums.EsCommentObjectType;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import com.deskmedia.pojo.*;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.SM4Utils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.io.File;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;


@Slf4j
@Component
public class DataBaseTransferElasticSearchHandle {

    @Autowired
    private ThreadPoolTaskExecutor esDataSyncThreadPool;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private DatumService datumService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private MeetingDatumUserAccesstLimitService meetingDatumUserAccesstLimitService;
    @Autowired
    private VoteExcludeService voteExcludeService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private VoteService voteService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private TblAssignmentService assignmentService;
    @Autowired
    private TblAssignmentRelationService assignmentRelationService;
    @Autowired
    private TblAssignmentNodeService assignmentNodeService;
    @Autowired
    private TblAssignmentNodeExecuteService assignmentNodeExecuteService;
    @Autowired
    private EsCommentHistoryService esCommentHistoryService;
    @Autowired
    private EsTopicUserService esTopicUserService;
    @Autowired
    private EsMeetingService esMeetingService;
    @Autowired
    private EsMeetingDatumService esMeetingDatumService;
    @Autowired
    private EsVoteService esVoteService;
    @Autowired
    private EsAssignmentService esAssignmentService;
    @Autowired
    private UserService userService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private TaskTopicService taskTopicService;
    @Autowired
    private CommentImageService commentImageService;
    @Autowired
    private FileUtils fileUtils;
    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    /**
     * 会议同步锁，公平锁防止乱序
     *
     * @author chenjc
     * @date 25/7/2024 10:46
     */
    private static final ReentrantLock syncMeetingLock = new ReentrantLock(true);

    /**
     * 会议同步锁超时时间
     *
     * @author chenjc
     * @date 25/7/2024 10:47
     */
    private static final int syncMeetingLockTimeout = 5;

    /**
     * 会议同步锁超时时间
     *
     * @author chenjc
     * @date 25/7/2024 10:47
     */
    private static final List<Integer> ALLOW_SYNC_MEETING_STATUES = new ArrayList<>();

    static {

        ALLOW_SYNC_MEETING_STATUES.add(MeetingStatus.notStarted.getValue());
        ALLOW_SYNC_MEETING_STATUES.add(MeetingStatus.progress.getValue());
        ALLOW_SYNC_MEETING_STATUES.add(MeetingStatus.ended.getValue());
        ALLOW_SYNC_MEETING_STATUES.add(MeetingStatus.canceled.getValue());
        ALLOW_SYNC_MEETING_STATUES.add(MeetingStatus.prepare.getValue());

    }

    /**
     * 监听数据库事务提交，并将关注的数据同步到es库中
     *
     * @param event
     * @return void
     * @author chenjc
     * @date 2024/2/22 15:10
     */
    public void syncEsData(DatabaseAfterTransactionEvent event) {

        Class dataClass = event.getDataClass();
        DatabaseAfterTransactionEvent.Action action = event.getAction();

        esDataSyncThreadPool.execute(() -> {

            try {

                Object source = event.getSource();
                String userId = SystemContextHelper.getContextUser().getPkid();
                String tenantId = SystemContextHelper.getContextTenant().getPkid();

                if (action.equals(DatabaseAfterTransactionEvent.Action.CREATE) || action.equals(DatabaseAfterTransactionEvent.Action.UPDATE)) {

                    if (dataClass.equals(Meeting.class)) {
                        Meeting meeting = (Meeting) source;
                        String meetingId = meeting.getPkid();


                        //只有会议审核通过后才开始同步会议及会议下的数据
                        if (ALLOW_SYNC_MEETING_STATUES.contains(meeting.getStatus())) {

                            EsMeetingPojo esMeetingPojo = esMeetingService.getMeeting(tenantId, meeting.getPkid());
                            //第一次同步会议数据，需要把会议及会议下的所有数据都同步
                            if (esMeetingPojo == null) {
                                syncMeetingAllDataToEs(tenantId, userId, meetingId);
                            }
                            //非第一次同步会议数据，只需要同步会议本身的基本数据
                            else {
                                syncMeetingToEs(tenantId, meetingId, true);
                            }
                        }

                    } else if (dataClass.equals(MeetingDatum.class)) {
                        MeetingDatum meetingDatum = (MeetingDatum) source;
                        syncMeetingDatumToEs(tenantId, userId, meetingDatum);
                    } else if (dataClass.equals(Vote.class)) {
                        Vote vote = (Vote) source;
                        syncMeetingVoteToEs(tenantId, vote);
                    } else if (dataClass.equals(TopicUser.class)) {
                        //更新整个会议议题下所有数据的访问用户数据
                        TopicUser topicUser = (TopicUser) source;
                        syncTopicUserToEs(tenantId, topicUser);
                    } else if (dataClass.equals(TblAssignment.class)) {
                        TblAssignment assignment = (TblAssignment) source;
                        syncAssignmentToEs(tenantId, assignment);
                    } else if (dataClass.equals(CommentImage.class)) {
                        CommentImage commentImage = (CommentImage) source;
                        syncCommentHistoryToEs(tenantId, commentImage);
                    } else if (dataClass.equals(DatumCommentData.class)) {
                        DatumCommentData datumCommentData = (DatumCommentData) source;
                        syncCommentHistoryToEs(tenantId, datumCommentData);
                    } else if (dataClass.equals(WhiteboardRecord.class)) {
                        WhiteboardRecord whiteboardRecord = (WhiteboardRecord) source;
                        syncCommentHistoryToEs(tenantId, whiteboardRecord);
                    } else {
                        log.warn(MessageFormat.format("将数据同步es库中时出错，未知的类型={0}", dataClass));
                    }
                }
                //删除es数据
                else if (action.equals(DatabaseAfterTransactionEvent.Action.DELETE)) {

                    if (dataClass.equals(Meeting.class)) {
                        Collection<Meeting> meetings = (Collection<Meeting>) source;
                        esMeetingService.deleteMeeting(tenantId, meetings.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()));
                    } else if (dataClass.equals(MeetingTopic.class)) {
                    } else if (dataClass.equals(MeetingDatum.class)) {
                        Collection<MeetingDatum> meetingDatumList = (Collection<MeetingDatum>) source;
                        syncDeleteMeetingDatumToEs(tenantId, meetingDatumList);
                    } else if (dataClass.equals(Vote.class)) {
                        Collection<Vote> voteCollection = (Collection<Vote>) source;
                        esVoteService.deleteVote(tenantId, voteCollection.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()));
                    } else if (dataClass.equals(TopicUser.class)) {
                        Collection<TopicUser> topicUserCollection = (Collection<TopicUser>) source;
                        deleteTopicUserToEs(tenantId, topicUserCollection);
                    } else if (dataClass.equals(TblAssignment.class)) {
                        Collection<TblAssignment> tblAssignmentCollection = (Collection<TblAssignment>) source;
                        esAssignmentService.deleteAssignment(tenantId, tblAssignmentCollection.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()));
                    } else if (dataClass.equals(CommentImage.class)) {
                        Collection<CommentImage> commentImageCollection = (Collection<CommentImage>) source;
                        Set<String> ids = commentImageCollection.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
                        esCommentHistoryService.deleteCommentHistoryByIds(tenantId, EsCommentHistoryPojo.Fields.commentObjectId, ids);
                    } else if (dataClass.equals(DatumCommentData.class)) {
                        Collection<DatumCommentData> datumCommentDataCollection = (Collection<DatumCommentData>) source;
                        Set<String> ids = datumCommentDataCollection.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
                        esCommentHistoryService.deleteCommentHistoryByIds(tenantId, EsCommentHistoryPojo.Fields.commentObjectId, ids);

                    } else if (dataClass.equals(WhiteboardRecord.class)) {
                        Collection<WhiteboardRecord> whiteboardRecordCollection = (Collection<WhiteboardRecord>) source;
                        Set<String> ids = whiteboardRecordCollection.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
                        esCommentHistoryService.deleteCommentHistoryByIds(tenantId, EsCommentHistoryPojo.Fields.commentObjectId, ids);
                    } else {
                        log.warn(MessageFormat.format("删除es库中的数据时时出错，未知的类型={0}", dataClass));
                    }

                }

            } catch (Exception e) {
                log.error("同步数据到ES数据库失败", e);
            }
        });
    }


    public void syncMeetingAllDataToEs(String tenantId, String userId, String meetingId) {

        EsMeetingPojo esMeetingPojo = syncMeetingToEs(tenantId, meetingId, true);

        if (esMeetingPojo == null) {
            Meeting meeting = meetingService.getById(meetingId);
            log.warn("同步会议数据失败，会议信息={}", JSONObject.toJSONString(meeting));
            return;
        }

//        MeetingTopic meetingTopicParam = new MeetingTopic();
//        meetingTopicParam.setMeetingId(meetingId);
        List<MeetingTopic> meetingTopicList = meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                .eq(MeetingTopic::getMeetingId, meetingId));
        syncMeetingTopicAllDataToEs(tenantId, userId, meetingTopicList);
    }

    public void syncMeetingTopicAllDataToEs(String tenantId, String userId, List<MeetingTopic> meetingTopicList) {


        Set<String> meetingTopicIds = meetingTopicList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());

        if (CollUtil.isEmpty(meetingTopicIds)) {
            return;
        }

//        Weekend<MeetingDatum> meetingDatumWeekend = Weekend.of(MeetingDatum.class);
//        WeekendCriteria<MeetingDatum, Object> meetingDatumObjectWeekendCriteria = meetingDatumWeekend.weekendCriteria();
//        meetingDatumObjectWeekendCriteria.andIn(MeetingDatum::getTopicId, meetingTopicIds);
//        List<MeetingDatum> meetingDatumList = meetingDatumService.findListByExample(meetingDatumWeekend);
        List<MeetingDatum> meetingDatumList = meetingDatumService.list(new LambdaQueryWrapperX<MeetingDatum>()
                .in(MeetingDatum::getTopicId, meetingTopicIds));
        for (MeetingDatum meetingDatum : meetingDatumList) {
            syncMeetingDatumToEs(tenantId, userId, meetingDatum);
        }


//        Weekend<Vote> voteWeekend = Weekend.of(Vote.class);
//        WeekendCriteria<Vote, Object> voteWeekendCriteria = voteWeekend.weekendCriteria();
//        voteWeekendCriteria.andIn(Vote::getTopicId, meetingTopicIds);
//        List<Vote> voteList = voteService.findListByExample(voteWeekend);
        List<Vote> voteList = voteService.list(new LambdaQueryWrapperX<Vote>()
                .in(Vote::getTopicId, meetingTopicIds));
        for (Vote vote : voteList) {
            syncMeetingVoteToEs(tenantId, vote);
        }

//        Weekend<TopicUser> topicUserWeekend = Weekend.of(TopicUser.class);
//        WeekendCriteria<TopicUser, Object> topicUserWeekendCriteria = topicUserWeekend.weekendCriteria();
//        topicUserWeekendCriteria.andIn(TopicUser::getTopicId, meetingTopicIds);
//        List<TopicUser> topicUserList = topicUserService.findListByExample(topicUserWeekend);
        List<TopicUser> topicUserList = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                .in(TopicUser::getTopicId, meetingTopicIds));
        for (TopicUser topicUser : topicUserList) {
            syncTopicUserToEs(tenantId, topicUser);
        }


//        Weekend<TblAssignmentRelation> assignmentRelationWeekend = Weekend.of(TblAssignmentRelation.class);
//        WeekendCriteria<TblAssignmentRelation, Object> assignmentRelationObjectWeekendCriteria = assignmentRelationWeekend.weekendCriteria();
//        assignmentRelationObjectWeekendCriteria.andEqualTo(TblAssignmentRelation::getRelationType, AssignmentRelationTypeEnum.TOPIC.getValue());
//        assignmentRelationObjectWeekendCriteria.andIn(TblAssignmentRelation::getRelationId, meetingTopicIds);
//        List<TblAssignmentRelation> assignmentRelationList = assignmentRelationService.findListByExample(assignmentRelationWeekend);
        List<TblAssignmentRelation> assignmentRelationList = assignmentRelationService.list(new LambdaQueryWrapperX<TblAssignmentRelation>()
                .eq(TblAssignmentRelation::getRelationType, AssignmentRelationTypeEnum.TOPIC.getValue())
                .in(TblAssignmentRelation::getRelationId, meetingTopicIds));

        List<TblAssignment> assignmentList = assignmentService.listByIds(assignmentRelationList.stream().map(TblAssignmentRelation::getAssignmentId).collect(Collectors.toSet()));
        for (TblAssignment assignment : assignmentList) {
            syncAssignmentToEs(tenantId, assignment);
        }

    }


    public EsMeetingPojo syncMeetingToEs(String tenantId, String meetingId, boolean update) {

        try {

            syncMeetingLock.tryLock(syncMeetingLockTimeout, TimeUnit.MINUTES);
            EsMeetingPojo esMeetingPojo = esMeetingService.getMeeting(tenantId, meetingId);

            //已存在但不需要更新
            if (esMeetingPojo != null && !update) {
                return esMeetingPojo;
            }

            Meeting meeting = meetingService.getById(meetingId);

            //非模板会议
            //审核通过后在添加到es中
            if (MeetingTypeEnum.ORDINARY.getValue().equals(meeting.getType()) && ALLOW_SYNC_MEETING_STATUES.contains(meeting.getStatus())) {
                esMeetingPojo = new EsMeetingPojo();
                esMeetingPojo.setMeetingId(meeting.getPkid());
                esMeetingPojo.setMeetingName(meeting.getMeetingName());
                esMeetingPojo.setCreateTime(System.currentTimeMillis());
                esMeetingPojo.setEncryptLevel(meeting.getEncryptLevel());

                //获取所有参会人员
//                TopicUser topicUserParam = new TopicUser();
//                topicUserParam.setMeetingId(meeting.getPkid());
                List<TopicUser> topicUserList = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                        .eq(TopicUser::getMeetingId, meeting.getPkid()));
                esMeetingPojo.setAllowTopicUserIds(topicUserList.stream().map(TopicUser::getPkid).collect(Collectors.toSet()));
                //保存会议信息
                esMeetingPojo = esMeetingService.saveMeeting(tenantId, esMeetingPojo);
            }
            return esMeetingPojo;


        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            syncMeetingLock.unlock();
        }
    }

    public void syncMeetingTopicToEs(String tenantId, MeetingTopic meetingTopic) {


    }

    public void syncMeetingDatumToEs(String tenantId, String userId, MeetingDatum meetingDatum) {

        //必须先同步会议数据，再同步会议资料
        EsMeetingPojo esMeetingPojo = this.syncMeetingToEs(tenantId, meetingDatum.getMeetingId(), false);
        if (esMeetingPojo == null) {
            log.warn("必须先同步会议数据，再同步会议资料。会议资料信息={}", JSONObject.toJSONString(meetingDatum));
            return;
        }

        Datum datum = datumService.getById(meetingDatum.getDatumId());


        String meetingId = meetingDatum.getMeetingId();
        String topicId = meetingDatum.getTopicId();
        String meetingDatumId = meetingDatum.getPkid();
        String initPath = datum.getInitPath();
        String title = datum.getTitle();
        int separatorIndex = title.lastIndexOf(".");
        String fileName = title.substring(0, separatorIndex);
        String fileNameSufixx = title.substring(separatorIndex + 1);
        EsMeetingDatumPojo esMeetingDatumPojo = new EsMeetingDatumPojo();
        esMeetingDatumPojo.setTopicId(topicId);
        esMeetingDatumPojo.setMeetingId(meetingId);
        esMeetingDatumPojo.setFileName(fileName);
        esMeetingDatumPojo.setMeetingDatumId(meetingDatumId);
        esMeetingDatumPojo.setFileSuffix(fileNameSufixx);
        esMeetingDatumPojo.setCreateTime(System.currentTimeMillis());
        esMeetingDatumPojo.setEncryptLevel(meetingDatum.getEncryptLevel());

        //允许访问的用户
        List<String> allowUserList = new ArrayList<>();

        //获取会议单位
        String meetingUnit = Optional.ofNullable(paramConfigBusinessService.findOne(meetingDatum.getMeetingId(), MeetingParamConfig.MEETING_UNIT.name())).map(ParamConfigBusiness::getConfigValue).orElse(MeetingUnitEnum.meeting.getValue());


        //特定用户
        if (DatumAccessLimitEnum.SPECIFY_USER.getValue().equals(meetingDatum.getAccessLimit())) {

//            MeetingDatumUserAccessLimit accessLimitParam = new MeetingDatumUserAccessLimit();
//            accessLimitParam.setMeetingDatumId(meetingDatumId);
            List<MeetingDatumUserAccessLimit> userAccesstLimitList = meetingDatumUserAccesstLimitService.list(new LambdaQueryWrapperX<MeetingDatumUserAccessLimit>()
                    .eq(MeetingDatumUserAccessLimit::getMeetingDatumId, meetingDatumId));
            Set<String> userIds = userAccesstLimitList.stream().map(MeetingDatumUserAccessLimit::getUserId).collect(Collectors.toSet());

            if (CollUtil.isNotEmpty(userIds)) {
//                Weekend<TopicUser> topicUserWeekend = Weekend.of(TopicUser.class);
//                WeekendCriteria<TopicUser, Object> weekendCriteria = topicUserWeekend.weekendCriteria();
//                weekendCriteria.andIn(TopicUser::getUserId, userIds);
//                //只有议题下的参会人员能够访问
//                if (MeetingUnitEnum.topic.getValue().equals(meetingUnit)) {
//                    weekendCriteria.andEqualTo(TopicUser::getTopicId, meetingDatum.getTopicId());
//                }
                LambdaQueryWrapperX<TopicUser> wrapperX = new LambdaQueryWrapperX<>();
                wrapperX.in(TopicUser::getUserId, userIds);
                if (MeetingUnitEnum.topic.getValue().equals(meetingUnit)) {
                    wrapperX.eq(TopicUser::getTopicId, meetingDatum.getTopicId());
                }

                List<TopicUser> topicUserList = topicUserService.list(wrapperX);
                allowUserList.addAll(topicUserList.stream().map(TopicUser::getPkid).collect(Collectors.toList()));

            }
        }
        //所有参会用户
        else if (DatumAccessLimitEnum.All_USER.getValue().equals(meetingDatum.getAccessLimit())) {

            //获取所有参会人员
//            TopicUser topicUserParam = new TopicUser();
//            topicUserParam.setMeetingId(meetingDatum.getMeetingId());
//            topicUserParam.setTopicId(MeetingUnitEnum.meeting.getValue().equals(meetingUnit) ? null : meetingDatum.getTopicId());
            List<TopicUser> topicUserList = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                    .eq(TopicUser::getMeetingId, meetingDatum.getMeetingId())
                    .eq(!MeetingUnitEnum.meeting.getValue().equals(meetingUnit), TopicUser::getTopicId, meetingDatum.getTopicId()));
            allowUserList.addAll(topicUserList.stream().map(TopicUser::getPkid).collect(Collectors.toList()));
        }
        //个人文件
        else {

            //获取所有参会人员
            List<TopicUser> topicUserList = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                    .eq(TopicUser::getMeetingId, meetingDatum.getMeetingId())
                    .eq(!MeetingUnitEnum.meeting.getValue().equals(meetingUnit), TopicUser::getTopicId, meetingDatum.getTopicId())
                    .eq(TopicUser::getUserId, meetingDatum.getCreator()));
            allowUserList.addAll(topicUserList.stream().map(TopicUser::getPkid).collect(Collectors.toList()));
        }


        esMeetingDatumPojo.setAllowTopicUserIds(allowUserList.parallelStream().filter(StrUtil::isNotBlank).collect(Collectors.toSet()));
        esMeetingDatumPojo.setFilePassword(meetingDatum.getPassword());
        File file = new File(uploadRoot + initPath);

        if(!file.exists()){
            if(minioEnabled){
                fileUtils.downMinioFile(file.getAbsolutePath());
            }
        }

        //设置文件加密配置
        MeetingParamConfig.DatumEncryptConfig datumEncryptConfig = JSONObject.parseObject(paramConfigBusinessService.findValueOrEnumDefault(meetingId, MeetingParamConfig.DATUM_ENCRYPT_CONFIG), MeetingParamConfig.DatumEncryptConfig.class);
        esMeetingDatumPojo.setDatumEncryptConfig(datumEncryptConfig);
        esMeetingDatumService.saveDatum(tenantId, esMeetingDatumPojo, file, uploadRoot);

        //切图结束后提取文件内容到全文检索
        if(Arrays.asList(FileProcessStatusEnum.decline.getValue(), FileProcessStatusEnum.already.getValue(), FileProcessStatusEnum.failure.getValue()).contains(meetingDatum.getProcessStatus())){
            esMeetingDatumService.updateDatumContent(tenantId, esMeetingDatumPojo, file, uploadRoot);
        }

    }

    public void syncDeleteMeetingDatumToEs(String tenantId, Collection<MeetingDatum> meetingDatumCollection) {

        Set<String> ids = meetingDatumCollection.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        esMeetingDatumService.deleteDatum(tenantId, ids);
        //删除其他用户对这个资料的批注
        esCommentHistoryService.deleteCommentHistoryByIds(tenantId, EsCommentHistoryPojo.Fields.commentObjectId, ids);
    }

    public void syncMeetingVoteToEs(String tenantId, Vote vote) {

        //必须先同步会议数据，再同步会议资料
        EsMeetingPojo esMeetingPojo = this.syncMeetingToEs(tenantId, vote.getMeetingId(), false);
        if (esMeetingPojo == null) {
            log.warn("必须先同步会议数据，再同步会议投票。会议投票信息={}", JSONObject.toJSONString(vote));
            return;
        }


        EsVotePojo esVotePojo = new EsVotePojo();
        esVotePojo.setTopicId(vote.getTopicId());
        esVotePojo.setMeetingId(vote.getMeetingId());
        esVotePojo.setVoteId(vote.getPkid());
        esVotePojo.setVoteName(vote.getTitle());

        //获取会议单位
        String meetingUnit = Optional.ofNullable(paramConfigBusinessService.findOne(vote.getMeetingId(), MeetingParamConfig.MEETING_UNIT.name())).map(ParamConfigBusiness::getConfigValue).orElse(MeetingUnitEnum.meeting.getValue());

        //获取投票排除人员
//        VoteExclude voteExclude = new VoteExclude();
//        voteExclude.setVoteId(vote.getPkid());
        List<VoteExclude> voteExcludeList = voteExcludeService.list(new LambdaQueryWrapperX<VoteExclude>()
                .eq(VoteExclude::getVoteId, vote.getPkid()));
        List<String> voteExcludeUserIds = voteExcludeList.stream().map(VoteExclude::getUserId).collect(Collectors.toList());

        //获取所有议题人员
//        TopicUser topicUserParam = new TopicUser();
//        topicUserParam.setMeetingId(vote.getMeetingId());
//        topicUserParam.setTopicId(MeetingUnitEnum.meeting.getValue().equals(meetingUnit) ? null : vote.getTopicId());
        List<TopicUser> topicUserList = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                .eq(TopicUser::getMeetingId, vote.getMeetingId())
                .eq(!MeetingUnitEnum.meeting.getValue().equals(meetingUnit), TopicUser::getTopicId,  vote.getTopicId()));
        Set<String> allowTopicUserIds = topicUserList.stream().filter(e -> !voteExcludeUserIds.contains(e.getUserId())).map(TopicUser::getPkid).filter(StrUtil::isNotBlank).collect(Collectors.toSet());
        esVotePojo.setAllowTopicUserIds(allowTopicUserIds);
        esVoteService.saveVote(tenantId, esVotePojo);
    }


    public void syncTopicUserToEs(String tenantId, TopicUser topicUser) {

        //必须先同步会议数据，再同步会议资料
        EsMeetingPojo esMeetingPojo = this.syncMeetingToEs(tenantId, topicUser.getMeetingId(), false);
        if (esMeetingPojo == null) {
            log.warn("必须先同步会议数据，再同步会议议题人员。会议议题人员信息={}", JSONObject.toJSONString(topicUser));
            return;
        }


        User user = userService.getById(topicUser.getUserId());
        EsTopicUserPojo esTopicUserPojo = new EsTopicUserPojo();
        esTopicUserPojo.setTopicUserId(topicUser.getPkid());
        esTopicUserPojo.setMeetingId(topicUser.getMeetingId());
        esTopicUserPojo.setTopicId(topicUser.getTopicId());
        esTopicUserPojo.setUserId(user.getPkid());
        esTopicUserPojo.setNickName(user.getNickname());
        esTopicUserPojo.setUserName(user.getUserName());
        esTopicUserPojo.setEncryptLevel(user.getEncryptLevel());
        esTopicUserService.saveTopicUser(tenantId, esTopicUserPojo);
        esMeetingService.updateAllowTopicUserId(tenantId, topicUser.getMeetingId(), topicUser.getPkid(), false);

        LambdaQueryWrapperX<Vote> voteWrapperX = new LambdaQueryWrapperX<>();
        voteWrapperX.eq(Vote::getMeetingId, topicUser.getMeetingId());
        List<String> voteIds = voteService.list(voteWrapperX).stream().map(BaseEntity::getPkid).collect(Collectors.toList());

        if (CollUtil.isNotEmpty(voteIds)) {
            List<VoteExclude> voteExcludeByVoteIds = voteExcludeService.findVoteExcludeByVoteIds(voteService.list(voteWrapperX).stream().map(BaseEntity::getPkid).collect(Collectors.toList()));

            Map<String, List<VoteExclude>> voteExcludeListMap = voteExcludeByVoteIds.stream().collect(Collectors.groupingBy(VoteExclude::getVoteId));


            for (String voteId : voteIds) {

                List<VoteExclude> voteExcludeList = voteExcludeListMap.get(voteId);
                //参会用户没有被排除
                boolean updateVoteTopicUser = true;
                if (CollUtil.isNotEmpty(voteExcludeList)) {
                    updateVoteTopicUser = voteExcludeList.stream().noneMatch(e -> e.getUserId().equals(user.getPkid()));
                }

                if (updateVoteTopicUser) {
                    esVoteService.updateAllowTopicUserId(tenantId, voteId, topicUser.getPkid(), false);
                }
            }
        }
        List<MeetingDatum> meetingDatumList = meetingDatumService.list(new LambdaQueryWrapperX<MeetingDatum>()
                .eq(MeetingDatum::getMeetingId, topicUser.getMeetingId()));
        List<String> meetingDatumIds = meetingDatumList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(meetingDatumIds)) {
            List<String> meetingDatumUserAccessLimitIds = meetingDatumUserAccesstLimitService.list(new LambdaQueryWrapperX<MeetingDatumUserAccessLimit>()
                    .in(MeetingDatumUserAccessLimit::getMeetingDatumId, meetingDatumIds)).stream().map(BaseEntity::getPkid).collect(Collectors.toList());
            Map<String, List<MeetingDatumUserAccessLimit>> listMap = new HashMap<>();
            if (CollUtil.isNotEmpty(meetingDatumUserAccessLimitIds)) {
                listMap = meetingDatumUserAccesstLimitService.list(new LambdaQueryWrapperX<MeetingDatumUserAccessLimit>()
                        .in(MeetingDatumUserAccessLimit::getMeetingDatumId, meetingDatumUserAccessLimitIds)).stream().collect(Collectors.groupingBy(MeetingDatumUserAccessLimit::getMeetingDatumId));
            }

            for (MeetingDatum meetingDatum : meetingDatumList) {

                List<MeetingDatumUserAccessLimit> meetingDatumUserAccessLimitList = listMap.get(meetingDatum.getPkid());

                boolean updateMeetingDatumTopicUser = true;

                if (DatumAccessLimitEnum.SPECIFY_USER.getValue().equals(meetingDatum.getAccessLimit())) {
                    //参会用户拥有访问权限
                    updateMeetingDatumTopicUser = meetingDatumUserAccessLimitList.stream().anyMatch(e -> e.getUserId().equals(user.getPkid()) && DatumAllowOpt.contain(e.getAllowOperate(), DatumAllowOpt.view));
                }

                //个人新文件只有创建人能访问
                if (DatumAccessLimitEnum.NEW_FILE.getValue().equals(meetingDatum.getAccessLimit())) {
                    updateMeetingDatumTopicUser = meetingDatum.getCreator().equals(user.getPkid());
                }

                if (updateMeetingDatumTopicUser) {
                    esMeetingDatumService.updateAllowTopicUserId(tenantId, meetingDatum.getPkid(), topicUser.getPkid(), false);
                }

            }
        }

    }

    public void deleteTopicUserToEs(String tenantId, Collection<TopicUser> topicUserList) {

        esTopicUserService.deleteTopicUser(tenantId, topicUserList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()));


        //移除用户的访问权限
        for (TopicUser topicUser : topicUserList) {
            String topicUserId = topicUser.getPkid();
            String meetingId = topicUser.getMeetingId();

            esMeetingService.updateAllowTopicUserId(tenantId, meetingId, topicUserId, true);

//            Weekend<MeetingDatum> meetingDatumWeekend = Weekend.of(MeetingDatum.class);
//            WeekendCriteria<MeetingDatum, Object> meetingDatumObjectWeekendCriteria = meetingDatumWeekend.weekendCriteria();
//            meetingDatumObjectWeekendCriteria.andEqualTo(MeetingDatum::getMeetingId, topicUser.getMeetingId());
            List<String> meetingDatumIds = meetingDatumService.list(new LambdaQueryWrapperX<MeetingDatum>()
                    .eq(MeetingDatum::getMeetingId, topicUser.getMeetingId())).stream().map(BaseEntity::getPkid).collect(Collectors.toList());

            for (String meetingDatumId : meetingDatumIds) {
                esMeetingDatumService.updateAllowTopicUserId(tenantId, meetingDatumId, topicUserId, true);
            }
//            Weekend<Vote> voteWeekend = Weekend.of(Vote.class);
//            WeekendCriteria<Vote, Object> voteObjectWeekendCriteria = voteWeekend.weekendCriteria();
//            voteObjectWeekendCriteria.andEqualTo(Vote::getMeetingId, topicUser.getMeetingId());
//            List<String> voteIds = voteService.findListByExample(voteWeekend).stream().map(BaseEntity::getPkid).collect(Collectors.toList());
            List<String> voteIds = voteService.list(new LambdaQueryWrapperX<Vote>()
                    .eq(Vote::getMeetingId, topicUser.getMeetingId())).stream().map(BaseEntity::getPkid).collect(Collectors.toList());

            for (String voteId : voteIds) {
                esVoteService.updateAllowTopicUserId(tenantId, voteId, topicUserId, true);
            }
        }
    }


    public void syncAssignmentToEs(String tenantId, TblAssignment assignment) {

        if (assignment == null || BaseEntity.invalidPrimaryKey(assignment.getPkid())) {
            log.error("同步任务数据到es失败，原因：任务信息为空");
            return;
        }

        TblAssignmentRelation assignmentRelation = assignmentRelationService.list(new LambdaQueryWrapperX<TblAssignmentRelation>()
                .eq(TblAssignmentRelation::getAssignmentId, assignment.getPkid())).stream().findAny().orElse(null);
        if (assignmentRelation == null) {
            log.error("同步任务数据到es失败，原因：未获取到任务关联类型，任务id={}", assignment.getPkid());
            return;
        }

        //任务未审核通过，不同步到es
        if (AssignmentStatusEnum.PENDING_APPROVAL.getValue().equals(assignment.getStatus())) {
            log.warn("同步任务数据到es失败，原因：任务处于审核状态，任务id={}", assignment.getPkid());
            return;
        }

        //只同步议题任务到ES
        //如果是会议或议题任务，则必须先同步会议
        if (AssignmentRelationTypeEnum.TOPIC.getValue().equals(assignmentRelation.getRelationType())) {
            MeetingTopic meetingTopic = meetingTopicService.getById(assignmentRelation.getRelationId());
            if (meetingTopic == null) {
                return;
            }

            EsMeetingPojo esMeetingPojo = syncMeetingToEs(tenantId, meetingTopic.getMeetingId(), false);
            if (esMeetingPojo == null) {
                log.warn("必须先同步会议数据，再同步会议议题任务。任务信息={}", JSONObject.toJSONString(assignment));
                return;
            }

            
            EsAssignmentPojo esAssignmentPojo = new EsAssignmentPojo();
            esAssignmentPojo.setMeetingId(meetingTopic.getMeetingId());
            esAssignmentPojo.setAssignmentId(assignment.getPkid());
            esAssignmentPojo.setAssignmentTitle(assignment.getTitle());
            esAssignmentPojo.setAssignmentDescription(assignment.getDescription());

            //获取任务执行人
            List<TblAssignmentNodeExecute> assignmentNodeExecuteList = assignmentNodeExecuteService.queryListByAssignmentId(assignment.getPkid());
            List<String> assignmentNodeExecuteUserIds = assignmentNodeExecuteList.stream().map(TblAssignmentNodeExecute::getExecuteUserId).collect(Collectors.toList());

            List<String> allowUserList = new ArrayList<>();
            allowUserList.add(assignment.getCreator());
            allowUserList.add(assignment.getInitiateUserId());
            allowUserList.add(assignment.getDutyUserId());
            allowUserList.addAll(assignmentNodeExecuteUserIds);
            esAssignmentPojo.setAllowUserList(allowUserList.parallelStream().filter(StrUtil::isNotBlank).collect(Collectors.toSet()));

            esAssignmentService.saveAssignment(tenantId, esAssignmentPojo);
        }





    }


    public void syncCommentHistoryToEs(String tenantId, DatumCommentData datumCommentData) {

        String meetingDatumId = datumCommentData.getMeetingDatumId();
        MeetingDatum meetingDatum = meetingDatumService.getById(meetingDatumId);
        if (meetingDatum == null) {
            return;
        }

        Datum datum = datumService.getById(meetingDatum.getDatumId());
        if (datum == null) {
            return;
        }

        EsMeetingPojo esMeetingPojo = syncMeetingToEs(tenantId, meetingDatum.getMeetingId(), false);
        if (esMeetingPojo == null) {
            log.warn("必须先同步会议数据，再同步会议资料。资料信息={}", JSONObject.toJSONString(datumCommentData));
            return;
        }

        EsCommentHistoryPojo esCommentHistoryPojo = new EsCommentHistoryPojo();
        esCommentHistoryPojo.setCommentObjectId(meetingDatumId);
        esCommentHistoryPojo.setTitle(datum.getTitle());
        esCommentHistoryPojo.setMeetingId(meetingDatum.getMeetingId());
        esCommentHistoryPojo.setCreateTime(datumCommentData.getCreateTime().getTime());
        esCommentHistoryPojo.setAllowUserList(Collections.singleton(datumCommentData.getCreator()));
        esCommentHistoryPojo.setCommentObjectType(EsCommentObjectType.meeting_datum.getValue());

        esCommentHistoryService.saveCommentHistory(tenantId, esCommentHistoryPojo);


    }


    public void syncCommentHistoryToEs(String tenantId, CommentImage commentImage) {


        String commentImageId = commentImage.getPkid();
        commentImage = commentImageService.getById(commentImageId);
        if (commentImage == null) {
            return;
        }

        EsMeetingPojo esMeetingPojo = syncMeetingToEs(tenantId, commentImage.getMeetingId(), false);
        if (esMeetingPojo == null) {
            log.warn("必须先同步会议数据，再同步图片批注。图片批注信息={}", JSONObject.toJSONString(commentImage));
            return;
        }

        EsCommentHistoryPojo esCommentHistoryPojo = new EsCommentHistoryPojo();
        esCommentHistoryPojo.setCommentObjectId(commentImageId);
        esCommentHistoryPojo.setTitle(commentImage.getName());
        esCommentHistoryPojo.setMeetingId(commentImage.getMeetingId());
        esCommentHistoryPojo.setCreateTime(commentImage.getCreateTime().getTime());
        esCommentHistoryPojo.setAllowUserList(Collections.singleton(commentImage.getCreator()));
        esCommentHistoryPojo.setCommentObjectType(EsCommentObjectType.meeting_datum_image.getValue());
        esCommentHistoryService.saveCommentHistory(tenantId, esCommentHistoryPojo);
    }


    public void syncCommentHistoryToEs(String tenantId, WhiteboardRecord whiteboardRecord) {

        EsMeetingPojo esMeetingPojo = syncMeetingToEs(tenantId, whiteboardRecord.getMeetingId(), false);
        if (esMeetingPojo == null) {
            log.warn("必须先同步会议数据，再同步电子白板。电子白板信息={}", JSONObject.toJSONString(whiteboardRecord));
            return;
        }

        EsCommentHistoryPojo esCommentHistoryPojo = new EsCommentHistoryPojo();
        esCommentHistoryPojo.setCommentObjectId(whiteboardRecord.getPkid());
        esCommentHistoryPojo.setTitle("电子白板-" + DateUtil.format(whiteboardRecord.getCreateTime(), ConstKit.DEFAULT_DATE_FORMAT_CHINESE));
        esCommentHistoryPojo.setMeetingId(whiteboardRecord.getMeetingId());
        esCommentHistoryPojo.setAllowUserList(Collections.singleton(whiteboardRecord.getCreator()));
        esCommentHistoryPojo.setCreateTime(whiteboardRecord.getCreateTime().getTime());
        esCommentHistoryPojo.setCommentObjectType(EsCommentObjectType.whiteboard.getValue());
        esCommentHistoryService.saveCommentHistory(tenantId, esCommentHistoryPojo);

    }


}
