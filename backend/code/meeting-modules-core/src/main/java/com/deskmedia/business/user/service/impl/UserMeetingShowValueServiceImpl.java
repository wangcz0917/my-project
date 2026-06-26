package com.deskmedia.business.user.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.user.entity.UserMeetingShowValue;
import com.deskmedia.business.user.mapper.UserMeetingShowValueMapper;
import com.deskmedia.business.user.service.UserMeetingShowValueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class UserMeetingShowValueServiceImpl extends BaseServiceImpl<UserMeetingShowValueMapper, UserMeetingShowValue> implements UserMeetingShowValueService {


    @Autowired
    private UserMeetingShowValueMapper userMeetingShowValueMapper;

}
