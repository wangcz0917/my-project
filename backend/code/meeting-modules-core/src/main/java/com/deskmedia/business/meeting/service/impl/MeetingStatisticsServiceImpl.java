package com.deskmedia.business.meeting.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.mapper.MeetingStatisticsMapper;
import com.deskmedia.business.meeting.service.MeetingStatisticsService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.UserAttendInfoDTO;
import com.deskmedia.utils.MapUtil;


import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @ClassName MeetingStatisticsServiceImpl
 * @Description TODO
 * @Author hyl
 * @Date 2021/8/4 13:58
 **/

@Service
public class MeetingStatisticsServiceImpl implements MeetingStatisticsService {

    @Autowired
    private MeetingStatisticsMapper meetingStatisticsMapper;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private UserService userService;



    @Override
    public List<Map<String, Object>> getMeetingInfoByMonth(String yearMonth) {
        List<Map<String, Object>> meetingByYearAndMonth = meetingStatisticsMapper.getMeetingByYearAndMonth(yearMonth);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map map : meetingByYearAndMonth) {

            String meetingId = MapUtil.getString(map, "PKID");
            Integer attend = 0;
            Integer absent = 0;
            //请假人员数量
            Integer leaveNum = 0;
            //当前非缺席人员数量
            Integer isNotAbsent = 0;

            //获取当前会议的实际参会人员
            List<TopicUser> topicUsers = topicUserService.findAllTopicUserByMeetingId(meetingId);

            //获取当前会议的签到参会人员
            List<TopicUser> topicSginUsers = topicUserService.findAllTopicSignUserByMeetingId(meetingId);

            //获取当前会议的请假人员
            List<TopicUser> topicLeaveUsers = topicUserService.findAllTopicLeaveUserByMeetingId(meetingId);
            List<String> topicLeaveUserIds = topicLeaveUsers.stream().map(TopicUser::getUserId).collect(Collectors.toList());

            //若当前人员在会议中请过假，不管是否进行过签到一律视为请假人员
            topicSginUsers = topicSginUsers.stream().filter(topicUser -> !topicLeaveUserIds.contains(topicUser.getUserId())).collect(Collectors.toList());

            if (CollectionUtils.isNotEmpty(topicUsers)) {

                //如果当前会议请假人员数量不为空
                if (CollectionUtils.isNotEmpty(topicLeaveUsers)) {
                    leaveNum = leaveNum + topicLeaveUsers.size();
                    isNotAbsent = isNotAbsent + topicLeaveUsers.size();
                }

                //如果当前会议实际参会人员数量不为空
                if (CollectionUtils.isNotEmpty(topicSginUsers)) {

                    //获取当前会议实际参会人数
                    attend = attend + topicSginUsers.size();

                    isNotAbsent = isNotAbsent + topicSginUsers.size();
                }

                //获取当前会议实际缺席人数
                absent = absent + (topicUsers.size() - isNotAbsent);
            }

            map.put("attend", attend);
            map.put("absent", absent);
            map.put("leaveNum", leaveNum);
            result.add(map);
        }
        return result;
    }

    @Override
    public Map<String, Object> getaAttendByMeetingID(String meetingID) {

        //获取当前会议的所有参会人员
        List<TopicUser> topicUsers = topicUserService.findAllTopicUserByMeetingId(meetingID);

        //获取当前会议的签到参会人员
        List<TopicUser> topicSginUsers = topicUserService.findAllTopicSignUserByMeetingId(meetingID);

        //获取当前会议的请假人员
        List<TopicUser> topicLeaveUsers = topicUserService.findAllTopicLeaveUserByMeetingId(meetingID);
        List<String> topicLeaveUserIds = topicLeaveUsers.stream().map(TopicUser::getUserId).collect(Collectors.toList());

        //若当前人员在会议中请过假，不管是否进行过签到一律视为请假人员
        topicSginUsers = topicSginUsers.stream().filter(topicUser -> !topicLeaveUserIds.contains(topicUser.getUserId())).collect(Collectors.toList());

        List<User> attendUsers = new ArrayList<>();
        List<User> absentUsers = new ArrayList<>();
        List<User> leaveUsers = new ArrayList<>();

        List<String> attendUserId = new ArrayList<>();
        List<String> leaveUserId = new ArrayList<>();

        List<String> attendUser = new ArrayList<>();
        List<String> absentUser = new ArrayList<>();
        List<String> leaveUser = new ArrayList<>();

        //如果当前会议的签到参会人员不为空
        if (CollectionUtils.isNotEmpty(topicSginUsers)) {
            attendUsers = topicSginUsers.stream().map(TopicUser::getUser).collect(Collectors.toList());

            if (CollectionUtils.isNotEmpty(attendUsers)) {
                attendUser = attendUsers.stream().map(user -> {
                    attendUserId.add(user.getPkid());
                    return user.getNickname();
                }).collect(Collectors.toList());
            }
        }

        //如果当前会议的请假参会人员不为空
        if (CollectionUtils.isNotEmpty(topicLeaveUsers)) {
            leaveUsers = topicLeaveUsers.stream().map(TopicUser::getUser).collect(Collectors.toList());

            if (CollectionUtils.isNotEmpty(leaveUsers)) {
                leaveUser = leaveUsers.stream().map(user -> {
                    leaveUserId.add(user.getPkid());
                    return user.getNickname();
                }).collect(Collectors.toList());
            }
        }

        //如果当前会议的所有参会人员不为空
        if (CollectionUtils.isNotEmpty(topicUsers)) {

            //获取所有参会人员人员信息
            absentUsers = topicUsers.stream().map(TopicUser::getUser).collect(Collectors.toList());

            if (CollectionUtils.isNotEmpty(absentUsers)) {

                // 根据pkid过滤已签到和请假的参会人，并返回用户名
                absentUser = absentUsers.stream().filter(user -> !(attendUserId.indexOf(user.getPkid()) != -1 || leaveUserId.indexOf(user.getPkid()) != -1)).map(User::getNickname).collect(Collectors.toList());

//                //过滤获取参会人员人员名称
//                absentUser = absentUsers.stream().map(User::getNickname).collect(Collectors.toList());
//
//                List<String> finalAttendUser = attendUser;
//                List<String> finalLeaveUser = leaveUser;
//
//                //过滤已签到的参会人员信息
//                if(CollectionUtils.isNotEmpty(attendUser)){
//                    absentUser = absentUser.stream().filter(userName -> !finalAttendUser.contains(userName)).collect(Collectors.toList());
//                }
//
//                //过滤请假的参会人员信息
//                if(CollectionUtils.isNotEmpty(leaveUser)){
//                    absentUser = absentUser.stream().filter(userName -> !finalLeaveUser.contains(userName)).collect(Collectors.toList());
//                }
            }
        }
        Map<String, Object> nameAndTimeByMeetingID = meetingStatisticsMapper.getNameAndTimeByMeetingID(meetingID);
        Map<String, Object> result = new HashMap<>();
        result.put("attendUser", attendUser);
        result.put("absentUser", absentUser);
        result.put("leaveUser", leaveUser);
        result.putAll(nameAndTimeByMeetingID);
        return result;
    }

    @Override
    public IPage<UserAttendInfoDTO> findPageByNoDept(Map<String, Object> params, int pageNo, int pageSize) {
        String datatime = (String) params.get("datatime");
        // 判断日期中是否包含“-”，包含则日期为年-月，不包含则为年
        params.put("datatimeflag", datatime.indexOf("-"));
        IPage<UserAttendInfoDTO> page = new Page<>(pageNo, pageSize);
        return meetingStatisticsMapper.selectUserByDept(page, params);
    }

    @Override
    public List<Map<String, Object>> findUserInfoByNoDept(Map<String, Object> params) {
        String datatime = (String) params.get("datatime");
        // 判断日期中是否包含“-”，包含则日期为年-月，不包含则为年
        params.put("datatimeflag", datatime.indexOf("-"));
        IPage<UserAttendInfoDTO> page = new Page<>(1, -1);
        List<UserAttendInfoDTO> userInfos = meetingStatisticsMapper.selectUserByDept(page, params).getRecords();
        List<Map<String, Object>> result = new ArrayList<>();
        for (UserAttendInfoDTO userInfo : userInfos) {
            Map<String, Object> temp = new HashMap<>();
            if ("" != userInfo.getUserName() && null != userInfo.getUserName()) {
                temp.put("userName", userInfo.getUserName());
            }
            if ("" != userInfo.getCompany() && null != userInfo.getCompany()) {
                temp.put("company", userInfo.getCompany());
            } else {
                temp.put("company", "");
            }
            if ("" != userInfo.getPstName() && null != userInfo.getPstName()) {
                temp.put("pstName", userInfo.getPstName());
            } else {
                temp.put("pstName", "");
            }
            if (null != userInfo.getAttend()) {
                temp.put("attend", userInfo.getAttend());
            } else {
                temp.put("attend", 0);
            }
            if (null != userInfo.getAbsent()) {
                temp.put("absent", userInfo.getAbsent());
            } else {
                temp.put("absent", 0);
            }
            if (null != userInfo.getLeave()) {
                temp.put("leave", userInfo.getLeave());
            } else {
                temp.put("leave", 0);
            }
            //获取格式化对象
            NumberFormat nt = NumberFormat.getPercentInstance();
            //设置百分数精确度2即保留两位小数
            nt.setMinimumFractionDigits(2);
            // 出席次数
            int at = (int) temp.get("attend");
            // 缺席次数
            int ab = (int) temp.get("absent");
            // 如果参会总场次为零，则视出席率为100%
            if (0 == at + ab) {
                temp.put("attendRate", "100%");
            } else {
                temp.put("attendRate", nt.format((double) at / (at + ab)));
            }
            result.add(temp);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getUserAttendInfoByUserId(Map<String, Object> params) {
        String datatime = (String) params.get("datatime");
        // 判断日期中是否包含“-”，包含则日期为年-月，不包含则为年
        params.put("datatimeflag", datatime.indexOf("-"));
        return meetingStatisticsMapper.getUserAttendInfoByUserId(params);
    }


}
