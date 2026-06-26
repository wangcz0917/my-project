package com.deskmedia.business.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.user.entity.Permission;
import com.deskmedia.business.user.entity.RolePermissRel;
import com.deskmedia.business.user.entity.RoleUser;
import com.deskmedia.business.user.mapper.RolePermissRelMapper;
import com.deskmedia.business.user.mapper.RoleUserMapper;
import com.deskmedia.business.user.service.RolePermissRelService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class RolePermissRelServiceImpl extends BaseServiceImpl<RolePermissRelMapper, RolePermissRel> implements RolePermissRelService {


    @Autowired
    private RolePermissRelMapper rolePermissRelMapper;
    @Autowired
    private RoleUserMapper roleUserMapper;

    @Override
    public boolean findRoleIsHavePermiss(String roleId, String mark) {

        if (roleId != null && StringUtils.isNotEmpty(mark)) {
            RolePermissRel roleIsHavePermiss = rolePermissRelMapper.findRoleIsHavePermiss(roleId, mark);
            return roleIsHavePermiss != null;
        }
        return false;
    }

    @Override
    public boolean findUserIsHavePermiss(String userId, String mark) {
        if (userId != null && StringUtils.isNotEmpty(mark)) {
            RolePermissRel roleIsHavePermiss = rolePermissRelMapper.findUserIsHavePermiss(userId, mark);
            return roleIsHavePermiss != null;
        }
        return false;
    }

    @Override
    public List<String> findUsersHavePermiss(String mark) {
        List<RoleUser> roleUsers = roleUserMapper.findUsersHavePermiss(mark);
        if (CollectionUtil.isNotEmpty(roleUsers)) {
            return roleUsers.stream().map(RoleUser::getUserId).collect(Collectors.toList());
        }
        return null;
    }

    @Override
    public List<RolePermissRel> findHavePermisRoles(String mark) {
        List<RolePermissRel> roleIsHavePermiss = rolePermissRelMapper.findHavePermisRoles(mark);
        return roleIsHavePermiss;
    }

    @Override
    public RolePermissRel findRolePermissRel(String roleId, String permissId) {
        return rolePermissRelMapper.findRolePermissRel(roleId, permissId);
    }

    @Override
    public void deleteRolePermissRel(String roleId, String permissId) {
        rolePermissRelMapper.deleteRolePermissRel(roleId, permissId);
    }

    @Override
    public void save(String roleId, String permissId) {
        RolePermissRel rolePermissRel = new RolePermissRel();
        rolePermissRel.setRoleId(roleId);
        rolePermissRel.setPermissId(permissId);
        rolePermissRelMapper.insert(rolePermissRel);
    }


    @Override
    public List<Permission> findPermissionByRoleId(String roleId) {

        if (StrUtil.isEmpty(roleId)) {
            return new ArrayList<>();
        }

        return rolePermissRelMapper.findPermissionByRoleId(roleId);
    }

    @Override
    public List<String> findPerIdsByRoleIds(List<String> roleIds) {

        if (CollUtil.isEmpty(roleIds)) {
            return new ArrayList<>();
        }

        return Optional.ofNullable(rolePermissRelMapper.findRolePermissRelListByRoleIds(roleIds)).orElseGet(ArrayList::new).parallelStream().map(RolePermissRel::getPermissId).collect(Collectors.toList());
    }

    @Override
    public List<RolePermissRel> findPermissionListByRoleIds(List<String> roleIds) {
        return rolePermissRelMapper.findRolePermissRelListByRoleIds(roleIds);
    }
}
