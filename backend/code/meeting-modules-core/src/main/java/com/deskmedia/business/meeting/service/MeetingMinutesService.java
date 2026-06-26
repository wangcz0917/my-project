package com.deskmedia.business.meeting.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.MeetingMinutes;

import java.util.List;

/**
 * (TblMeetingMinutes)表服务接口
 *
 * @author chenjh
 * @since 2024-12-09 11:02:52
 */
public interface MeetingMinutesService  extends BaseService<MeetingMinutes> {

    List<MeetingMinutes> getMeetingMinutesByMeetingId(String meetingId);

}
