package com.deskmedia.business.meeting.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.MeetingNavigationStep;

public interface MeetingNavigationStepService extends BaseService<MeetingNavigationStep> {
    /**
     * 查询某个会议步骤
     * @param meetingId 会议编号
     * @return
     */
    MeetingNavigationStep findMeetingNavPst(String meetingId);

    /**
     * 查询某个会议步骤 用于 <完善会议信息>
     * @param meetingId 会议编号
     * @return navigationItemId 返回向导项编号
     */
    MeetingNavigationStep findNavigationItemIdPstBymeetingId(String meetingId);

    /**
     * 会议步骤添加修改合并操作
     * @param meetingId 会议编号
     * @param navId 向导编号
     * @param itemId 向导项编号
     */
    void megerMeetingNavpst(String meetingId,String navId,Integer itemId);


}
