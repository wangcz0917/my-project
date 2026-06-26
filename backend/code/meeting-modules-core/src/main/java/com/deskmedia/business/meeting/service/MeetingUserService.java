package com.deskmedia.business.meeting.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.MeetingUser;

import java.util.List;
import java.util.Map;

public interface MeetingUserService extends BaseService<MeetingUser> {


    /**
     * 根据参数获取会议用户
     * @param params
     * @return java.util.List<com.deskmedia.business.meeting.entity.MeetingUser>
     * @author chenjc
     * @date 25/6/2024 11:26
     */
    List<MeetingUser> findListByParams(Map<String, Object> params);

    void copyMeetingRelatedUserService(String templateMeetingId, String meetingId);

    /**
     *
     * 功能描述:向导添加参会人员
     *
     * @param: meetingId 会议编号
     * @param: userIds 用户编号字符串集合
     * @auther: huangqiang
     * @date: 2018/12/20 10:44
     */
    void addNavigationMeetingRelatedUser(String meetingId,String userIds);


    /**
     * 删除会议中指定的与会人员
     * @param meetingId
     * @param userIds
     * @return void
     * @author chenjc
     * @date 25/6/2024 11:36
     */
    void deleteMeetingRelatedUsers(String meetingId, List<String> userIds);

    /**
     * 复制topicUsers
     * @param templateMeetingId
     * @param meetingId
     * @return void
     * @author yhb
     * @date 2019/3/4
     */
    void copyMeetingUsers(String templateMeetingId, String meetingId);

    /**
     * 根据密级重新筛选人员
     * @param meetingId
     * @param encryptLevel
     * @return void
     * @author yezhendong
     * @date 2019/11/19
     */
    void deleteUsersWithEncrypt(String meetingId, Integer encryptLevel);

    public List<String> saveNavigationRelatedUserLog(JSONObject params);
}
