package com.deskmedia.business.meeting.service.impl;

import com.deskmedia.business.meeting.mapper.MeetingMapper;
import com.deskmedia.business.meeting.service.MeetingHomeService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.notice.mapper.NoticeSendeeMapper;
import com.deskmedia.business.user.mapper.UserMapper;
import com.deskmedia.business.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MeetingHomeServiceImpl implements MeetingHomeService {

    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingMapper meetingMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private NoticeSendeeMapper noticeSendeeMapper;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private UserService userService;


}
