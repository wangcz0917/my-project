package com.deskmedia.business.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.user.entity.UserDepartmentRel;
import com.deskmedia.business.user.mapper.UserDepartmentRelMapper;
import com.deskmedia.business.user.service.UserDepartmentRelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class UserDepartmentRelServiceImpl extends BaseServiceImpl<UserDepartmentRelMapper, UserDepartmentRel> implements UserDepartmentRelService {


    @Autowired
    private UserDepartmentRelMapper userDepartmentRelMapper;




    @Override
    public void deleteByDptID(String pkid) {
        UserDepartmentRel udr=new UserDepartmentRel();
        udr.setDepartmentId(pkid);
        userDepartmentRelMapper.deleteBydptid(udr);
    }



    @Override
    public List<UserDepartmentRel> findByDepartmentIds(List<String> departmentIds) {
        if(CollUtil.isEmpty(departmentIds)){
            return new ArrayList<>();
        }
        return userDepartmentRelMapper.findByDepartmentIds(departmentIds);
    }

    @Override
    public void deleteByUserIds(List<String> userIds) {
        if(CollUtil.isNotEmpty(userIds)){
            userDepartmentRelMapper.deleteByUserIds(userIds);
        }

    }
}
