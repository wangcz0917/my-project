package com.deskmedia.business.user.service.impl;


import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.user.entity.UserDetail;
import com.deskmedia.business.user.mapper.UserDetailMapper;
import com.deskmedia.business.user.service.UserDetailService;
import com.deskmedia.exception.OtherException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserDetailServiceImpl extends BaseServiceImpl<UserDetailMapper, UserDetail> implements UserDetailService {

    @Autowired
    private UserDetailMapper userDetailMapper;

    @Override
    public UserDetail findByUserId(String userId) {
        return userDetailMapper.findByUserId(userId);
    }

    @Override
    public List<UserDetail> findListByUserIds(List<String> userIds) {
        if(CollUtil.isEmpty(userIds)){
            return new ArrayList<>();
        }
        return userDetailMapper.findListByUserIds(userIds);
    }

    @Override
    public void saveUserDetail(String userId, UserDetail userDetail) {

        if(!BaseEntity.validPrimaryKey(userId)){
            throw new OtherException("用户id不能为空");
        }

        //在此处统一设置用户id防止用户id更新丢失
        userDetail.setUserId(userId);

        //修改
        if(BaseEntity.validPrimaryKey(userDetail.getPkid())){
            super.updateById(userDetail);
        }
        //添加
        else{
            super.save(userDetail);
        }

    }

}
