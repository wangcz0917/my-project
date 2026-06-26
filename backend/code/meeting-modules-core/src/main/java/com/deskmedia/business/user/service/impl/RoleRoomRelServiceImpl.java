package com.deskmedia.business.user.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.user.entity.RoleRoomRel;
import com.deskmedia.business.user.mapper.RoleRoomRelMapper;
import com.deskmedia.business.user.service.RoleRoomRelService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class RoleRoomRelServiceImpl extends BaseServiceImpl<RoleRoomRelMapper, RoleRoomRel> implements RoleRoomRelService {


    @Autowired
    private RoleRoomRelMapper roleRoomRelMapper;

    @Override
    public List<RoleRoomRel> findRoleRoomRelByRoleIds(List<String> roleIds, String userId) {
        return roleIds.size() > 0 ? roleRoomRelMapper.findRoleRoomRelByRoleIds(roleIds, userId) : new ArrayList<RoleRoomRel>();
    }

    @Override
    public void updateRoleRoomRel(RoleRoomRel roleRoomRel) {
        //先删除
        RoleRoomRel roleRoomRel2 = new RoleRoomRel();
        roleRoomRel2.setUserId(roleRoomRel.getUserId());
        this.remove(new LambdaQueryWrapperX<>());
        //存在角色id
        if (roleRoomRel.getRoleId() != null && roleRoomRel.getUserId() != null) {
            //再保存
            if (StringUtils.isNotEmpty(roleRoomRel.getRoomIds())) {
                this.save(roleRoomRel);
            }
        }
    }
}
