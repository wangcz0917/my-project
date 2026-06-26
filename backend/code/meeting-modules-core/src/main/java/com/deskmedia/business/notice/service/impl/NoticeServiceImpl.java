package com.deskmedia.business.notice.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.mapper.TopicUserMapper;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.node.mapper.NodeMapper;
import com.deskmedia.business.notice.entity.Notice;
import com.deskmedia.business.notice.entity.NoticeSendee;
import com.deskmedia.business.notice.mapper.NoticeMapper;
import com.deskmedia.business.notice.mapper.NoticeSendeeMapper;
import com.deskmedia.business.notice.service.NoticeSendeeService;
import com.deskmedia.business.notice.service.NoticeService;
import com.deskmedia.business.other.service.impl.AliyunCallService;
import com.deskmedia.business.other.service.impl.AliyunSmsService;
import com.deskmedia.business.other.service.impl.EmailService;
import com.deskmedia.business.other.service.impl.MessageNoticeService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.entity.UserDetail;
import com.deskmedia.business.user.mapper.UserMapper;
import com.deskmedia.business.user.service.UserDetailService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import com.deskmedia.business.workflow.service.TblWorkflowApprovalService;
import com.deskmedia.enumer.*;
import com.deskmedia.utils.DateUtil;
import com.deskmedia.utils.EnumInfoUtils;
import com.deskmedia.utils.ObjectUtil;
import com.deskmedia.wechat.message.WechatTemplateMessageService;


