package com.deskmedia.business.other.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingDetail;
import com.deskmedia.business.meeting.service.MeetingDetailService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.notice.mapper.NoticeSendeeMapper;
import com.deskmedia.business.notice.service.impl.NoticeServiceImpl;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.entity.UserDetail;
import com.deskmedia.business.user.service.UserDetailService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dingding.DingHelper;
import com.deskmedia.dingding.DingUserInfo;
import com.deskmedia.enumer.MeetingRemindEvent;
import com.deskmedia.enumer.NoticeType;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.DateUtil;
import com.deskmedia.wecom.ContentItem;
import com.deskmedia.wecom.WxMeetingNoticeHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.deskmedia.enumer.MeetingRemindEvent.MEETING_AUDIT_PASS;

@Service
public class MessageNoticeService {
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private NoticeServiceImpl noticeService;
    @Autowired
    private NoticeSendeeMapper noticeSendeeMapper;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Autowired
    private DingHelper dingHelper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private UserService userService;
    @Autowired
    private WxMeetingNoticeHelper wxMeetingNoticeHelper;
    @Autowired
    private UserDetailService userDetailService;
    @Autowired
    private MeetingService meetingService;



    public void dingdingPush(Meeting meeting, MeetingRemindEvent remindEvent) {
        String mobileApplicationIndex = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.MOBILE_APPLICATION_INDEX);
        if (StrUtil.isBlank(mobileApplicationIndex)) {
            return;
        }



        List<Boardroom> meetingBoardroomList = roomMeetingService.findBoardroomByMeetingId(meeting.getPkid());
        Set<User> users = meeting.getNoticeReceiveUsers();
        List<String> dingUserId = users.stream().filter(user -> user.getUserDetail() != null && StrUtil.isNotBlank(user.getUserDetail().getDingUserId())).map(User::getUserDetail).map(UserDetail::getDingUserId).collect(Collectors.toList());

        dingUserId = dingUserId.stream().filter(x -> StrUtil.isNotBlank(x)).collect(Collectors.toList());
        String userid = meeting.getOriginator();
        User user = userService.getById(userid);

