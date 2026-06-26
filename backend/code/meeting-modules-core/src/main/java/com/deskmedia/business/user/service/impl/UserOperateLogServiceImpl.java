package com.deskmedia.business.user.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.user.entity.UserOperateLog;
import com.deskmedia.business.user.mapper.UserOperateLogMapper;
import com.deskmedia.business.user.service.UserOperateLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class UserOperateLogServiceImpl extends BaseServiceImpl<UserOperateLogMapper, UserOperateLog> implements UserOperateLogService {


    @Autowired
    private UserOperateLogMapper userOperateLogMapper;

}
