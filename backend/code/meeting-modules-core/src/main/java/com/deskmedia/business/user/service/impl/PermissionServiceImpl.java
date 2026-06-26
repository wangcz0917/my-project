package com.deskmedia.business.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.user.entity.Module;
import com.deskmedia.business.user.entity.Permission;
import com.deskmedia.business.user.entity.RolePermissRel;
import com.deskmedia.business.user.mapper.PermissionMapper;
import com.deskmedia.business.user.service.ModuleService;
import com.deskmedia.business.user.service.PermissionService;
import com.deskmedia.business.user.service.RolePermissRelService;
import com.deskmedia.enumer.module.PermissionEnum;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Service
public class PermissionServiceImpl extends BaseServiceImpl<PermissionMapper, Permission> implements PermissionService {

    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private RolePermissRelService rolePermissRelService;
    @Autowired
    private ModuleService moduleService;

    @Override
    public void delAll(List<String> permissionIds) {

        if (permissionIds == null) {
            return;
        }
        for (String id : permissionIds) {
            RolePermissRel rolePermissRel = new RolePermissRel();
            rolePermissRel.setRoleId(id);
            rolePermissRelService.removeById(rolePermissRel.getPkid());
        }
        permissionIds.forEach(super::removeById);
    }

    @Override
    public IPage<Permission> findPermissionPage(int pageNo, int pageSize, Map<String, Object> params) {
        IPage<Permission> page = new Page<>(pageNo, pageSize);
        return permissionMapper.findPermissionPage(page, params);
    }

    @Override
    public List<Permission> findPermissionListByIds(List<String> permissIds) {
        if (CollUtil.isEmpty(permissIds)) {
            return new ArrayList<>();
        }
        return permissionMapper.findPermissionListByIds(permissIds);
    }


    @Override
    public void saveInitializeDatabase() {

        List<Module> moduleList = moduleService.list();
        Map<String, Module> moduleIdMap = moduleList.parallelStream().collect(Collectors.toMap(Module::getPkid, e -> e, (e1, e2) -> e1));
        Map<String, Module> moduleNoMap = moduleList.parallelStream().collect(Collectors.toMap(Module::getNo, e -> e, (e1, e2) -> e1));

        List<Permission> existPermissionList = super.list();
        existPermissionList.parallelStream().forEach(e -> e.setModule(moduleIdMap.get(e.getModuleId())));
        //去除不属于任何模块的权限
        existPermissionList.removeIf(e -> e.getModule() == null);
        //以模块标识加权限标识为key，防止不同模块中的权限标识相同
        Map<String, Permission> existPermissionMap = existPermissionList.parallelStream().collect(Collectors.toMap(e -> e.getModule().getNo().concat(e.getIdentity()), e -> e, (e1, e2) -> e1));

        List<Permission> addPermissionList = Stream.of(PermissionEnum.values()).parallel().map((permissionEnum) -> {
            Module module = moduleNoMap.get(permissionEnum.getModuleEnum().name());
            //权限所属的模块必须有效
            if (module == null || BaseEntity.invalidPrimaryKey(module.getPkid())) {
                return null;
            }
            //已存在的权限不要重复添加
            if (existPermissionMap.containsKey(permissionEnum.getModuleEnum().name().concat(permissionEnum.getPermissionIdentify()))) {
                return null;
            }


            Permission permission = new Permission();
            permission.setName(permissionEnum.getPermissionName());
            permission.setRemark(permissionEnum.getPermissionRemark());
            permission.setIdentity(permissionEnum.getPermissionIdentify());
            permission.setModuleId(module.getPkid());
            return permission;
        }).filter(Objects::nonNull).collect(Collectors.toList());


        super.saveBatch(addPermissionList);
    }
}