        if (!dingUserId.isEmpty()) {
            switch (remindEvent){
                case MEETING_AUDIT:
//                    dingPushPendingReviewMsg(meeting);

                    String content = MessageFormat.format(
                            EmailServiceImpl.MessageTemplate.MEETING_AUDIT_DINGDING_PUSH_TEMPLATE,
                            user == null ? "" : user.getUserName(),
                            meeting.getMeetingName());
                    dingHelper.sendMessageLink(dingUserId, "会议审核通知", content, mobileApplicationIndex + "?meetingId=" + meeting.getPkid() + "&url=/pages/meetingDetails/meetingDetails");
                    break;
                case MEETING_CANCEL:
                    dingHelper.sendMessageLink(dingUserId, "会议取消通知", String.format(EmailServiceImpl.MessageTemplate.MEETING_CANCEL_DINGDING_PUSH_TEMPLATE,
                            nameHandle(meeting.getMeetingName())),
                            mobileApplicationIndex + "?meetingId=" + meeting.getPkid() + "&url=/pages/meetingDetails/meetingDetails");
                    break;
                case MEETING_AUDIT_PASS:
                case MEETING_AUDIT_REFUSE:
                    //最后一条审核通过记录
                    //String auditRemark = meeting.getMeetingAuditRecords().get(0)==null?"":meeting.getMeetingAuditRecords().get(0).getRemark();
                    dingHelper.sendMessageLink(dingUserId, "会议审核状态通知",  String.format(remindEvent.getName().equals(MEETING_AUDIT_PASS.getName())?EmailServiceImpl.MessageTemplate.MEETING_PASS_DINGDING_PUSH_TEMPLATE:EmailServiceImpl.MessageTemplate.MEETING_FAIL_DINGDING_PUSH_TEMPLATE, meeting.getMeetingName(), null),
                            mobileApplicationIndex + "?meetingId=" + meeting.getPkid() + "&url=/pages/meetingDetails/meetingDetails");
                    break;
                case MEETING_START:
                    dingHelper.sendMessageLink(dingUserId, "会议通知", String.format(EmailServiceImpl.MessageTemplate.MEETING_START_DINGDING_PUSH_TEMPLATE,
                            nameHandle(meeting.getMeetingName()),
                            nameHandle(CollUtil.join(meetingBoardroomList.stream().map(Boardroom::getRoomName).collect(Collectors.toSet()), ",")),
                            nameHandle(CollUtil.join(meetingBoardroomList.stream().map(Boardroom::getAddress).collect(Collectors.toSet()), ",")),
                            user.getUserName(),
                            DateUtil.dateFormat(meeting.getOpenTime(), DateUtil.yyyyMMdd_HHmmss),
                            DateUtil.dateFormat(meeting.getCloseTime(), DateUtil.yyyyMMdd_HHmmss)),
                            mobileApplicationIndex + "?meetingId=" + meeting.getPkid() + "&url=/pages/meetingDetails/meetingDetails");
                    break;
                case MEETING_CHANGE:

                    break;
            }
            /*钉钉日程创建*/
            UserDetail userDetail = Optional.ofNullable(userDetailService.findByUserId(user.getPkid())).orElseGet(UserDetail::new);

            scheduleHandle(meeting,userDetail.getDingUserId(),remindEvent);
        }

    }

    /*会议，发起人dinguserid，通知类型*/
    private void scheduleHandle(Meeting meeting, String originatorDingUserId, MeetingRemindEvent noticeType) {
        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);
        List<Boardroom> boardroomList = roomMeetingService.findBoardroomByMeetingId(meeting.getPkid());
        switch (noticeType) {
            case MEETING_START:

                List<User> users = topicUserService.getUsersByMeetingId(meeting.getPkid());
                List<String> dingUserId = new ArrayList<>();
                for (User user : users) {
                    UserDetail userDetail = Optional.ofNullable(userDetailService.findByUserId(user.getPkid())).orElseGet(UserDetail::new);
                    dingUserId.add(userDetail.getDingUserId());
                }
                dingUserId = dingUserId.stream().filter(x -> StrUtil.isNotBlank(x)).collect(Collectors.toList());
                String eventId = "";
//                if (!dingUserId.isEmpty() && StrUtil.isNotBlank(originatorDingUserId)) {
//                    eventId = dingHelper.createSchedule(meeting.getMeetingName(), meeting.getOpenTime(), meeting.getCloseTime(), boardroom.getDetailedAddress(), originatorDingUserId, dingUserId);
//                }
                //eventId = dingHelper.createSchedule(meeting.getMeetingName(), meeting.getOpenTime(), meeting.getCloseTime(), boardroom.getDetailedAddress(), originatorDingUserId, dingUserId);
                if(Objects.nonNull(meetingDetail.getDingBookId())) {
                    break;
                }
                DingUserInfo.UserInfo organizerUser = dingHelper.getUserInfo(originatorDingUserId);
                if(Objects.isNull(organizerUser)) {
                    throw new OtherException("获取创建人unionid失败");
                }
                eventId = dingHelper.createSchedule2(meeting.getMeetingName(), meeting.getOpenTime(), meeting.getCloseTime(), boardroomList, organizerUser.getUnionid(), dingUserId);
                stringRedisTemplate.opsForValue().set("ding_schedule_id"+eventId,eventId,30L, TimeUnit.SECONDS);
                meetingDetail.setDingBookId(eventId);
                meetingDetailService.updateById(meetingDetail);
                break;
            case MEETING_CANCEL:
                String scheduleId = meetingDetail.getDingBookId();
                if (StrUtil.isNotBlank(scheduleId)) {
                    //dingHelper.cancelSchedule(scheduleId);
                    User user = userService.getById(meeting.getOriginator());
                    UserDetail userDetail = Optional.ofNullable(userDetailService.findByUserId(user.getPkid())).orElseGet(UserDetail::new);
                    DingUserInfo.UserInfo createUser = dingHelper.getUserInfo(userDetail.getDingUserId());
                    if(Objects.isNull(createUser)) {
                        throw new OtherException("获取创建人unionid失败");
                    }
                    dingHelper.cancelSchedule2(createUser.getUnionid(),scheduleId);
                }
                break;

            case MEETING_CHANGE:
                if (StrUtil.isNotBlank(meetingDetail.getDingBookId())) {
                    dingHelper.cancelSchedule(meetingDetail.getDingBookId());
                }
                users = topicUserService.getUsersByMeetingId(meeting.getPkid());
                List<String> dingUserId1 = new ArrayList<>();
                for (User user : users) {
                    UserDetail userDetail = Optional.ofNullable(userDetailService.findByUserId(user.getPkid())).orElseGet(UserDetail::new);
                    dingUserId1.add(userDetail.getDingUserId());
                }
                dingUserId1 = dingUserId1.stream().filter(x -> StrUtil.isNotBlank(x)).collect(Collectors.toList());
                eventId = "";
                if (!dingUserId1.isEmpty() && StrUtil.isNotBlank(originatorDingUserId)) {
                    String meetingRoomAddresses = CollUtil.join(boardroomList.stream().map(Boardroom::getAddress).collect(Collectors.toSet()), ",");
                    eventId = dingHelper.createSchedule(meeting.getMeetingName(), meeting.getOpenTime(), meeting.getCloseTime(), meetingRoomAddresses, originatorDingUserId, dingUserId1);
                }
                meetingDetail.setDingBookId(eventId);
                meetingDetailService.updateById(meetingDetail);
                break
                        ;
        }
    }

    public void wxPush(Meeting meeting, NoticeType noticeType) {

        List<Boardroom> boardroomList = roomMeetingService.findBoardroomByMeetingId(meeting.getPkid());
        String meetingRoomNames = CollUtil.join(boardroomList.stream().map(Boardroom::getAreaName).collect(Collectors.toSet()), ",");
        String meetingRoomAddress = CollUtil.join(boardroomList.stream().map(Boardroom::getDetailedAddress).collect(Collectors.toSet()), ",");

        List<User> users = topicUserService.getUsersByMeetingId(meeting.getPkid());
        List<String> wxUserId = users.stream().filter(user -> user.getUserDetail() != null && StrUtil.isNotBlank(user.getUserDetail().getWechatUserId())).map(User::getUserDetail).map(UserDetail::getWechatUserId).collect(Collectors.toList());


        wxUserId = wxUserId.stream().filter(ObjectUtil::isNotNull).collect(Collectors.toList());
        String userid = meeting.getOriginator();
        User user = userService.getById(userid);
        if (!wxUserId.isEmpty()) {


            if (NoticeType.meetingCancel.equals(noticeType)) {
                List<ContentItem> contentItems = new ArrayList<>();
                wxMeetingNoticeHelper.sendMessageLink(wxUserId, "", "miniprogram_notice", "appid", "会议取消通知", contentItems);
            } else if (NoticeType.meeting.equals(noticeType)) {
                List<ContentItem> contentItems = new ArrayList<>();
                contentItems.add(new ContentItem("会议名称", nameHandle(meeting.getMeetingName())));
                contentItems.add(new ContentItem("会议室名称", nameHandle(meetingRoomNames)));
                contentItems.add(new ContentItem("会议地点", nameHandle(meetingRoomAddress)));
                contentItems.add(new ContentItem("发起人", user.getUserName()));
                contentItems.add(new ContentItem("开始时间", DateUtil.dateFormat(meeting.getOpenTime(), DateUtil.yyyyMMdd_HHmmss)));
                contentItems.add(new ContentItem("结束时间", DateUtil.dateFormat(meeting.getCloseTime(), DateUtil.yyyyMMdd_HHmmss)));
                wxMeetingNoticeHelper.sendMessageLink(wxUserId, "", "miniprogram_notice", "appid", "会议通知", contentItems);
            }
        }

    }

    private String dateFormat(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        return sdf.format(date);
    }


    private String nameHandle(String name) {
        if (name.length() < 18) {
            return name;
        }
        return name.substring(0, 18) + "...";
    }

}
