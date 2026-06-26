package com.deskmedia.business.meeting.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.meeting.entity.MeetingMinutes;
import com.deskmedia.business.meeting.mapper.MeetingMinutesMapper;
import com.deskmedia.business.meeting.service.MeetingMinutesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

/**
 * (TblMeetingMinutes)表服务实现类
 *
 * @author chenjh
 * @since 2024-12-09 11:02:54
 */
@Service
public class MeetingMinutesServiceImpl  extends BaseServiceImpl<MeetingMinutesMapper,MeetingMinutes> implements MeetingMinutesService {
    @Autowired
    private MeetingMinutesMapper meetingMinutesMapper;

    @Override
    public List<MeetingMinutes> getMeetingMinutesByMeetingId(String meetingId) {
        if(!ObjectUtils.isEmpty(meetingId)){
            return meetingMinutesMapper.getMeetingMinutesByMeetingId(meetingId);
        }
        return null;
    }
}
