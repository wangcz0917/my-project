package com.deskmedia.business.user.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.user.entity.UserPositionRel;
import com.deskmedia.business.user.mapper.UserPositionRelMapper;
import com.deskmedia.business.user.service.UserPositionRelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class UserPositionRelServiceImpl extends BaseServiceImpl<UserPositionRelMapper, UserPositionRel> implements UserPositionRelService {


    @Autowired
    private UserPositionRelMapper userPositionRelMapper;

    @Override
    public void deleteByUserid(String pkid) {
        userPositionRelMapper.deleteByUserid(pkid);
    }
}
