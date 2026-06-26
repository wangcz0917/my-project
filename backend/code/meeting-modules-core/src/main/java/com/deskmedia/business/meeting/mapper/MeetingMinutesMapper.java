package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.MeetingMinutes;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * (TblMeetingMinutes)表数据库访问层
 *
 * @author chenjh
 * @since 2024-12-09 11:02:40
 */
@Repository
public interface MeetingMinutesMapper extends BaseMapper<MeetingMinutes> {
    List<MeetingMinutes> getMeetingMinutesByMeetingId(String meetingId);
}

