package com.deskmedia.business.meeting.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.MeetingLayoutTemp;

import java.util.List;

public interface MeetingLayoutTempService extends BaseService<MeetingLayoutTemp> {


    /**
     * Created with IntelliJ IDEA.
     * Description:更新会议前后屏模板
     *
     * @param params
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/3 10:00
     */
    void updateMeetingLayoutTemplate(JSONObject params);

    List<MeetingLayoutTemp> findMeetingLayoutTempByMeetingId(String meetingId);

    void delByTempid(String tempId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 将模板会议下的前后屏复制到新会议下
     *
     * @param tempMeetingId
     * @param newMeetingId
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/5 10:54
     */
    void copyMeetingTopicInfo(String tempMeetingId, String newMeetingId);

}
