package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.business.assignment.entity.TblAssignment;
import com.deskmedia.business.assignment.entity.TblAssignmentRelation;
import com.deskmedia.business.assignment.service.TblAssignmentNodeService;
import com.deskmedia.business.assignment.service.TblAssignmentRelationService;
import com.deskmedia.business.assignment.service.TblAssignmentService;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.mapper.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.notice.entity.Notice;
import com.deskmedia.business.notice.service.NoticeService;
import com.deskmedia.business.other.service.impl.DatumUploadService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.tasktopic.entity.TaskTopic;
import com.deskmedia.business.tasktopic.entity.TaskTopicDatum;
import com.deskmedia.business.tasktopic.entity.TaskTopicSeatsUser;
import com.deskmedia.business.tasktopic.service.TaskTopicDatumService;
import com.deskmedia.business.tasktopic.service.TaskTopicReporterService;
import com.deskmedia.business.tasktopic.service.TaskTopicSeatsUserService;
import com.deskmedia.business.tasktopic.service.TaskTopicService;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.RoleService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.business.vote.service.VoteService;
import com.deskmedia.business.workflow.entity.TblWorkflowManage;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import com.deskmedia.business.workflow.service.TblWorkflowManageService;
import com.deskmedia.business.workflow.service.TblWorkflowNodeService;
import com.deskmedia.business.workflow.service.TblWorkflowRelationService;
import com.deskmedia.dto.*;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.IUtils;
import com.deskmedia.utils.UUIDUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MeetingTopicServiceImpl extends BaseServiceImpl<MeetingTopicMapper, MeetingTopic> implements MeetingTopicService {


    @Autowired
    private MeetingTopicMapper meetingTopicMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private ExtendFieldPropertyService extendFieldPropertyService;
    @Autowired
    private ExtendFieldValueService extendFieldValueService;
    @Autowired
    private MeetingUserService meetingUserService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private ExtendFieldGroupRelationService extendFieldGroupRelationService;
    @Autowired
    private MeetingDatumPageService meetingDatumPageService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private TaskTopicSeatsUserService taskTopicSeatsUserService;
    @Autowired
    private TaskTopicReporterService taskTopicReporterService;
    @Autowired
    private TaskTopicDatumService taskTopicDatumService;
    @Autowired
    private TaskTopicService taskTopicService;
    @Autowired
    private MeetingDatumUserAccesstLimitService meetingDatumUserAccesstLimitService;
    @Autowired
    private DatumService datumService;
    @Autowired
    private FileFormatService fileFormatService;
    @Autowired
    private DatumUploadService datumUploadService;
    @Autowired
    private VoteService voteService;
    @Autowired
    private TblWorkflowRelationService tblWorkflowRelationService;
    @Autowired
    private TblAssignmentRelationService tblAssignmentRelationService;
    @Autowired
    private TblWorkflowManageService tblWorkflowManageService;
    @Autowired
    private TblWorkflowNodeService tblWorkflowNodeService;
    @Autowired
    private TblAssignmentService tblAssignmentService;
    @Autowired
    private TblAssignmentNodeService tblAssignmentNodeService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private NoticeService noticeService;
    @Autowired
    private ThreadPoolTaskExecutor slicingThreadPool;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private LogCenterService logCenterService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;
    @Value("${slicing.service.url}")
    private String slicingServiceUrl;


    @Autowired
    private RoleService roleService;

    @Override
    public MeetingTopic findProceedTmeetingtopic(String meetingId) {

        if (StrUtil.isEmpty(meetingId)) {
            return null;
        }

        return meetingTopicMapper.findProceedTmeetingtopic(meetingId);
    }

    @Override
    public List<MeetingTopic> findApiMeetingTopicByMeetingId(String meetingId) {
        return meetingTopicMapper.findApiMeetingTopicByMeetingId(meetingId);
    }

    @Override
    public List<MeetingTopic> findMeetingTopicSortByMeetingId(String meetingId) {
        return meetingTopicMapper.findMeetingTopicSortByMeetingId(meetingId);
    }


    @Override
    public void switchMeetingTopic(String meetingId, String topicId) {

        //修改所有议题状态为正常
        meetingTopicMapper.updateMeetingTopicAllStatus(MeetingTopicStatus.progress.getValue(), MeetingTopicStatus.over.getValue(), meetingId);

        //修改指定议题状态为开始
        MeetingTopic meetingTopic = meetingTopicMapper.selectById(topicId);
        meetingTopic.setStatus(MeetingTopicStatus.progress.getValue());
        updateById(meetingTopic);
    }

    @Override
    public List<MeetingTopic> findMeetingTopicByParams(MeetingTopicDTO params) {
        // 判断当前用户是否有获取议题的权限


        IPage<MeetingTopic> page = new Page<>(1, -1);
        return meetingTopicMapper.findMeetingTopicByParams(page, params);
    }


    @Override
    public void meetingTopicSort(String beforeTopicId, String afterTopicId) {
        MeetingTopic beforeTopic = super.getById(beforeTopicId);
        MeetingTopic afterTopic = super.getById(afterTopicId);

        int beforeTopicSort = beforeTopic.getSort();
        int afterTopicSort = afterTopic.getSort();

        beforeTopic.setSort(afterTopicSort);
        afterTopic.setSort(beforeTopicSort);

        super.updateById(beforeTopic);
        super.updateById(afterTopic);
    }


    @Override
    public IPage<MeetingTopic> findMeetingTopicPage(MeetingTopicDTO meetingTopicDTO, int pageNo, Integer pageSize) {
        IPage<MeetingTopic> page = new Page<>(pageNo, pageSize);
        List<MeetingTopic> list = meetingTopicMapper.findMeetingTopicByParams(page, meetingTopicDTO);
        if (CollUtil.isNotEmpty(list)) {
            Map<String, Integer> maps = meetingDatumService.findDatumCountInTopic(list.stream().map(BaseEntity::getPkid).collect(Collectors.toList()));
            list.forEach(e -> e.setDatumNum(maps.getOrDefault(e.getPkid(), 0)));
        }
        return page.setRecords(list);
    }

    @Override
    public void addDefaultTopic(String meetingId, String userId) {
/*
        MeetingTopic proceedTmeetingtopic = findProceedTmeetingtopic(meetingId);


        //如果没有议题则创建默认议题
        if (proceedTmeetingtopic == null) {

            User createUser = userService.queryById(userId);

            Date currDate = new Date();

            MeetingTopic meetingTopic = new MeetingTopic();

            meetingTopic.setMeetingId(meetingId);
            meetingTopic.setTitle("默认议题");
            meetingTopic.setTopicTypeId(defaultTopicType);
            meetingTopic.setCreateType(ConstKit.DEFAULT_TYPE_TWO);
            meetingTopic.setCreator(createUser.getPkid());
            meetingTopic.setStatus(MeetingTopicStatus.normal.getValue());
            meetingTopic.setCreateTime(currDate);
            meetingTopic.setSort(1);
            meetingTopic.setFillTime(currDate);
            meetingTopic.setRowSeat(false);

            super.save(meetingTopic);
            //得到会议议题类型
            List<ExtendFieldProperty> topicProperties = extendFieldPropertyService.findDefaultTopicTypeAttribute(null);
            for (ExtendFieldProperty extendFieldProperty : topicProperties) {
                if (meetingTopic.getPkid() == null) {
                    break;
                }
                ExtendFieldValue extendFieldValue = new ExtendFieldValue();
                extendFieldValue.setTopicId(meetingTopic.getPkid());
                extendFieldValue.setTopicPropertyId(extendFieldProperty.getPkid());
                extendFieldValueService.save(extendFieldValue);
            }
        }*/
    }

    @Override
    public void copyMeetingTopicOnly(String tempMeetingId, String newMeetingId) {

        List<MeetingTopic> meetingTopicList = meetingTopicMapper.findAllMeetingTopicByMeetingId(tempMeetingId);

        if (meetingTopicList != null) {

            //获取会议信息
            Meeting meeting = meetingService.getById(newMeetingId);

            // 当前会议最小单位是否是会议模式
            MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meeting.getPkid());
            boolean isLeastUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);

            //当前时间
            Date currDate = new Date();

            for (int i = 0, len = meetingTopicList.size(); i < len; i++) {

                MeetingTopic oldMeetingTopic = meetingTopicList.get(i);

                MeetingTopic newMeetingTopic = new MeetingTopic();
                //复制对象属性
                BeanUtils.copyProperties(oldMeetingTopic, newMeetingTopic);

                newMeetingTopic.setPkid(null);
                newMeetingTopic.setCreateTime(currDate);
                newMeetingTopic.setMeetingId(meeting.getPkid());
                newMeetingTopic.setCreator(meeting.getCreator());
                newMeetingTopic.setCreateType(ConstKit.DEFAULT_TYPE_TWO);
                // 拷贝的议题状态初始化
                // 判断最小单位是否是会议模式
                if (isLeastUnit) {
                    // 是会议模式则设置议题状态为正常
                    newMeetingTopic.setStatus(MeetingTopicStatus.regular.getValue());
                } else {
                    // 否则设置为未开始
                    newMeetingTopic.setStatus(MeetingTopicStatus.normal.getValue());
                }
                meetingTopicMapper.insert(newMeetingTopic);

                //复制议题属性
                extendFieldGroupRelationService.saveTopicExtendFieldGroupRelation(newMeetingTopic);
                extendFieldValueService.copyExtendField(oldMeetingTopic.getPkid(), newMeetingTopic.getPkid());
            }

        }
    }

    @Override
    public void copyMeetingTopicInfo(String tempMeetingId, String newMeetingId, Boolean checkUser, Boolean checkData, Boolean checkVote) {

        List<MeetingTopic> meetingTopicList = meetingTopicMapper.findAllMeetingTopicByMeetingId(tempMeetingId);


        if (meetingTopicList != null) {

            //获取会议信息
            Meeting meeting = meetingService.getById(newMeetingId);

            // 当前会议最小单位是否是会议模式
            MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meeting.getPkid());
            boolean isLeastUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);
            //当前时间
            Date currDate = new Date();

            for (int i = 0, len = meetingTopicList.size(); i < len; i++) {

                MeetingTopic oldMeetingTopic = meetingTopicList.get(i);

                MeetingTopic newMeetingTopic = new MeetingTopic();
                //复制对象属性
                BeanUtils.copyProperties(oldMeetingTopic, newMeetingTopic);

                newMeetingTopic.setPkid(null);
                newMeetingTopic.setCreateTime(currDate);
                newMeetingTopic.setMeetingId(meeting.getPkid());
                newMeetingTopic.setCreator(meeting.getCreator());
                newMeetingTopic.setCreateType(ConstKit.DEFAULT_TYPE_TWO);
                // 拷贝的议题状态初始化
                // 判断最小单位是否是会议模式
                if (isLeastUnit) {
                    // 是会议模式则设置议题状态为正常
                    newMeetingTopic.setStatus(MeetingTopicStatus.regular.getValue());
                } else {
                    // 否则设置为未开始
                    newMeetingTopic.setStatus(MeetingTopicStatus.normal.getValue());
                }
                meetingTopicMapper.insert(newMeetingTopic);

                //复制议题属性
                extendFieldGroupRelationService.saveTopicExtendFieldGroupRelation(newMeetingTopic);
                extendFieldValueService.copyExtendField(oldMeetingTopic.getPkid(), newMeetingTopic.getPkid());

                //复制参会人员
                if (checkUser) {
                    topicUserService.copyTopicUserService(newMeetingId, oldMeetingTopic.getPkid(), newMeetingTopic.getPkid());
                }

                //复制议题资料
                if (checkData) {
                    meetingDatumService.copyMeetingDatumInfo(tempMeetingId, newMeetingId, oldMeetingTopic.getPkid(), newMeetingTopic.getPkid());
                }

                // 复制投票
                if (checkVote) {
                    voteService.copyVoteInfo(tempMeetingId, newMeetingId, oldMeetingTopic.getPkid(), newMeetingTopic.getPkid());
                }
            }

        }
    }

    @Override
    public void saveTopic(MeetingTopic topic) {
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(topic.getMeetingId());
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);

        if (topic.getStatus().intValue() == MeetingTopicStatus.progress.getValue()) {
            //修改所有议题状态为正常
            meetingTopicMapper.updateMeetingTopicAllStatus(MeetingTopicStatus.progress.getValue(), MeetingTopicStatus.normal.getValue(), topic.getMeetingId());
        }

        //新增
        if (BaseEntity.invalidPrimaryKey(topic.getPkid())) {

            meetingTopicMapper.insert(topic);

            //如果最小单位是会议则 添加与会人员
            if (isMeetingUnit) {

                //根据会议ID获取参会人员 根据用户ID分组
                List<TopicUser> topicUsers = topicUserService.findTopicUserListByMeetingId(topic.getMeetingId());

                if (topicUsers != null && !topicUsers.isEmpty()) {

                    List<TopicUser> newTopicUserList = new ArrayList<>();

                    for (TopicUser topicUser : topicUsers) {

                        TopicUser newTopicUser = new TopicUser();

                        BeanUtils.copyProperties(topicUser, newTopicUser);
                        newTopicUser.setPkid(null);
                        newTopicUser.setTopicId(topic.getPkid());
                        newTopicUserList.add(newTopicUser);

                    }

                    topicUserService.saveBatch(newTopicUserList);
                }

            }
        }
        //修改
        else {
            meetingTopicMapper.updateById(topic);
        }

    }


    @Override
    public Integer findMeetingTopicMaxSort(String meetingId) {
        return meetingTopicMapper.findMeetingTopicMaxSort(meetingId);
    }


    @Override
    public void updateSortList(List<String> topicIds, Integer pageNo, Integer pageSize) {
        pageNo = (pageNo - 1) * pageSize;
        List<MeetingTopic> updateMeetingTopicArrayList = new ArrayList<MeetingTopic>();
        for (String topicId : topicIds) {
            MeetingTopic meetingTopic = new MeetingTopic();
            pageNo = pageNo + 1;
            meetingTopic.setPkid(topicId);
            meetingTopic.setSort(pageNo);
            updateMeetingTopicArrayList.add(meetingTopic);
        }
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("list", updateMeetingTopicArrayList);
        meetingTopicMapper.updateSortList(param);
    }

    @Override
    public MeetingTopic mergeTopicAndTpvalue(HttpServletRequest request, MeetingTopicDTO meetingTopicDTO) {
        MeetingTopic meetingTopic = new MeetingTopic();
        BeanUtil.copyProperties(meetingTopicDTO, meetingTopic);
        if (meetingTopic.getStatus() == null) {
            meetingTopic.setStatus(MeetingTopicStatus.normal.getValue());
        }
        User user = SystemContextHelper.getContextUser();
        Meeting meeting = meetingService.getById(meetingTopic.getMeetingId());
        String meetingName = meeting.getMeetingName();
        String title = "会议"+meetingName;
        String msg = "会议"+meetingName;
        //获取客户端默认角色
        Role role = roleService.findDefaultRoleByType(RoleType.customer.getValue());

        if (role == null) {
            throw new OtherException("未获取到默认前端角色");
        }

        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingTopic.getMeetingId());
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);

        // 之前旧的进行中的议题
        String oldTopicId = null;
        if (BaseEntity.invalidPrimaryKey(meetingTopic.getPkid())) {
            msg = "新增议题";
            title = "新增议题";
            Integer sort = meetingTopicMapper.findMeetingTopicMaxSort(meetingTopicDTO.getMeetingId());
            meetingTopic.setSort(sort);
            meetingTopic.setCreateType(ConstKit.DEFAULT_TYPE_ONE);
            meetingTopic.setRowSeat(false);
            meetingTopic.setExternalKey(UUIDUtils.getUUID());

            // 当添加议题的时候如果状态是进行中，应将原来的进行中状态转变为已结束
            if (meetingTopic.getStatus().equals(MeetingTopicStatus.progress.getValue())) {
                // 查询
                List<MeetingTopic> meetingTopics = meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                        .eq(MeetingTopic::getStatus, MeetingTopicStatus.progress.getValue())
                        .eq(MeetingTopic::getMeetingId, meetingTopic.getMeetingId()));
                // 判断进行中的议题不为空获取第一个数据的议题id值
                oldTopicId = CollectionUtil.isNotEmpty(meetingTopics) ? meetingTopics.get(0).getPkid() : null;
                // 全部把状态改为已结束
                for (MeetingTopic theTopic : meetingTopics) {
                    theTopic.setStatus(MeetingTopicStatus.over.getValue());
                    this.meetingTopicService.updateById(theTopic);
                }
            }
            // 如果是会议模式，而且添加的议题状态为未开始
            if (isMeetingUnit && MeetingTopicStatus.normal.getValue().equals(meetingTopic.getStatus())) {
                // 将改议题状态转变为正常
                meetingTopic.setStatus(MeetingTopicStatus.regular.getValue());
            }
            save(meetingTopic);
            // 查询会议下的议题
            LambdaQueryWrapperX<MeetingTopic> meetingTopicLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
            meetingTopicLambdaQueryWrapperX.eq(MeetingTopic::getMeetingId, meetingTopic.getMeetingId());
            meetingTopicLambdaQueryWrapperX.orderByAsc(MeetingTopic::getSort, BaseEntity::getCreateTime);

            //第一个议题
            MeetingTopic firstMeetingTopic = meetingTopicService.list(meetingTopicLambdaQueryWrapperX).stream().findFirst().orElse(null);

            if (firstMeetingTopic != null && !firstMeetingTopic.getPkid().equals(meetingTopic.getPkid())) {
                // 查询
                List<TopicUser> topicUsers = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                        .eq(TopicUser::getTopicId, firstMeetingTopic.getPkid())
                        .eq(TopicUser::getMeetingId, meetingTopic.getMeetingId()));
                List<TopicUser> newTopicUsers = new ArrayList<>();
                // 保存
                for (TopicUser thisUser : topicUsers) {
                    thisUser.setPkid(null);
                    thisUser.setCreator(null);
                    thisUser.setCreateTime(null);
                    thisUser.setTopicId(meetingTopic.getPkid());
                    newTopicUsers.add(thisUser);
                }
                topicUserService.saveBatch(newTopicUsers);
            } else {

                // 当删完议题重新建一个议题的时候，应该把meetingRelateUser里面的用户插入为议员
                List<MeetingUser> meetingUsers = this.meetingUserService.list(new LambdaQueryWrapperX<MeetingUser>()
                        .eq(MeetingUser::getMeetingId, meetingTopic.getMeetingId()));

                //创建一个与会人员集合用于批量新增
                List<TopicUser> topicUserList = new ArrayList<>();
                for (MeetingUser thisUser : meetingUsers) {
                    TopicUser topicUserParam = new TopicUser();
                    topicUserParam.setMeetingId(meetingTopic.getMeetingId());//会议编号
                    topicUserParam.setTopicId(meetingTopic.getPkid());//议题编号
                    topicUserParam.setUserId(thisUser.getUserId());//人员编号
                    topicUserParam.setParticipantsType(role.getPkid()); //参会人员类型暂时默认为2
                    topicUserList.add(topicUserParam);//放入list集合
                }
                /**批量新增与会人员*/
                if (CollectionUtil.isNotEmpty(topicUserList)) {
                    topicUserService.saveBatch(topicUserList);
                }
            }
            msg = msg + meetingTopic.getTitle();
            logCenterService.insertLog(request, null, user.getPkid(), LogEvent.add, LogLevel.info.getValue(), MenuEnum.MEETING_MANAGE.getPermission(), title, msg);
        } else {
            // 如果时修改操作
            MeetingTopic topic = meetingTopicService.getById(meetingTopic.getPkid());
            Integer oldStatus = topic.getStatus();
            Integer newStatus = meetingTopic.getStatus();

            // 如果状态发生了改变 并且新状态为 进行中
            if (newStatus != null && !oldStatus.equals(newStatus) && newStatus.equals(MeetingTopicStatus.progress.getValue())) {
                // 查询
                List<MeetingTopic> meetingTopics = this.meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                        .eq(MeetingTopic::getMeetingId, meetingTopic.getMeetingId())
                        .eq(MeetingTopic::getStatus, MeetingTopicStatus.progress.getValue()));
                // 判断进行中的议题不为空获取第一个数据的议题id值
                oldTopicId = CollectionUtil.isNotEmpty(meetingTopics) ? meetingTopics.get(0).getPkid() : null;
                // 全部把状态改为已结束
                for (MeetingTopic theTopic : meetingTopics) {
                    theTopic.setStatus(MeetingTopicStatus.over.getValue());
                    this.meetingTopicService.updateById(theTopic);
                }
            }
            title = "修改'" + topic.getTitle() + "'议题：";
            msg = com.deskmedia.utils.ObjectUtil.compare(meetingTopic, topic);
            logCenterService.insertLog(request, null, user.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.MEETING_MANAGE.getPermission(), title, msg);
            updateById(meetingTopic);
        }


        //拓展字段-议题
        {
            //1获取输入的拓展属性及值
            List<ExtendFieldProperty.ExtendPropertyInfo> propertyValues = Optional.ofNullable(meetingTopicDTO.getExtendPropertyInfos())
                    .orElseGet(ArrayList::new)
                    .stream()
                    .map(source -> {
                        ExtendFieldProperty.ExtendPropertyInfo target = new ExtendFieldProperty.ExtendPropertyInfo();
                        BeanUtil.copyProperties(source, target);
                        // 如果有其他字段需要映射，在这里补充逻辑
                        return target;
                    })
                    .collect(Collectors.toList());
            //3保存议题拓展字段分组关联
            extendFieldGroupRelationService.saveTopicExtendFieldGroupRelation(meetingTopic);
            //2保存拓展属性及值
            extendFieldPropertyService.saveExtendFieldValue(meetingTopic.getPkid(), propertyValues);
        }

        // 设置之前的议题id
        meetingTopic.setOldTopicId(oldTopicId);

        //添加议题的关联
        meetingTopicService.createTopicFlow(meetingTopic.getMeetingId(), meetingTopic.getPkid());

        // 返回数据
        return meetingTopic;
    }


    @Override
    public List<MeetingTopic> getSortedMeetingTopicsByMeetingId(String meetingId) {
        return meetingTopicMapper.getSortedMeetingTopicsByMeetingId(meetingId);
    }


    @Override
    public String switchTopic(String meetingId, String topicId) {
        //修改所有议题状态为正常
        meetingTopicMapper.updateMeetingTopicAllStatus(MeetingTopicStatus.progress.getValue(), MeetingTopicStatus.over.getValue(), meetingId);

        //修改指定议题状态为开始
        MeetingTopic meetingTopic = meetingTopicMapper.selectById(topicId);
        meetingTopic.setStatus(MeetingTopicStatus.progress.getValue());
        updateById(meetingTopic);
        return "修改成功";
    }

    @Override
    public void updateMeetingTopicStatus(String meetingId, String topicId, TopicStatusUpdateControlDTO controlDTO) throws OtherException {
        Boolean isRefreshTable = Optional.ofNullable(controlDTO.getIsRefreshTable()).orElse(false);
        Integer status = controlDTO.getStatus().getValue();
        String uploadUrl = controlDTO.getUploadUrl();

        try {

            //修改为进行中
            if (MeetingTopicStatus.progress.getValue().equals(status)) {

                //切换议题
                switchTopic(meetingId, topicId);
            }
            //其他状态
            else {

                //修改指定议题状态为开始
                MeetingTopic meetingTopic = meetingTopicMapper.selectById(topicId);
                meetingTopic.setStatus(status);
                updateById(meetingTopic);
            }

        } catch (Exception e) {
            throw new OtherException("修改议题状态失败", e);
        }


        //当前为议题模式，切换议题刷新桌牌
        if (isRefreshTable && StrUtil.isNotBlank(uploadUrl)) {
            MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
            if (MeetingUnitEnum.topic.equals(meetingUnitConfig)) {
                // 刷新桌牌命令
                new Thread(() -> {
                    try {
                        layoutTemplateService.refreshTablePlate(meetingId, true, controlDTO.getUploadUrl());
                    } catch (IOException e) {
                        log.error("发送TCP命令失败", e);
                    }
                }).start();
            }
        }

    }

    @Override
    public void addNewMeetingTopic(String meetingId, User creator, String tempMeetingId, Boolean checkUser, Boolean checkData, Boolean checkVote) {

        //新增默认议题
        MeetingTopic meetingTopic = new MeetingTopic();

        meetingTopic.setTitle("默认议题");
        meetingTopic.setMeetingId(meetingId);
        meetingTopic.setStatus(MeetingTopicStatus.normal.getValue());
        meetingTopic.setCreateType(ConstKit.DEFAULT_TYPE_ONE);
        meetingTopic.setCreator(creator.getPkid());
        meetingTopic.setSort(1);
        meetingTopic.setRowSeat(false);
        meetingTopic.setCreateTime(new Date());

        meetingTopicService.save(meetingTopic);


        //复制参会人员
        if (checkUser) {
            topicUserService.copyMeetingUserService(tempMeetingId, meetingId, meetingTopic.getPkid());
        }

        //复制议题资料
        if (checkData) {
            meetingDatumService.copyMeetingDatumInfo(tempMeetingId, meetingId, null, meetingTopic.getPkid());
        }

        // 复制投票
        if (checkVote) {
            voteService.copyVoteInfo(tempMeetingId, meetingId, null, meetingTopic.getPkid());
        }

    }

    public String calPermis(int limitOpt, int maxPermis) {
        String opt = "";
        //初始权限
        int initOpt = 1;
        do {
            if ((limitOpt & initOpt) == initOpt) {
                opt += ",";
            }
            initOpt *= 2;
        } while (initOpt <= maxPermis);
        return opt.substring(0, opt.length() - 1);
    }


    @Override
    public List<MeetingTopic> findAllMeetingTopicByMeetingId(String meetingId) {
        return meetingTopicMapper.findAllMeetingTopicByMeetingId(meetingId);
    }


    @Override
    public List<MeetingTopic> findTopicListByMeetingIdAndTopicId(String meetingId, List<String> topicIds) {
        return meetingTopicMapper.findMeetingTopicByMeetingIdAndTopicIdList(meetingId, topicIds);
    }

    @Override
    public void deleteByIds(Set<String> ids) {

        if (CollUtil.isEmpty(ids)) {
            return;
        }
        Set<String> noticeIds = noticeService.list(new LambdaQueryWrapperX<Notice>()
                .in(Notice::getTopicId, ids)).stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        Set<String> topicUserIds = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                .in(TopicUser::getTopicId, ids)).stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        Set<String> voteIds = voteService.list(new LambdaQueryWrapperX<Vote>()
                .in(Vote::getTopicId, ids)).stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        Set<String> meetingDatumIds = meetingDatumService.list(new LambdaQueryWrapperX<MeetingDatum>()
                .in(MeetingDatum::getTopicId, ids)).stream().map(BaseEntity::getPkid).collect(Collectors.toSet());

        //删除议题自身
        super.removeByIds(ids);
        //删除通知
        noticeService.deleteByIds(noticeIds);
        //删除参会用户
        topicUserService.deleteByIds(topicUserIds);
        //删除投票
        voteService.deleteByIds(voteIds);
        //删除资料
        meetingDatumService.deleteByIds(meetingDatumIds);
        //删除拓展字段关联及值
        extendFieldGroupRelationService.deleteExtendFieldGroupByRelationIds(new ArrayList<>(ids));

        // 循环遍历删除
        for (String meetingTopicId : ids) {
            //删除议题流程
            tblWorkflowRelationService.deleteALLByRelationId(meetingTopicId);
            //删除全部任务
            tblAssignmentRelationService.deleteAllAssignment(meetingTopicId);
        }
    }

    @Override
    public List<MeetingTopic> findMeetingTopicBytaskTopicId(String taskTopicId) {
        return meetingTopicMapper.findMeetingTopicBytaskTopicId(taskTopicId);
    }

    @Override
    public void addTopicListByTaskTopic(List<TaskTopic> taskTopics, JSONObject param) {

        //获得议题对象
        String meetingId = param.getString("meetingId");

        String uploadRoot = param.getString("uploadRoot");


        Integer sort = meetingTopicService.lambdaQuery().eq(MeetingTopic::getMeetingId, meetingId).count().intValue();


        //获取客户端默认角色
        Role role = roleService.findDefaultRoleByType(RoleType.customer.getValue());

        if (role == null) {
            throw new OtherException("未获取到默认前端角色");
        }

        boolean systemLevelSwitch = true;
        SystemParamConfig.MeetingLevelOptionConfig minimumMeetingLevel = null;
        if(systemLevelSwitch){
            SystemParamConfig.MeetingLevelConfig meetingLevelConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.MEETING_LEVEL_CONFIG), SystemParamConfig.MeetingLevelConfig.class);
            //会议/资料的最小等级
            minimumMeetingLevel = meetingLevelConfig.getLevelConfigOptinosList().stream().sorted((e1, e2) -> e2.getOptionValue().compareTo(e1.getOptionValue())).findFirst().orElse(null);
        }



        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);

        for (int k = 0; k < taskTopics.size(); k++) {

            TaskTopic taskTopic = taskTopics.get(k);

            List<String> userIds = new ArrayList<>();
            sort = (k + 1) + sort;
            String topicId = null;
            MeetingTopic meetingTopic = new MeetingTopic();
            //获得创建议题对象
            meetingTopic.setPkid(topicId);
            meetingTopic.setTitle(taskTopic.getTopicName());
            meetingTopic.setContent(taskTopic.getTopicContent());
            meetingTopic.setTaskTopicId(taskTopic.getPkid());
            meetingTopic.setMeetingId(meetingId);
            meetingTopic.setSort(sort);

            meetingTopic.setCreateType(ConstKit.DEFAULT_TYPE_ONE);
            meetingTopic.setCreator(taskTopic.getCreator());
            meetingTopic.setCreateTime(new Date());
            meetingTopic.setRowSeat(false);
            meetingTopic.setStatus(MeetingTopicStatus.normal.getValue());

            List<String> taskTopicIds = new ArrayList<>();

            taskTopicIds.add(taskTopic.getPkid());

            //获取当前用户可以查看的任务议题关联的列席人员
            List<TaskTopicSeatsUser> seatUsers = taskTopicSeatsUserService.getSeatsUserByTaskTopicIds(taskTopicIds);

            // 如果是会议模式，而且添加的议题状态为未开始
            if (isMeetingUnit && MeetingTopicStatus.normal.getValue().equals(meetingTopic.getStatus())) {
                // 将改议题状态转变为正常
                meetingTopic.setStatus(MeetingTopicStatus.regular.getValue());
            }
            meetingTopicService.save(meetingTopic);
            // 查询会议下的议题
            MeetingTopic topicTemp = new MeetingTopic();
            topicTemp.setMeetingId(param.getString("meetingId"));

            // 包括刚才新建的议题如果有2个议题
            //新增的是添加参会议题人员
            TopicUser thisTopicUser = new TopicUser();
            thisTopicUser.setMeetingId(meetingTopic.getMeetingId());

            //创建一个列席人员集合用于批量新增
            List<TopicUser> topicUserList = new ArrayList<>();
            // 如果是会议模式，将第一个议题下人员添加进来
            if (isMeetingUnit && MeetingTopicStatus.regular.getValue().equals(meetingTopic.getStatus())) {
                thisTopicUser.setMeetingId(meetingTopic.getMeetingId());
                // 当删完议题重新建一个议题的时候，应该把meetingRelateUser里面的用户插入为议员
//                MeetingUser meetingUser = new MeetingUser();
//                meetingUser.setMeetingId(meetingTopic.getMeetingId());
//                List<MeetingUser> meetingUsers = this.meetingUserService.queryListByWhere(meetingUser);
                List<MeetingUser> meetingUsers = this.meetingUserService.list(new LambdaQueryWrapperX<MeetingUser>()
                        .eq(MeetingUser::getMeetingId, meetingTopic.getMeetingId()));
                for (MeetingUser thisUser : meetingUsers) {
                    TopicUser topicUserParam = new TopicUser();
                    topicUserParam.setMeetingId(meetingTopic.getMeetingId());//会议编号
                    topicUserParam.setTopicId(meetingTopic.getPkid());//议题编号
                    topicUserParam.setUserId(thisUser.getUserId());//人员编号
                    topicUserParam.setParticipantsType(role.getPkid()); //参会人员类型暂时默认为2
                    topicUserList.add(topicUserParam);//放入list集合
                }
            } else {
                //如果是议题模式将议题下参会人员增加到参会人员
                for (TaskTopicSeatsUser thisUser : seatUsers) {
                    userIds.add(thisUser.getUserId());
                    TopicUser topicUserParam = new TopicUser();
                    topicUserParam.setMeetingId(meetingTopic.getMeetingId());//会议编号
                    topicUserParam.setTopicId(meetingTopic.getPkid());//议题编号
                    topicUserParam.setUserId(thisUser.getUserId());//人员编号
                    topicUserParam.setParticipantsType(role.getPkid()); //参会人员类型暂时默认为2
                    topicUserList.add(topicUserParam);//放入list集合
                }
            }

            /**批量新增与会人员*/
            if (CollectionUtil.isNotEmpty(topicUserList)) {
                topicUserService.saveBatch(topicUserList);
            }

            if (BaseEntity.validPrimaryKey(meetingTopic.getPkid())) {
                topicId = meetingTopic.getPkid();


                /**删除议题类型下面的议题属性值*/
                extendFieldValueService.delTPValueByTopicId(topicId);
                List<ExtendFieldValue> extendFieldValues = new ArrayList<>();

                JSONArray jsonTopicPropertyTpvalue = param.getJSONArray("tTypeValue");
                if (ObjectUtil.isNotNull(jsonTopicPropertyTpvalue)) {
                    for (int i = 0; i < jsonTopicPropertyTpvalue.size(); i++) {
                        /**得到议题类型属性对象*/
                        JSONObject jsonTopicProperty = jsonTopicPropertyTpvalue.getJSONObject(i);
                        if (jsonTopicProperty != null && jsonTopicProperty.getJSONObject("tPValue") != null) {
                            ExtendFieldValue extendFieldValue = new ExtendFieldValue();
                            /**得到议题类型属性值对象*/
                            /*JSONObject jsonTPValue = jsonTopicProperty.getJSONObject("tPValue");
                            extendFieldValue.setTopicId(topicId);
                            extendFieldValue.setTopicPropertyId(jsonTPValue.getString("tpid"));
                            if (jsonTopicProperty.getInteger("pType") != null && jsonTopicProperty.getInteger("pType") == 4) {
                                extendFieldValue.setValue(DateUtil.format(jsonTPValue.getDate("tValue"), "yyyy-MM-dd HH:mm:ss"));
                            } else {
                                extendFieldValue.setValue(jsonTPValue.getString("tValue"));
                            }
                            extendFieldValues.add(extendFieldValue);*/
                        }
                    }
                }

                if (extendFieldValues != null) {
                    extendFieldValueService.saveBatch(extendFieldValues);
                }
            }

            //将任务议题下的文件进行切图，复制到文件下
            List<TaskTopicDatum> taskTopicDatumList = taskTopicDatumService.gettaskTopicDatumsByTaskTopicId(taskTopic.getPkid());

            //如果存在任务议题文件
            if (taskTopicDatumList != null && !taskTopicDatumList.isEmpty()) {

                List<MeetingDatum> meetingDatumList = new ArrayList<>();

                Map<String, FileFormat> fileFormatMap = fileFormatService.getMapByIds(taskTopicDatumList.stream().map(TaskTopicDatum::getFileFormat).collect(Collectors.toSet()));

                for (TaskTopicDatum taskTopicDatum : taskTopicDatumList) {

                    MeetingDatum meetingDatum = new MeetingDatum();
                    Datum datum = new Datum();

                    FileFormat fileFormat = fileFormatMap.get(taskTopicDatum.getFileFormat());

                    if (minioEnabled) {
                        fileUtils.downMinioFile(uploadRoot + taskTopicDatum.getFileRealPath());
                    }


                    boolean hasPassword = Optional.ofNullable(taskTopicDatum.getHasPassword()).orElse(false);

                    //是否需要处理文件
                    boolean needProcess = !FileProcessMethodEnum.NOT_PROCESS.getValue().equals(fileFormat.getProcessMethod());
                    //判断该文件是否需要切图
                    boolean isSlicing = !hasPassword && needProcess;


                    String fileName = taskTopicDatum.getFileName();
                    String[] filePaths = taskTopicDatum.getFileInitPath().split("/");
                    String taskTopicDatumUploadFileName = filePaths[filePaths.length - 1];
                    String taskTopicDatumUploadFolder = taskTopicDatumUploadFileName.substring(0, taskTopicDatumUploadFileName.lastIndexOf("."));
                    String meetingDatumRelativePath = FilePathEnum.cut_img_path.getValue() + "/" + meetingId + "/" + taskTopicDatumUploadFolder + "/" + taskTopicDatumUploadFileName;
                    File meetingDatumFile = new File(uploadRoot + meetingDatumRelativePath);
                    if (!meetingDatumFile.getParentFile().exists()) {
                        meetingDatumFile.getParentFile().mkdirs();
                    }
                    FileUtil.copy(new File(uploadRoot.concat(taskTopicDatum.getFileInitPath())), meetingDatumFile, true);
                    //上传到minio中
                    if(minioEnabled){
                        try(FileInputStream fis = new FileInputStream(meetingDatumFile)){
                            fileUtils.saveFile(fis, meetingDatumFile.getAbsolutePath());
                        }catch (Exception e) {
                            throw new OtherException("上传文件到minio失败", e);
                        }
                    }
                    datum.setTitle(fileName);
                    datum.setUploadFileName(taskTopicDatumUploadFileName);
                    datum.setStatus(DatumStatus.normal.getValue());
                    datum.setInitPath(meetingDatumRelativePath);
                    datum.setRealPath(meetingDatumRelativePath);
                    datum.setFileFormatId(fileFormat.getPkid());
                    datum.setFileSize(taskTopicDatum.getFileSize());
                    datum.setFileExt(taskTopicDatum.getFileExt());
                    datum.setUsages(DatumUsage.common.getValue());


                    //保存文件资料
                    datumService.save(datum);
                    meetingDatum.setCatalogueId(MeetingDatumCatalogue.LEVEL_PARENT_ID);
                    meetingDatum.setMeetingId(meetingTopic.getMeetingId());
                    meetingDatum.setTopicId(meetingTopic.getPkid());
                    meetingDatum.setUpdateSourceId(null);
                    meetingDatum.setSort(1);
                    meetingDatum.setHasPassword(hasPassword);
                    meetingDatum.setTaskTopicDatumId(taskTopicDatum.getPkid());
                    meetingDatum.setAccessLimit(DatumAccessLimitEnum.All_USER.getValue());
                    if (hasPassword) {
                        meetingDatum.setProcessStatus(FileProcessStatusEnum.password.getValue());
                    } else {
                        meetingDatum.setProcessStatus(isSlicing ? FileProcessStatusEnum.croping.getValue() : FileProcessStatusEnum.decline.getValue());
                    }
                    meetingDatum.setDatumId(datum.getPkid());

                    //将此时的文件处理方式保存到数据库
                    meetingDatum.setProcessMethod(fileFormat.getProcessMethod());
                    meetingDatum.setProcessResult(0);
                    meetingDatum.setSourceViewMethod(fileFormat.getSourceViewMethod());
                    meetingDatum.setPageTurnMethod(fileFormat.getPageTurnMethod());
                    meetingDatum.setDemonstrateMode(fileFormat.getDemonstrateMode());
                    meetingDatum.setEncryptLevel(Optional.ofNullable(minimumMeetingLevel).map(SystemParamConfig.MeetingLevelOptionConfig::getOptionValue).orElse(null));

                    meetingDatumService.save(meetingDatum);


                    meetingDatum.setDatum(datum);
                    meetingDatumList.add(meetingDatum);
                }


                // 过滤出需要切图的文件
                List<MeetingDatum> needSlicingMeetingDatumList = meetingDatumList.parallelStream().filter(item -> FileProcessStatusEnum.croping.getValue().equals(item.getProcessStatus())).collect(Collectors.toList());
                meetingDatumService.meetingDatumSlicing(needSlicingMeetingDatumList);


            }


            //添加任务
            createAssignment(meetingTopic, taskTopic);
        }


    }

    /**
     * 复制文件
     *
     * @return
     * @author zhouxiong
     * @date 2020/10/19
     */
    public List<Map<String, Object>> copyTaskDatum(List<TaskTopicDatum> topicDatumList, String uploadRoot, String cutImg, MeetingTopic meetingTopic, List<String> checkPwdExtensionList, Integer datumMaxSort, List<String> userIds) {
        List<Map<String, Object>> slicingFiles = new ArrayList<>();

        topicDatumList.forEach((fileInfo) -> {
            if (minioEnabled) {
                fileUtils.downMinioFile(uploadRoot + fileInfo.getFileRealPath());
            }
            File file = new File(uploadRoot + fileInfo.getFileRealPath());
            FileFormat fileFormat = fileFormatService.findFileFormatByExtension(fileInfo.getFileExt().toLowerCase());
            DatumUploadFileDTO datumUploadFile = datumUploadService.copyTaskTopicDatum(file, meetingTopic.getMeetingId(), uploadRoot, cutImg, checkPwdExtensionList, fileInfo.getFileName(), fileInfo.getFileSize().longValue());

            //判断文件是否设置密码
            boolean hasPassword = fileInfo.getHasPassword();
            //判断该文件是否需要切图
            boolean isSlicing = FileProcessMethodEnum.NOT_PROCESS.getValue().equals(fileFormat.getProcessMethod()) && !hasPassword;

            Datum datum = new Datum();

            MeetingDatum meetingDatum = new MeetingDatum();

            String fileName = fileInfo.getFileName();


            datum.setTitle(fileName);
            datum.setStatus(DatumStatus.normal.getValue());
            datum.setInitPath(datumUploadFile.getPath());
            datum.setRealPath(datumUploadFile.getPath());
            datum.setFileFormatId(fileFormat.getPkid());
            datum.setFileSize(fileInfo.getFileSize());
            datum.setFileExt(fileInfo.getFileExt());
            datum.setMemo(fileInfo.getFileMemo());
            datum.setUsages(DatumUsage.common.getValue());
            datum.setCreator(fileInfo.getCreator());
            datum.setCreateTime(fileInfo.getCreateTime());


            //保存文件资料
            datumService.save(datum);

            meetingDatum.setMeetingId(meetingTopic.getMeetingId());
            meetingDatum.setTopicId(meetingTopic.getPkid());
            meetingDatum.setUpdateSourceId(null);
            meetingDatum.setAccessLimit(DatumAccessLimitEnum.All_USER.getValue());
            meetingDatum.setSort(datumMaxSort);
            meetingDatum.setHasPassword(hasPassword);
            meetingDatum.setTaskTopicDatumId(fileInfo.getPkid());
            if (hasPassword) {
                meetingDatum.setProcessStatus(FileProcessStatusEnum.password.getValue());
            } else {
                meetingDatum.setProcessStatus(isSlicing ? FileProcessStatusEnum.croping.getValue() : FileProcessStatusEnum.decline.getValue());
            }
            meetingDatum.setDatumId(datum.getPkid());
            meetingDatum.setEncryptLevel(5);//5默认为非密


            meetingDatumService.save(meetingDatum);

            //资料用户访问限制
            if (userIds.size() != 0) {

                List<MeetingDatumUserAccessLimit> meetingDatumUserAccessLimits = new ArrayList<>();

                for (String userId : userIds) {

                    MeetingDatumUserAccessLimit meetingDatumUserAccessLimit = new MeetingDatumUserAccessLimit();
                    meetingDatumUserAccessLimit.setMeetingDatumId(meetingDatum.getPkid());
                    meetingDatumUserAccessLimit.setUserId(userId);
                    meetingDatumUserAccessLimit.setAllowOperate(255);
                    meetingDatumUserAccessLimits.add(meetingDatumUserAccessLimit);
                }

                meetingDatumUserAccesstLimitService.saveBatch(meetingDatumUserAccessLimits);
            }


            //如果文件能被切图 则添加到切图文件列表中
            if (isSlicing) {

                //拼装切图信息
                Map<String, Object> slicingFileInfo = new HashMap<>();

                slicingFileInfo.put("meetingId", meetingTopic.getMeetingId());
                slicingFileInfo.put("meetingDatumId", meetingDatum.getPkid());
                String path = datumUploadFile.getPath();
                String[] paths = path.split("/");
                slicingFileInfo.put("fileName", paths[5]);
                slicingFileInfo.put("hasPassword", hasPassword);
                slicingFileInfo.put("isSlicing", isSlicing);


                slicingFiles.add(slicingFileInfo);
            }
            if (minioEnabled) {
                try {
                    File newFile = FileUtil.newFile(uploadRoot + fileInfo.getFileRealPath());
                    if (newFile.isFile() && newFile.exists()) {
                        newFile.delete();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        return slicingFiles;
    }


    @Override
    public MeetingTopic externalMergeTopicAndTpvalue(JSONObject params, User user) {
        String topicId = null;
        String meetingId = params.getString("meetingId");

        MeetingTopic meetingTopic = new MeetingTopic();
        meetingTopic.setPkid(params.getString("pkid"));
        meetingTopic.setTitle(params.getString("title"));
        meetingTopic.setContent(params.getString("tContent"));
        meetingTopic.setMeetingId(meetingId);
        meetingTopic.setRowSeat(params.getBoolean("rowSeat"));
        meetingTopic.setExternalKey(params.getString("topicGuid"));


        if (params.getInteger("sort") != null) {
            meetingTopic.setSort(params.getInteger("sort"));
        }
        if (params.getInteger("tStatus") != null) {
            meetingTopic.setStatus(params.getInteger("tStatus"));
        }

        //获取客户端默认角色
        Role role = roleService.findDefaultRoleByType(RoleType.customer.getValue());

        if (role == null) {
            throw new OtherException("未获取到默认前端角色");
        }

        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);

        if (BaseEntity.invalidPrimaryKey(meetingTopic.getPkid())) {
            meetingTopic.setCreateType(ConstKit.DEFAULT_TYPE_ONE);
            meetingTopic.setCreator(user.getPkid());
            meetingTopic.setRowSeat(false);

            // 当添加议题的时候如果状态是进行中，应将原来的进行中状态转变为已结束
            if (params.getInteger("tStatus") != null && params.getInteger("tStatus") == MeetingTopicStatus.progress.getValue()) {

//                MeetingTopic thisMeetingTopic = new MeetingTopic();
//                thisMeetingTopic.setStatus(MeetingTopicStatus.progress.getValue());
//                thisMeetingTopic.setMeetingId(params.getString("meetingId"));

                // 查询
//                List<MeetingTopic> meetingTopics = this.meetingTopicService.queryListByWhere(thisMeetingTopic);
                List<MeetingTopic> meetingTopics = this.meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                        .eq(MeetingTopic::getStatus, MeetingTopicStatus.progress.getValue())
                        .eq(MeetingTopic::getMeetingId, params.getString("meetingId")));
                // 全部把状态改为已结束
                for (MeetingTopic theTopic : meetingTopics) {
                    theTopic.setStatus(MeetingTopicStatus.over.getValue());
                    this.meetingTopicService.updateById(theTopic);
                }
            }
            // 如果是会议模式，而且添加的议题状态为未开始
            if (isMeetingUnit && MeetingTopicStatus.normal.getValue().equals(meetingTopic.getStatus())) {
                // 将改议题状态转变为正常
                meetingTopic.setStatus(MeetingTopicStatus.regular.getValue());
            }
            save(meetingTopic);
            // 查询会议下的议题
//            MeetingTopic topicTemp = new MeetingTopic();
//            topicTemp.setMeetingId(params.getString("meetingId"));

//            List<MeetingTopic> meetingTopicsTemp = meetingTopicService.queryListByWhere(topicTemp);
            List<MeetingTopic> meetingTopicsTemp = meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                    .eq(MeetingTopic::getMeetingId, params.getString("meetingId")));

            // 包括刚才新建的议题如果有2个议题
            if (meetingTopicsTemp != null && meetingTopicsTemp.size() > 1) {
                // 第一个议题 @yhb explain：默认按照Id排序，那么进入循环后，第一个议题就是模板，其他新增议题都从这里复制
                MeetingTopic firstTopic = meetingTopicsTemp.get(0);
                String firstTopicId = firstTopic.getPkid();
                // 新建议题的编号
                String lastTopicId = meetingTopic.getPkid();
                // 查询
//                TopicUser firstUserTemp = new TopicUser();
//                firstUserTemp.setTopicId(firstTopicId);
//                firstUserTemp.setMeetingId(params.getString("meetingId"));
//                List<TopicUser> topicUsers = topicUserService.queryListByWhere(firstUserTemp);
                List<TopicUser> topicUsers = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                        .eq(TopicUser::getTopicId, firstTopicId)
                        .eq(TopicUser::getMeetingId, params.getString("meetingId")));
                List<TopicUser> newTopicUsers = new ArrayList<>();
                // 保存
                for (TopicUser thisUser : topicUsers) {
                    thisUser.setTopicId(lastTopicId);
                    thisUser.setPkid(null);
                    newTopicUsers.add(thisUser);
                }
                topicUserService.saveBatch(newTopicUsers);
            } else {
                //新增的是添加参会议题人员
                TopicUser thisTopicUser = new TopicUser();
                thisTopicUser.setMeetingId(meetingTopic.getMeetingId());

                // 当删完议题重新建一个议题的时候，应该把meetingRelateUser里面的用户插入为议员
//                MeetingUser meetingUser = new MeetingUser();
//                meetingUser.setMeetingId(meetingTopic.getMeetingId());
//                List<MeetingUser> meetingUsers = this.meetingUserService.queryListByWhere(meetingUser);
                List<MeetingUser> meetingUsers = this.meetingUserService.list(new LambdaQueryWrapperX<MeetingUser>()
                        .eq(MeetingUser::getMeetingId, meetingTopic.getMeetingId()));

                //创建一个与会人员集合用于批量新增
                List<TopicUser> topicUserList = new ArrayList<>();
                for (MeetingUser thisUser : meetingUsers) {
                    TopicUser topicUserParam = new TopicUser();
                    topicUserParam.setMeetingId(meetingTopic.getMeetingId());//会议编号
                    topicUserParam.setTopicId(meetingTopic.getPkid());//议题编号
                    topicUserParam.setUserId(thisUser.getUserId());//人员编号
                    topicUserParam.setParticipantsType(role.getPkid()); //参会人员类型暂时默认为2
                    topicUserList.add(topicUserParam);//放入list集合
                }
                /**批量新增与会人员*/
                if (CollectionUtil.isNotEmpty(topicUserList)) {
                    topicUserService.saveBatch(topicUserList);
                }
            }

        } else {
            // 如果时修改操作
            MeetingTopic topic = meetingTopicService.getById(params.getString("pkid"));
            Integer oldStatus = topic.getStatus();
            Integer newStatus = params.getInteger("tStatus");

            // 如果状态发生了改变 并且新状态为 进行中
            if (newStatus != null && !oldStatus.equals(newStatus) && newStatus == MeetingTopicStatus.progress.getValue()) {
//                MeetingTopic thisMeetingTopic = new MeetingTopic();
//                thisMeetingTopic.setStatus(MeetingTopicStatus.progress.getValue());
//                thisMeetingTopic.setMeetingId(params.getString("meetingId"));
                // 查询
//                List<MeetingTopic> meetingTopics = this.meetingTopicService.queryListByWhere(thisMeetingTopic);
                List<MeetingTopic> meetingTopics = this.meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                        .eq(MeetingTopic::getMeetingId, params.getString("meetingId"))
                        .eq(MeetingTopic::getStatus, MeetingTopicStatus.progress.getValue()));
                // 全部把状态改为已结束
                for (MeetingTopic theTopic : meetingTopics) {
                    theTopic.setStatus(MeetingTopicStatus.over.getValue());
                    this.meetingTopicService.updateById(theTopic);
                }
            }
            updateById(meetingTopic);
        }
        if (BaseEntity.validPrimaryKey(meetingTopic.getPkid())) {
            topicId = meetingTopic.getPkid();
            /**删除议题类型下面的议题属性值*/
            extendFieldValueService.delTPValueByTopicId(topicId);
            List<ExtendFieldValue> extendFieldValues = new ArrayList<>();

            JSONArray jsonTopicPropertyTpvalue = params.getJSONArray("tTypeValue");
            if (ObjectUtil.isNotNull(jsonTopicPropertyTpvalue)) {
                for (int i = 0; i < jsonTopicPropertyTpvalue.size(); i++) {
                    /**得到议题类型属性对象*/
                    JSONObject jsonTopicProperty = jsonTopicPropertyTpvalue.getJSONObject(i);
                    if (jsonTopicProperty != null && jsonTopicProperty.getJSONObject("tPValue") != null) {
                        ExtendFieldValue extendFieldValue = new ExtendFieldValue();
                        /**得到议题类型属性值对象*/
                        /*JSONObject jsonTPValue = jsonTopicProperty.getJSONObject("tPValue");
                        extendFieldValue.setTopicId(topicId);
                        extendFieldValue.setTopicPropertyId(jsonTPValue.getString("tpid"));
                        if (jsonTopicProperty.getInteger("pType") != null && jsonTopicProperty.getInteger("pType") == 4) {
                            extendFieldValue.setValue(DateUtil.format(jsonTPValue.getDate("tValue"), "yyyy-MM-dd HH:mm:ss"));
                        } else {
                            extendFieldValue.setValue(jsonTPValue.getString("tValue"));
                        }
                        extendFieldValues.add(extendFieldValue);*/
                    }
                }
            }

            if (extendFieldValues != null) {
                extendFieldValueService.saveBatch(extendFieldValues);
            }
        }
        return meetingTopic;
    }

    @Override
    public MeetingTopic createExternalMeetingTopic(JSONObject params, User currUser) {
        //接入对方会议id
        String meetingGuid = params.getString("meetingGuid");
        //接入对方议题id
        String topicGuid = params.getString("topicGuid");
        //议题名称
        String topicName = params.getString("topicName");
        //议题内容
        String content = params.getString("content");
        //席媒会议id
        String meetingId = null;

        //对传入参数进行判断
        if (meetingGuid != null && !meetingGuid.equals("")) {
            Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, meetingGuid));
            if (meeting == null) {
                throw new OtherException("未查询到相应会议id的会议！");
            }
            meetingId = meeting.getPkid();
        } else {
            throw new OtherException("会议id不能为空！");
        }
        if (StrUtil.isBlank(topicGuid)) {
            throw new OtherException("议题id不能为空！");
        }

        if (topicName == null || topicName.equals("")) {
            throw new OtherException("议题名称不能为空！");
        } else if (topicName.length() > 150) {
            throw new OtherException("议题名称最多150字！");
        }

        //对应议题名称的验证规则
        String htmlStr = "<(?=p|P|div|DIV|a|A|h|H|br|BR)";
        String specialStr1 = "[\"\\\\/']";
        String specialStr2 = "[“”‘\\\\/]";
        String labelString = "[\\uD83C|\\uD83D|\\uD83E][\\uDC00-\\uDFFF][\\u200D|\\uFE0F]|[\\uD83C|\\uD83D|\\uD83E][\\uDC00-\\uDFFF]|[0-9|*|#]\\uFE0F\\u20E3|[0-9|#]\\u20E3|[\\u203C-\\u3299]\\uFE0F\\u200D|[\\u203C-\\u3299]\\uFE0F|[\\u2122-\\u2B55]|\\u303D|\\u3030";
        if (Pattern.compile(htmlStr).matcher(topicName).find()) {
            throw new OtherException("禁止包含网页的特殊字符标签！");
        } else if (Pattern.compile(specialStr1).matcher(topicName).find() || Pattern.compile(specialStr2).matcher(topicName).find()) {
            throw new OtherException("禁止包含特殊字符！");
        } else if (Pattern.compile(labelString).matcher(topicName).find() || (StringUtils.isNotEmpty(content) && Pattern.compile(labelString).matcher(content).find())) {
            throw new OtherException("禁止输入表情符号！");
        }


        MeetingTopic meetingTopic = meetingTopicService.lambdaQuery().eq(MeetingTopic::getExternalKey, topicGuid).list().stream().findFirst().orElseGet(MeetingTopic::new);

        //新议题，则获取议题排序
        Integer topicSort = meetingTopic.getSort();
        if (BaseEntity.invalidPrimaryKey(meetingTopic.getPkid())) {
            topicSort = this.findMeetingTopicMaxSort(meetingId);
        }

        meetingTopic.setTitle(topicName);
        meetingTopic.setContent(content);
        meetingTopic.setMeetingId(meetingId);
        meetingTopic.setRowSeat(Optional.ofNullable(meetingTopic.getRowSeat()).orElse(false));
        meetingTopic.setExternalKey(topicGuid);
        meetingTopic.setSort(topicSort);
        meetingTopic.setCreateType(1);
        meetingTopic.setStatus(Optional.ofNullable(meetingTopic.getStatus()).orElse(MeetingTopicStatus.regular.getValue()));
        super.saveOrUpdate(meetingTopic);

        return meetingTopic;
    }



    @Override
    public List<MeetingTopic> findMeetingTopicByIds(List<String> topicIds) {

        if (CollUtil.isEmpty(topicIds)) {
            return new ArrayList<>();
        }

        return meetingTopicMapper.findMeetingTopicByIds(topicIds);
    }


    @Override
    public void updateMeetingTopicStatusByIds(List<String> meetingTopicIds, MeetingTopicStatus status) {
        meetingTopicMapper.updateMeetingTopicStatusByIds(meetingTopicIds, status);
    }

    private void createAssignment(MeetingTopic meetingTopic, TaskTopic taskTopic) {
        JSONObject params = new JSONObject();
        String taskTopicId = taskTopic.getPkid();
//        TblAssignmentRelation tblAssignmentRelation = TblAssignmentRelation.builder()
//                .relationType(AssignmentRelationTypeEnum.TASK_TOPIC.getValue())
//                .relationId(taskTopicId)
//                .build();
//        List<TblAssignmentRelation> relations = tblAssignmentRelationService.queryListByWhere(tblAssignmentRelation);
        List<TblAssignmentRelation> relations = tblAssignmentRelationService.list(new LambdaQueryWrapperX<TblAssignmentRelation>()
                .eq(TblAssignmentRelation::getRelationId, taskTopicId)
                .eq(TblAssignmentRelation::getRelationType, AssignmentRelationTypeEnum.TASK_TOPIC.getValue()));
        if (CollectionUtil.isNotEmpty(relations)) {
            for (TblAssignmentRelation relation : relations) {
                String assignmentId = relation.getAssignmentId();
                TblAssignment tblAssignment = tblAssignmentService.getById(assignmentId);
                params.put("type", tblAssignment.getType());
                params.put("title", tblAssignment.getTitle());
                params.put("status", tblAssignment.getStatus());
                params.put("description", tblAssignment.getDescription());
                params.put("completionRate", tblAssignment.getCompletionRate());
                params.put("initiateUserId", tblAssignment.getInitiateUserId());
                params.put("dutyUserId", tblAssignment.getDutyUserId());
                params.put("startTime", tblAssignment.getStartTime());
                params.put("relationId", meetingTopic.getPkid());
                params.put("relationType", AssignmentRelationTypeEnum.TOPIC.getValue());
                List<String> userIds = tblAssignmentNodeService.getAssignmentNodeUser(assignmentId);
                JSONArray array = JSONArray.parseArray(JSON.toJSONString(userIds));
                params.put("execUserIds", array);
                tblAssignmentService.addTblAssignment(params);
            }
        }
    }

    @Override
    public void createTopicFlow(String meetingId, String topicId) {
        Meeting templateMeeting = meetingService.getById(meetingId);
//        TblWorkflowRelation tblWorkflowRelation = TblWorkflowRelation.builder()
//                .relationType(WorkflowRelationTypeEnum.MEETING_TEMPLATE_ID.getValue())
//                .relationId(templateMeeting.getMeetingTemplateId())
//                .build();
//        List<TblWorkflowRelation> list = tblWorkflowRelationService.queryListByWhere(tblWorkflowRelation);
        List<TblWorkflowRelation> list = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                .eq(TblWorkflowRelation::getRelationId, templateMeeting.getMeetingTemplateId())
                .eq(TblWorkflowRelation::getRelationType, WorkflowRelationTypeEnum.MEETING_TEMPLATE_ID.getValue()));
        if (CollectionUtil.isNotEmpty(list)) {
            String workflowId = null;
            for (TblWorkflowRelation relation : list) {
                TblWorkflowManage tblWorkflowManage = tblWorkflowManageService.getById(relation.getWorkflowId());
                if (tblWorkflowManage.getWorkflowType().equals(WorkflowTypeEnum.TASK_PROCESS.getValue())) {
//                    TblWorkflowNode tblWorkflowNode = TblWorkflowNode.builder()
//                            .workflowId(tblWorkflowManage.getPkid())
//                            .build();
//                    List<TblWorkflowNode> workflowNodes = tblWorkflowNodeService.queryListByWhere(tblWorkflowNode);
                    List<TblWorkflowNode> workflowNodes = tblWorkflowNodeService.list(new LambdaQueryWrapperX<TblWorkflowNode>()
                            .eq(TblWorkflowNode::getWorkflowId, tblWorkflowManage.getPkid()));
                    tblWorkflowManage.setPkid(null);
                    tblWorkflowManage.setCreateTime(null);
                    tblWorkflowManage.setUpdateTime(null);
                    tblWorkflowManage.setIsWorkflowTemplate(false);
                    workflowId = tblWorkflowManageService.insertAllWorkflowRelation(tblWorkflowManage, workflowNodes);

                    TblWorkflowRelation workflowRelation = TblWorkflowRelation.builder()
                            .workflowId(workflowId)
                            .relationId(topicId)
                            .relationType(WorkflowRelationTypeEnum.TOPIC_ID.getValue())
                            .build();
                    tblWorkflowRelationService.save(workflowRelation);
                }
            }
        }
    }


    @Override
    public MeetingTopic createDefaultMeetingTopic(Meeting meeting) {

        MeetingTopic meetingTopic = new MeetingTopic();
        meetingTopic.setTitle("默认议题");
        meetingTopic.setMeetingId(meeting.getPkid());
        meetingTopic.setStatus(MeetingTopicStatus.normal.getValue());
        meetingTopic.setCreateType(ConstKit.DEFAULT_TYPE_ONE);
        meetingTopic.setSort(1);
        meetingTopic.setRowSeat(false);
        meetingTopicService.save(meetingTopic);

        return meetingTopic;
    }

    /**
     * 1、如果有会议操作权限则有所有议题的操作权限
     * 2、如果是议题的创建人或修改人，则有操作议题的权限
     * 防止查询的会议id中有没权限操作的会议。
     *
     * @param topicIds
     * @return
     */
    @Override
    public Boolean validateUserTopicOperationPermission(Set<String> topicIds) {
        if (CollectionUtil.isEmpty(topicIds)) {
            return false;
        }
        // 获取所有议题
        List<MeetingTopic> meetingTopics = super.listByIds(topicIds);
        // 获取议题关联的会议id
        Set<String> meetingIds = meetingTopics.stream().map(MeetingTopic::getMeetingId).collect(Collectors.toSet());
        // 如果有会议操作权限则返回true
        if (meetingService.validateUserMeetingOperationPermission(meetingIds)) {
            return true;
        }
        // 如果没有会议操作权限，则判断是否是议题的创建者或修改人，如果是则返回true
        User user = SystemContextHelper.getContextUser();
        List<MeetingTopic> creatorMeetingTopics = meetingTopics.stream().filter(item -> user.getPkid().equals(item.getCreator()) || user.getPkid().equals(item.getUpdater())).collect(Collectors.toList());
        return creatorMeetingTopics.size() == meetingTopics.size();
    }

    @Override
    public Boolean validateUserAttendTopicPermission(Set<String> topicIds) {
        if (CollectionUtil.isEmpty(topicIds)) {
            return false;
        }
        User user = SystemContextHelper.getContextUser();
        List<MeetingTopic> meetingTopics = meetingTopicMapper.getUserAttendTopicList(topicIds, user.getPkid());
        return meetingTopics.size() == topicIds.size();
    }


    @Override
    public List<String> delMeetingTopicLog(JSONObject params) {
        String title = "";
        List<Object> meetingTopicIds = params.getObject("meetingTopicIds", List.class);

        Integer meetingID = params.getInteger("meetingID");
        List<MeetingTopic> meetingTopicList = new ArrayList<>();
        for (Object o: meetingTopicIds) {
            MeetingTopic meetingTopic = meetingTopicService.getById((String)o);
            meetingTopicList.add(meetingTopic);
        }
        String collect = meetingTopicList.stream().map(meetingTopic -> meetingTopic.getTitle()).collect(Collectors.joining(","));

        String detailedLog = "<br/>在"+ meetingService.getById(meetingID).getMeetingName()+"("+paramConfigSystemService.getMeetingEncryptName(meetingService.getById(meetingID).getEncryptLevel())+")"+ "会议,删除了议题:"+collect;

        List<String> list = new ArrayList<>();
        title = "删除议题";
        String data = detailedLog.toString();
        list.add(title);
        list.add(data);
        return list;
    }

    public List<String> delTopicLog(JSONObject params) {
        StringBuffer detailedLog = new StringBuffer("议题名称：");
        String deleteId = params.getString("deleteId");
        if (StrUtil.isEmpty(deleteId)) {
            throw new OtherException("请选择需要删除项！");
        }
        String[] deleteIdArray = deleteId.split(",");
        Set<String> meetingTopicIds = new HashSet<>();
        Collections.addAll(meetingTopicIds, deleteIdArray);
        // 循环判断要删除的编号，若有话题正在讨论就是非法删除操作
        for (String id : meetingTopicIds) {
            // 判空
            if (StrUtil.isEmpty(id)) {
                continue;
            }
            // 查询
            MeetingTopic meetingTopic = this.meetingTopicService.getById(id);
            detailedLog.append(meetingTopic.getTitle() + ",");
        }
        List<String> list = new ArrayList<>();
        String title = "删除议题";
        String data = detailedLog.deleteCharAt(detailedLog.length()-1).toString().toString();
        list.add(title);
        list.add(data);
        return list;
    }

    public List<String> meetingUserSaveLog(JSONObject params) {
        String userIds = params.getString("userIds");
        List<String> userList = IUtils.converStringToList(userIds);
        List<User> users = userService.findUserListByUserIds(userList);
        String names = users.stream()
                .map(User::getUserName)
                .collect(Collectors.joining(","));
        List<String> list = new ArrayList<>();
        String title = "添加参会人员";
        String data = "添加参会人员"+names;
        list.add(title);
        list.add(data);
        return list;
    }
}
