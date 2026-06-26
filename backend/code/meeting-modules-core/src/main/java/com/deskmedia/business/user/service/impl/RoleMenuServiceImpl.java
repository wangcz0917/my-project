package com.deskmedia.business.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.user.entity.Menu;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.RoleMenu;
import com.deskmedia.business.user.mapper.RoleMenuMapper;
import com.deskmedia.business.user.service.RoleMenuService;
import com.deskmedia.business.user.service.RoleService;
import com.deskmedia.dto.RoleMenuDTO;
import com.deskmedia.enumer.RoleSourceEnum;
import com.deskmedia.utils.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoleMenuServiceImpl extends BaseServiceImpl<RoleMenuMapper, RoleMenu> implements RoleMenuService {

    @Autowired
    private RoleMenuMapper roleMenuMapper;
    @Resource
    private RoleService roleService;

    @Override
    public Set<String> getRoleMenuListByRoleId(Set<String> roleIds) {
        if (CollectionUtil.isEmpty(roleIds)) {
            return Collections.emptySet();
        }
        return super.list(new LambdaQueryWrapperX<RoleMenu>().in(RoleMenu::getRoleId, roleIds)).stream().map(RoleMenu::getMenuId).collect(Collectors.toSet());
    }

    @Override
    public void assignRoleMenu(RoleMenuDTO roleMenuDTO) {
        Role role = new Role();
        BeanUtil.copyProperties(roleMenuDTO, role);
        role.setIsDefault(roleMenuDTO.getIsDefault());
        // 判断当前类型角色的默认角色
        if (roleMenuDTO.getIsDefault()) {
            LambdaQueryWrapperX<Role> queryWrapper = new LambdaQueryWrapperX<>();
            // 查询ID字段
            queryWrapper.select(Role::getPkid);
            // 设置条件
            queryWrapper.eq(Role::getType, role.getType());
            queryWrapper.eq(Role::getIsDefault, Boolean.TRUE);
            // 排除当前角色ID
            queryWrapper.ne(StringUtils.isNotBlank(role.getPkid()), Role::getPkid, role.getPkid());
            List<Role> roleList = roleService.list(queryWrapper);
            Set<String> defaultRoleIds = roleList.stream().map(Role::getPkid).collect(Collectors.toSet());
            // 如果当前类型的角色存在默认角色，则修改为非默认
            if (CollUtil.isNotEmpty(defaultRoleIds)) {
                roleService.update(new LambdaUpdateWrapper<Role>().set(Role::getIsDefault, Boolean.FALSE).in(Role::getPkid, defaultRoleIds));
            }
        }
        // 如果角色ID为空，则新增
        if (StringUtils.isBlank(roleMenuDTO.getRoleId())) {
            role.setSource(RoleSourceEnum.custom.getValue());
            // 新增角色
            roleService.save(role);
            // 绑定角色权限
            roleMenuMapper.insertBatch(CollectionUtils.convertList(roleMenuDTO.getMenuIds(), menuId -> {
                RoleMenu entity = new RoleMenu();
                entity.setRoleId(role.getPkid());
                entity.setMenuId(menuId);
                return entity;
            }));
        } else {
            // 修改角色
            roleService.updateById(role);
            // 获得角色拥有菜单编号
            Set<String> dbMenuIds = roleMenuMapper.selectList(RoleMenu::getRoleId, roleMenuDTO.getRoleId()).stream().map(RoleMenu::getMenuId).collect(Collectors.toSet());
            // 计算新增和删除的菜单编号
            Collection<String> createMenuIds = CollUtil.subtract(roleMenuDTO.getMenuIds(), dbMenuIds);
            Collection<String> deleteMenuIds = CollUtil.subtract(dbMenuIds, roleMenuDTO.getMenuIds());
            // 执行新增和删除。对于已经授权的菜单，不用做任何处理
            if (CollUtil.isNotEmpty(createMenuIds)) {
                roleMenuMapper.insertBatch(CollectionUtils.convertList(createMenuIds, menuId -> {
                    RoleMenu entity = new RoleMenu();
                    entity.setRoleId(roleMenuDTO.getRoleId());
                    entity.setMenuId(menuId);
                    return entity;
                }));
            }
            if (CollUtil.isNotEmpty(deleteMenuIds)) {
                roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>()
                        .eq(RoleMenu::getRoleId, roleMenuDTO.getRoleId())
                        .in(RoleMenu::getMenuId, deleteMenuIds));
            }
        }
    }
}