import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class NoticeServiceImpl extends BaseServiceImpl<NoticeMapper, Notice> implements NoticeService {

    private static final Logger log = LoggerFactory.getLogger(NoticeServiceImpl.class);

    @Autowired
    private NodeMapper nodeMapper;

    @Autowired
    private NoticeMapper noticeMapper;

    @Autowired
    private NoticeSendeeService noticeSendeeService;

    @Autowired
    private TopicUserMapper topicUserMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NoticeSendeeMapper noticeSendeeMapper;

    @Autowired
    private MeetingService meetingService;
    @Autowired
    private AliyunSmsService aliyunSmsService;
    @Autowired
    private AliyunCallService aliyunCallService;
    @Autowired
    private EmailService emailService;
    @Autowired
    private WechatTemplateMessageService wechatTemplateMessageService;
    @Autowired
    private MessageNoticeService messageNoticeService;

    //    @Autowired
//    private MeetingAuditRecordService meetingAuditRecordService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private UserDetailService userDetailService;
//    @Autowired
//    private MeetingAppointService meetingAppointService;

    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private UserService userService;
    @Autowired
    private TblWorkflowApprovalService tblWorkflowApprovalService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Override
    public IPage<Notice> findNoticePage(int pageNo, int pageSize, Map<String, Object> params) {
        IPage<Notice> page = new Page<>(pageNo, pageSize);
        return noticeMapper.findListByParams(page, params);
    }

    @Override
    public void deleteByIds(Set<String> noticeIds) {
        if (CollectionUtil.isEmpty(noticeIds)) {
            return;
        }

        super.removeByIds(noticeIds);
//        noticeSendeeService.deleteByFieldValues(NoticeSendee.Fields.noticeId, noticeIds);
        noticeSendeeService.remove(new LambdaQueryWrapperX<NoticeSendee>()
                .inIfPresent(NoticeSendee::getNoticeId, noticeIds));
    }

    @Override
    public void saveNotice(String meetingId, String meetingTopicId, Integer sort, String title, Integer receiverType, User create, String content, List<String> userChecked) {
        Date currDate = new Date();
        Notice notice = new Notice();
        notice.setCreator(create.getPkid());
        notice.setContent(StringUtils.isEmpty(content) ? title : content);
        notice.setMeetingId(meetingId);
        notice.setTitle(title);
        notice.setStatus(NoticeStatus.send.getValue());
        notice.setSort(sort);
        notice.setReceiverType(receiverType);
        // 使用扩展字段通知公告存放议题id
        notice.setExt1(String.valueOf(meetingTopicId));
        //设置默认通知类型
        notice.setType(NoticeType.meeting.value);
        super.save(notice);

        ArrayList<NoticeSendee> noticeSendeeList = new ArrayList<>();
        if (notice.getReceiverType() == ConstKit.DEFAULT_TYPE_ONE) {
            Set<User> userList = new HashSet();
            List<TopicUser> topicUserList = topicUserMapper.findTopicUserByMeetingIdAndTopicIdAndUserId(meetingId, meetingTopicId, null);
            topicUserList.forEach(topicUser -> {

                NoticeSendee noticeSendee = new NoticeSendee();
                noticeSendee.setReceiverId(topicUser.getUserId());
                noticeSendee.setNoticeId(notice.getPkid());
                noticeSendee.setIsRead(false);
                noticeSendeeList.add(noticeSendee);
                userList.add(topicUser.getUser());

            });
        } else if (notice.getReceiverType() == ConstKit.DEFAULT_TYPE_TWO) {
            if (userChecked.size() > 0) {
                userChecked.forEach(userID -> {
                    NoticeSendee noticeSendee = new NoticeSendee();
                    noticeSendee.setReceiverId(userID);
                    noticeSendee.setNoticeId(notice.getPkid());
                    noticeSendee.setIsRead(false);
                    noticeSendeeList.add(noticeSendee);
                });
            }
        }
        if (noticeSendeeList.size() > 0) {
            noticeSendeeService.saveBatch(noticeSendeeList);
        }
    }

    @Override
    public List<Notice> findUserNoticeByMeetingIdandType(String meetingId, Integer type) {
        return noticeMapper.findUserNoticeByMeetingIdandType(meetingId, type);
    }


    @Override
    public List<Notice> findUserNoticeByMeetingId(String userId, String meetingId, String topicId, Integer[] noticeTypes) {
        IPage<Notice> page = new Page<>(0, -1);
        //查询议题下的通知
        return noticeMapper.findUserNoticeByMeetingId(page, userId, meetingId, topicId, noticeTypes).getRecords();
    }

    @Override
    public IPage<Notice> findUserNoticeByMeetingId(String userId, String meetingId, String topicId, Integer pageNo, Integer pageSize, Integer[] noticeTypes) {

        //查询议题下的通知
        IPage<Notice> page = new Page<>(pageNo, pageSize);
        return noticeMapper.findUserNoticeByMeetingId(page, userId, meetingId, topicId, noticeTypes);
    }

    /**
     * 获取最小单位为议题模式下的议题id
     * 因为通知公告中的议题id使用的是扩展字段（Ext1），所以返回的类型是String
     *
     * @param meetingId
     * @return java.lang.String
     * @author YangAoDi
     * @date 0019/12/19 17:19:59
     */
    public String getLeastunitTopicId(String meetingId) {

        //获取会议单位
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
        boolean isTopicUnit = MeetingUnitEnum.topic.equals(meetingUnitConfig);

        String topicId = null;
        //判断不为空
        //如果是议题模式把人员中的议题id赋值到topicId 会议室模式为空
        if (isTopicUnit) {
            // 查找正在进行的议题
            MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
            // 判断到得到议题id不等于null则转换String类型
            topicId = String.valueOf(meetingTopic != null ? meetingTopic.getPkid() : "");
        }
        return topicId;
    }


    @Override
    public Integer findNoticeMaxSort(String meetingId) {
        return noticeMapper.findNoticeMaxSort(meetingId);
    }

    @Override
    public Notice getLastMeetingNotice(Notice notice) {
        return noticeMapper.getLastMeetingNotice(notice);
    }

    @Override
    public void sendTeaRoomNotice(String meetingId, String meetingTopicId, String content, String[] userIds) {


        Integer noticeMaxSort = noticeMapper.findNoticeMaxSort(meetingId);

        Date currDate = new Date();

        Notice notice = new Notice();
        notice.setContent(content);
        notice.setMeetingId(meetingId);
        notice.setTitle("通知");
        notice.setStatus(NoticeStatus.send.getValue());
        notice.setSort(noticeMaxSort);
        notice.setReceiverType(NoticeReceiverType.SelectedUser.getValue());
        // 使用扩展字段通知公告存放议题id
        notice.setExt1(String.valueOf(meetingTopicId));
        //设置默认通知类型
        notice.setType(NoticeType.meeting.value);

        super.save(notice);


        List<NoticeSendee> noticeSendees = new ArrayList<>();

        //接收人员
        for (String userId : userIds) {

            NoticeSendee noticeSendee = new NoticeSendee();
            noticeSendee.setNoticeId(notice.getPkid());
            noticeSendee.setReceiverId(userId);
            noticeSendee.setIsRead(false);

            noticeSendees.add(noticeSendee);
        }


        noticeSendeeService.saveBatch(noticeSendees);

    }


    @Override
    public Notice findClientNoticeDetailByNoticeId(String noticeId) {
        return noticeMapper.findClientNoticeDetailByNoticeId(noticeId);
    }

    @Override
    public void updateNoticeClassifyRead(String userId, List<Integer> noticeTypes) {
        noticeMapper.updateNoticeClassifyRead(userId, noticeTypes);
    }


    @Override
    public Notice getGeneratorNoticeInfo(Meeting meeting, String currentUserId, NoticeType noticeType) {


        Integer noticeMaxSort = this.findNoticeMaxSort(meeting.getPkid());
        //会议发起人
        User meetingOriginatorUser = userMapper.selectById(meeting.getOriginator());
        //会议创建人
        User meetingCreatorUser = userMapper.selectById(meeting.getCreator());

        //设置通知基本信息
        Notice notice = new Notice();
        notice.setMeetingId(meeting.getPkid());
        notice.setStatus(NoticeStatus.send.getValue());
        notice.setSort(noticeMaxSort);
        notice.setIsRead(false);
        notice.setCreator(currentUserId);
        notice.setType(noticeType.value);
        notice.setReceiverType(NoticeReceiverType.SelectedUser.getValue());


        //通知接收人
        List<User> noticeReceiveUsers = new ArrayList<>();
        //通知接收信息
        List<NoticeSendee> noticeSendees = new ArrayList<>();


        //按照事件类型设置通知信息
        switch (noticeType) {

            case meeting: {
                notice.setTitle("会议通知");
                notice.setContent(MessageFormat.format("您好，{0}发起的名为\"{1}\"会议，将在:{2} 开始，请注意时间安排。",
                        meetingOriginatorUser == null ? "" : meetingOriginatorUser.getUserName(), meeting.getMeetingName(), DateUtil.dateFormat(meeting.getOpenTime(), DateUtil.yyyyMMdd_HHmmss)));
                //获取通知人
                noticeReceiveUsers = topicUserService.findDistinctSimpleAttendUserInfoByMeetingId(meeting.getPkid()).stream().filter(topicUser -> topicUser.getUser() != null).map(TopicUser::getUser).collect(Collectors.toList());
                notice.setType(NoticeType.meetingStart.value);
                break;
            }
            case waitAudit: {
                notice.setTitle("会议待审核");
                notice.setContent(MessageFormat.format(
                        "您好，{0}发起的会议\"{1}\"，请尽快审核",
                        meetingOriginatorUser == null ? "" : meetingOriginatorUser.getUserName(),
                        meeting.getMeetingName()));
                //获取通知人
                //noticeReceiveUsers = meetingAuditRecordService.findAuditUsers(meeting.getPkid(), MeetingAuditStatus.wait.getValue());
                break;
            }
            case passAudit: {

                //获取最大级别的审核记录
                //MeetingAuditRecord meetingAuditRecord = Optional.ofNullable(CollectionUtils.lastElement(meetingAuditRecordService.findMeetingAuditRecord(meeting.getPkid(), MapUtil.of("status", MeetingAuditStatus.pass.getValue())))).orElseGet(MeetingAuditRecord::new);

                notice.setTitle("会议审核通过");
                notice.setContent(MessageFormat.format("您好，您发起的会议\"{0}\"，审核已通过，审核备注：{1}", meeting.getMeetingName(), null));

                if (null != meetingCreatorUser) {
                    //获取通知人
                    noticeReceiveUsers = Collections.singletonList(meetingCreatorUser);
                }
                break;
            }
            case noPassAudit: {

                //获取最大级别的审核记录
                //MeetingAuditRecord meetingAuditRecord = Optional.ofNullable(CollectionUtils.lastElement(meetingAuditRecordService.findMeetingAuditRecord(meeting.getPkid(), MapUtil.of("status", MeetingAuditStatus.notPass.getValue())))).orElseGet(MeetingAuditRecord::new);

                notice.setTitle("会议审核拒绝");
                notice.setContent(MessageFormat.format("您好，您发起的会议\"{0}\"，审核被拒绝，审核备注：{1}", meeting.getMeetingName(), null));

                if (null != meetingCreatorUser) {
                    //获取通知人
                    noticeReceiveUsers = Collections.singletonList(meetingCreatorUser);
                }
                break;
            }
            case meetingCancel: {
                notice.setTitle("会议取消");
                notice.setContent(MessageFormat.format("您好，会议\"{0}\"，已被取消", meeting.getMeetingName()));

                //发送给参会人和审核人
                noticeReceiveUsers.addAll(topicUserService.findDistinctSimpleAttendUserInfoByMeetingId(meeting.getPkid()).stream().filter(topicUser -> topicUser.getUser() != null).map(TopicUser::getUser).collect(Collectors.toList()));
                //noticeReceiveUsers.addAll(meetingAuditRecordService.findAuditUsers(meeting.getPkid(), MeetingAuditStatus.cancel.getValue()));

                //审核人参会情况下，通知人员会重复(tnoticesendee通知-收件人关联表中会重复)
                noticeReceiveUsers = noticeReceiveUsers.stream().collect(
                        Collectors.collectingAndThen(
                                Collectors.toCollection(
                                        () -> new TreeSet<>(Comparator.comparing(User::getPkid))
                                ), ArrayList::new)
                );

                break;
            }
            default: {
                notice.setTitle("会议通知");
                notice.setContent("会议通知");
            }
        }

        //辅助去重
        Set<String> existingUserIds = new HashSet<>();
        noticeReceiveUsers.add(meetingCreatorUser);
        noticeReceiveUsers.add(meetingOriginatorUser);
        noticeReceiveUsers = noticeReceiveUsers.stream().filter(e -> e != null && existingUserIds.add(e.getPkid())).collect(Collectors.toList());

        //创建通知接收信息
        if (!CollectionUtils.isEmpty(noticeReceiveUsers)) {

            for (User noticeReceiveUser : noticeReceiveUsers) {
                NoticeSendee noticeSendee = new NoticeSendee();
                noticeSendee.setReceiverId(noticeReceiveUser.getPkid());
                noticeSendee.setNoticeId(notice.getPkid());
                noticeSendee.setIsRead(false);
                noticeSendees.add(noticeSendee);
                //填充userDetail
                UserDetail userDetail = Optional.ofNullable(userDetailService.findByUserId(noticeReceiveUser.getPkid())).orElseGet(UserDetail::new);
                noticeReceiveUser.setUserDetail(userDetail);
            }
        }

        notice.setNoticeReceiveUsers(noticeReceiveUsers);
        notice.setNoticeSendees(noticeSendees);
        return notice;
    }


    @Override
    public void sendMeetingRemind(Meeting meeting, MeetingRemindEvent remindEvent) {

        if (meeting == null) {
            log.warn("会议提醒，参数会议信息为空");
            return;
        }


        //提醒类型不能为空
        if (meeting.getRemindType() != null) {

            //根据不同的类型发送参数
            EnumInfoUtils.getEnums(NotificationMethod.class).forEach(meetingRemindType -> {

                int remindTypeValue = meetingRemindType.getValue();

                try {

                    if ((meeting.getRemindType() & remindTypeValue) == remindTypeValue) {

                        log.info(MessageFormat.format("会议提醒，准备发送{0}类型的{1}通知", meetingRemindType.getName(), remindEvent.getName()));


                        switch (meetingRemindType) {

                            case sms: {
                                aliyunSmsService.sendMeetingSmsMessage(meeting, remindEvent);
                                break;
                            }
                            case email: {
                                emailService.sendMeetingEmailMessage(meeting, remindEvent);
                                break;
                            }
                            case phone: {
                                aliyunCallService.sendMeetingCallMessage(meeting, remindEvent);
                                break;
                            }
                            case wechat: {
                                wechatTemplateMessageService.sendMeetingWechatMessage(meeting, remindEvent);
                                break;
                            }
                            case dingding: {
                                messageNoticeService.dingdingPush(meeting, remindEvent);
                                break;
                            }
                            default: {

                                log.warn(MessageFormat.format("会议提醒，未知的提醒类型{0}", meetingRemindType.getName()));
                            }
                        }

                    }

                } catch (Exception e) {
                    log.error(MessageFormat.format("会议提醒，发送{0}类型的{1}通知失败", meetingRemindType.getName(), remindEvent.getName()), e);
                }

            });
        }
    }


    @Override
    public Notice saveSendNoticeInfo(Meeting meeting, String currentUserId, NoticeType noticeType, MeetingRemindEvent meetingRemindEvent) {


        Notice notice = this.getGeneratorNoticeInfo(meeting, currentUserId, noticeType);
        if (notice != null) {
            this.save(notice);
            //保存通知接收信息
            if (!CollectionUtils.isEmpty(notice.getNoticeSendees())) {
                notice.getNoticeSendees().forEach(noticeSendee -> noticeSendee.setNoticeId(notice.getPkid()));
                noticeSendeeService.saveBatch(notice.getNoticeSendees());

                if (meeting.getRemindType() != null) {
                    meeting.setNoticeReceiveUsers(new HashSet<>(notice.getNoticeReceiveUsers()));
                    new Thread(() -> this.sendMeetingRemind(meeting, meetingRemindEvent)).start();
                }

            }
        }

        return notice;
    }

    @Override
    public void sendMsgsFastAuto(String currentUserId, Meeting newMeeting, Boolean turnSwitch) {
        if (turnSwitch) {
            MeetingRemindEvent meetingRemindEvent = null;
            int state = newMeeting.getStatus();
            //不同会议状态，发送给不同的人
            if (state == MeetingStatus.notStarted.getValue()) meetingRemindEvent = MeetingRemindEvent.MEETING_CHANGE;
            if (state == MeetingStatus.progress.getValue()) meetingRemindEvent = MeetingRemindEvent.MEETING_START;
            if (state == MeetingStatus.ended.getValue()) meetingRemindEvent = MeetingRemindEvent.MEETING_CHANGE;
            if (state == MeetingStatus.canceled.getValue()) meetingRemindEvent = MeetingRemindEvent.MEETING_CANCEL;
            if (state == MeetingStatus.disable.getValue()) meetingRemindEvent = MeetingRemindEvent.MEETING_CHANGE;

            if (state == MeetingStatus.prepare.getValue()) meetingRemindEvent = MeetingRemindEvent.MEETING_CHANGE;
            if (state == MeetingStatus.enabled.getValue()) meetingRemindEvent = MeetingRemindEvent.MEETING_CHANGE;

            if (state == MeetingStatus.SHZ.getValue()) meetingRemindEvent = MeetingRemindEvent.MEETING_AUDIT;
            if (state == MeetingStatus.SHJJ.getValue()) meetingRemindEvent = MeetingRemindEvent.MEETING_AUDIT_REFUSE;

            //查询会议预约信息
            List<String> ids = new ArrayList<>();
            ids.add(newMeeting.getPkid());
//			List<MeetingAppoint> mappoint = meetingAppointService.findMeetingAppointByMeetingIds(ids);
//			if(mappoint!=null && mappoint.size()>0){
//				//TODO 目前限制条件，其余状态不发消息
//				if(newMeeting.getRemindType()>0 && newMeeting.getRemindType()<8)
//					saveSendNoticeAuto(newMeeting,currentUserId,meetingRemindEvent);
//			}
        }
    }

    //分配发送消息方法
    public Notice saveSendNoticeAuto(Meeting meeting, String currentUserId, MeetingRemindEvent meetingRemindEvent) {
        NoticeType noticeType = null;
        //不同会议状态，发送给不同的人
        switch (meetingRemindEvent) {
            case MEETING_START:
            case MEETING_CHANGE:
                noticeType = NoticeType.meeting;
                break;
            case MEETING_CANCEL:
                noticeType = NoticeType.meetingCancel;
                break;
            case MEETING_AUDIT:
                noticeType = NoticeType.waitAudit;
                break;
            case MEETING_AUDIT_PASS:
                noticeType = NoticeType.passAudit;
                break;
            case MEETING_AUDIT_REFUSE:
                noticeType = NoticeType.noPassAudit;
                break;
            default:
                break;
        }
        if (noticeType == null) {
            return null;
        }
        Notice notice = this.getGeneratorNoticeInfo(meeting, currentUserId, noticeType);
        if (notice != null) {
            //会添加到pad等设备的通知消息里，所以这个方法就不保存了
            //this.save(notice);
            //保存通知接收信息
            if (!CollectionUtils.isEmpty(notice.getNoticeSendees())) {
                notice.getNoticeSendees().forEach(noticeSendee -> noticeSendee.setNoticeId(notice.getPkid()));
                noticeSendeeService.saveBatch(notice.getNoticeSendees());
                //比对-------------重要，和原先remindType不同的地方！！！！--------------------
                if (meeting.getRemindType() != null) {
                    meeting.setNoticeReceiveUsers(new HashSet<>(notice.getNoticeReceiveUsers()));
                    switch (meeting.getRemindType()) {
                        case 1:
                            //短信
                            fastSendSms(meeting, meetingRemindEvent);
                            break;
                        case 2:
                            //邮件
                            fastSendEmail(meeting, meetingRemindEvent);
                            break;
                        case 3:
                            //短信+邮件
                            fastSendSms(meeting, meetingRemindEvent);
                            fastSendEmail(meeting, meetingRemindEvent);
                            break;
                        case 4:
                            //电话
                            fastSendPhone(meeting, meetingRemindEvent);
                            break;
                        case 5:
                            //短信+电话
                            fastSendSms(meeting, meetingRemindEvent);
                            fastSendPhone(meeting, meetingRemindEvent);
                            break;
                        case 6:
                            //邮件+电话
                            fastSendEmail(meeting, meetingRemindEvent);
                            fastSendPhone(meeting, meetingRemindEvent);
                            break;
                        case 7:
                            //短信+邮件+电话
                            fastSendSms(meeting, meetingRemindEvent);
                            fastSendEmail(meeting, meetingRemindEvent);
                            fastSendPhone(meeting, meetingRemindEvent);
                            break;
                        case 8:
                            //微信（暂时不要）
                            break;
                        default:
                            break;
                    }
                }
            }
        }
        return notice;
    }

    //发送短信，参数无误，快速发送
    public void fastSendSms(Meeting meeting, MeetingRemindEvent meetingRemindEvent) {
        // 放入短信枚举
        meeting.setRemindType(NotificationMethod.sms.getValue());
        // 发送
        new Thread(() -> this.sendMeetingRemind(meeting, meetingRemindEvent)).start();
    }

    //发送邮件，参数无误，快速发送
    public void fastSendEmail(Meeting meeting, MeetingRemindEvent meetingRemindEvent) {
        // 放入邮件枚举
        meeting.setRemindType(NotificationMethod.email.getValue());
        // 发送
        new Thread(() -> this.sendMeetingRemind(meeting, meetingRemindEvent)).start();
    }

    //发送电话，参数无误，快速发送
    public void fastSendPhone(Meeting meeting, MeetingRemindEvent meetingRemindEvent) {
        // 放入电话枚举
        meeting.setRemindType(NotificationMethod.phone.getValue());
        // 发送
        new Thread(() -> this.sendMeetingRemind(meeting, meetingRemindEvent)).start();
    }

    @Override
    public List<Notice> wxFindNoticeListByUserAndPageData(User user, Integer sysPage, Integer sysRows) {
        // 开始分页
        IPage<Notice> page = new Page<>(sysPage, sysRows);
        // 根据人员id查询微信通知信息集合
        // 返回数据
        return noticeMapper.wxFindNoticeListByUserId(page, user.getPkid()).getRecords();
    }

    @Override
    public Notice saveSendWorkflowNoticeInfo(Meeting meeting, String currentUserId, NoticeType noticeType, MeetingRemindEvent meetingRemindEvent, List<String> recipient, TblWorkflowApproval tblWorkflowApproval) {

        Notice notice = this.getGeneratorWorkflowNoticeInfo(meeting, currentUserId, noticeType, recipient, tblWorkflowApproval);

        if (notice != null) {
            this.save(notice);
            //保存通知接收信息
            if (!CollectionUtils.isEmpty(notice.getNoticeSendees())) {
                notice.getNoticeSendees().forEach(noticeSendee -> noticeSendee.setNoticeId(notice.getPkid()));
                noticeSendeeService.saveBatch(notice.getNoticeSendees());

                if (meeting.getRemindType() != null) {
                    meeting.setNoticeReceiveUsers(new HashSet<>(notice.getNoticeReceiveUsers()));
                    new Thread(() -> this.sendMeetingRemind(meeting, meetingRemindEvent)).start();
                }

            }
        }

        return notice;
    }

    private Notice getGeneratorWorkflowNoticeInfo(Meeting meeting, String currentUserId, NoticeType noticeType, List<String> recipient, TblWorkflowApproval tblWorkflowApproval) {

        Date currDate = new Date();

        Integer noticeMaxSort = this.findNoticeMaxSort(meeting.getPkid());
        //会议发起人
        User meetingOriginatorUser = userMapper.selectById(meeting.getOriginator());
        //会议创建人
        User meetingCreatorUser = userMapper.selectById(meeting.getCreator());

        //设置通知基本信息
        Notice notice = new Notice();
        notice.setMeetingId(meeting.getPkid());
        notice.setStatus(NoticeStatus.send.getValue());
        notice.setSort(noticeMaxSort);
        notice.setIsRead(false);
        notice.setCreator(currentUserId);
        notice.setType(noticeType.value);
        notice.setReceiverType(NoticeReceiverType.SelectedUser.getValue());


        //通知接收人
        List<User> noticeReceiveUsers = new ArrayList<>();
        //通知接收信息
        List<NoticeSendee> noticeSendees = new ArrayList<>();

        List<User> userList = userService.findByIds(recipient);
        //按照事件类型设置通知信息
        switch (noticeType) {

            case meeting: {
                notice.setTitle("会议通知");
                notice.setContent(MessageFormat.format("您好，{0}发起的名为\"{1}\"会议，将在:{2} 开始，请注意时间安排。",
                        meetingOriginatorUser == null ? "" : meetingOriginatorUser.getUserName(), meeting.getMeetingName(), DateUtil.dateFormat(meeting.getOpenTime(), DateUtil.yyyyMMdd_HHmmss)));
                //获取通知人
                noticeReceiveUsers = topicUserService.findDistinctSimpleAttendUserInfoByMeetingId(meeting.getPkid()).stream().filter(topicUser -> topicUser.getUser() != null).map(TopicUser::getUser).collect(Collectors.toList());
                notice.setType(NoticeType.meetingStart.value);
                break;
            }
            case waitAudit: {
                notice.setTitle("会议待审核");
                notice.setContent(MessageFormat.format(
                        "您好，{0}发起的会议\"{1}\"，请尽快审核",
                        meetingOriginatorUser == null ? "" : meetingOriginatorUser.getUserName(),
                        meeting.getMeetingName()));
                //获取通知人
                noticeReceiveUsers = userList;
                break;
            }
            case passAudit: {
                notice.setTitle("会议审核通过");
                notice.setContent(MessageFormat.format("您好，您发起的会议\"{0}\"，审核已通过，审核备注：{1}", meeting.getMeetingName(), tblWorkflowApproval.getWorkflowApprovalOpinion()));

                if (null != meetingCreatorUser) {
                    //获取通知人
                    noticeReceiveUsers = Collections.singletonList(meetingCreatorUser);
                }
                break;
            }
            case noPassAudit: {

                //获取最大级别的审核记录
                //MeetingAuditRecord meetingAuditRecord = Optional.ofNullable(CollectionUtils.lastElement(meetingAuditRecordService.findMeetingAuditRecord(meeting.getPkid(), MapUtil.of("status", MeetingAuditStatus.notPass.getValue())))).orElseGet(MeetingAuditRecord::new);

                notice.setTitle("会议审核拒绝");
                notice.setContent(MessageFormat.format("您好，您发起的会议\"{0}\"，审核被拒绝，审核备注：{1}", meeting.getMeetingName(), null));

                if (null != meetingCreatorUser) {
                    //获取通知人
                    noticeReceiveUsers = Collections.singletonList(meetingCreatorUser);
                }
                break;
            }
            case meetingCancel: {
                notice.setTitle("会议取消");
                notice.setContent(MessageFormat.format("您好，会议\"{0}\"，已被取消", meeting.getMeetingName()));

                //发送给参会人和审核人
                noticeReceiveUsers.addAll(topicUserService.findDistinctSimpleAttendUserInfoByMeetingId(meeting.getPkid()).stream().filter(topicUser -> topicUser.getUser() != null).map(TopicUser::getUser).collect(Collectors.toList()));
                //noticeReceiveUsers.addAll(meetingAuditRecordService.findAuditUsers(meeting.getPkid(), MeetingAuditStatus.cancel.getValue()));

                //审核人参会情况下，通知人员会重复(tnoticesendee通知-收件人关联表中会重复)
                noticeReceiveUsers = noticeReceiveUsers.stream().collect(
                        Collectors.collectingAndThen(
                                Collectors.toCollection(
                                        () -> new TreeSet<>(Comparator.comparing(User::getPkid))
                                ), ArrayList::new)
                );

                break;
            }
            case approvalWait: {
                notice.setTitle("流程待审核");
                notice.setContent("您好，流程审批请尽快审核");
                //获取通知人
                noticeReceiveUsers = userList;
                break;
            }
            case approvalPass: {
                notice.setTitle("流程审核通过");
                notice.setContent(MessageFormat.format("您好，审核已通过，审核备注：{0}", tblWorkflowApproval.getWorkflowApprovalOpinion()));
                if (null != meetingCreatorUser) {
                    //获取通知人
                    noticeReceiveUsers = userList;
                }
                break;
            }
            case approvalRefuse: {
                notice.setTitle("流程审核拒绝");
                notice.setContent(MessageFormat.format("您好，审核未通过，审核备注：{0}", tblWorkflowApproval.getWorkflowApprovalOpinion()));
                if (null != meetingCreatorUser) {
                    //获取通知人
                    noticeReceiveUsers = userList;
                }
                break;
            }
            case assignmentWait: {
                notice.setTitle("任务待执行");
                notice.setContent(MessageFormat.format("会议\"{0}\" 任务审核已通过，请按任务指示执行", meeting.getMeetingName()));

                if (null != meetingCreatorUser) {
                    //获取通知人
                    noticeReceiveUsers = userList;
                }
                break;
            }
            default: {
                notice.setTitle("会议通知");
                notice.setContent("会议通知");
            }
        }


        //创建通知接收信息
        if (!CollectionUtils.isEmpty(noticeReceiveUsers)) {

            for (User noticeReceiveUser : noticeReceiveUsers) {

                NoticeSendee noticeSendee = new NoticeSendee();
                noticeSendee.setReceiverId(noticeReceiveUser.getPkid());
                noticeSendee.setNoticeId(notice.getPkid());
                noticeSendee.setIsRead(false);
                noticeSendees.add(noticeSendee);
            }
        }

        notice.setNoticeReceiveUsers(noticeReceiveUsers);
        notice.setNoticeSendees(noticeSendees);
        return notice;
    }

    public List<String> saveNoticeLog(JSONObject params){
        StringBuffer detailedLog = new StringBuffer("通知信息：");
        String title = params.getString("nTitle");
        String content = params.getString("nContent");
        Integer receiverType = params.getInteger("receiverType");
        User contextUser = SystemContextHelper.getContextUser();
        List<Integer> userChecked = params.getObject("userValue", List.class);
        detailedLog.append("</br>发起人："+contextUser.getUserName()+"</br>通知标题："+title);
        if(!content.equals("") && content != null){
            detailedLog.append("</br>通知内容："+content);
        }
        if(userChecked.size() == 0){
            if(receiverType == 3){
                detailedLog.append("</br>通知用户：候会室");
            }else{
                detailedLog.append("</br>通知用户：所有人");
            }
        }else{
            detailedLog.append("</br>通知用户：");
            for(Integer i :userChecked){
                User user = userService.getById(i);
                detailedLog.append(user.getUserName());
                if(user.getEncryptLevel()!=null && user.getEncryptLevel() != 0){
                    detailedLog.append("("+ paramConfigSystemService.getUserEncryptName(user.getEncryptLevel())+")  ");
                }
            }
        }
        List<String> list = new ArrayList<>();
        title = "添加通知信息";
        String data = detailedLog.toString();
        list.add(title);
        list.add(data);
        return list;
    }
}
