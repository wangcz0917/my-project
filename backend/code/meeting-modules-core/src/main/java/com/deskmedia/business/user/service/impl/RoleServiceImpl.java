package com.deskmedia.business.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.user.entity.*;
import com.deskmedia.business.user.mapper.RoleMapper;
import com.deskmedia.business.user.service.*;
import com.deskmedia.enumer.RoleSourceEnum;
import com.deskmedia.enumer.module.DefaultRolePermissionEnum;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.enumer.module.PermissionEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
public class RoleServiceImpl extends BaseServiceImpl<RoleMapper, Role> implements RoleService {


    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private PermissionService permissionService;
    @Autowired
    private RolePermissRelService rolePermissRelService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private ModuleService moduleService;
    @Autowired
    private MenuService menuService;
    @Autowired
    private RoleMenuService roleMenuService;


    @Override
    public List<Role> findRoleList() {
        return roleMapper.findRoleList();
    }

    @Override
    public List<String> findRolePermissionIdList(String roleId) {
        return roleMapper.findRolePermissionIdList(roleId);
    }


    @Override
    public void updateRolePermission(JSONObject params) {

        //集合不能为空
        if (params == null || params.isEmpty()) {
            return;
        }

        JSONObject roleJSON = params.getJSONObject("role");
        JSONArray menuArray = params.getJSONArray("menuArray");

        //角色ID
        String roleId = roleJSON.getString("roleId");
        String roleName = roleJSON.getString("roleName");
        String roleInfo = roleJSON.getString("roleInfo");
        Integer roleType = roleJSON.getInteger("roleType");
        Integer roleOrder = roleJSON.getInteger("roleOrder");
        Boolean isDefault = roleJSON.getBoolean("isDefault");


        //如果该角色为默认角色则将其他默认角色改为非默认
        if (isDefault) {
            roleMapper.updataRoleNotDefaultByRoleType(roleType);
        }

        //保存或更新角色信息
        Role role = new Role();
        role.setType(roleType);
        role.setName(roleName);
        role.setRemark(roleInfo);
        role.setSort(roleOrder);
        role.setPkid(roleId);
        role.setIsDefault(isDefault);
        if (StringUtils.isEmpty(role.getPkid())) {
            this.save(role);
        } else {
            super.updateById(role);
        }


        //更新角色权限
        for (int i = 0, len = menuArray.size(); i < len; i++) {

            JSONObject menuJson = menuArray.getJSONObject(i);

            JSONArray permissionArray = menuJson.getJSONArray("permissionArray");

            JSONArray rolePermissionArray = menuJson.getJSONArray("rolePermissionArray");

            for (int j = 0, permissionLen = permissionArray.size(); j < permissionLen; j++) {

                JSONObject permissionJson = permissionArray.getJSONObject(j);

                String permissionId = permissionJson.getString("id");

                //获取权限信息
                Permission permission = permissionService.getById(permissionId);

                //角色权限信息
                RolePermissRel rolePermissRel = rolePermissRelService.findRolePermissRel(role.getPkid(), permission.getPkid());

                //判断是否有该权限
                if (rolePermissionArray.contains(permissionId)) {

                    if (rolePermissRel == null) {

                        rolePermissRel = new RolePermissRel();
                        rolePermissRel.setPermissId(permission.getPkid());
                        rolePermissRel.setRoleId(role.getPkid());

                        rolePermissRelService.save(role.getPkid(), permission.getPkid());

                    }

                } else {

                    rolePermissRelService.deleteRolePermissRel(role.getPkid(), permission.getPkid());
                }

            }

        }
    }


    @Override
    public void delAll(List<String> permissionIds) {

        if (permissionIds == null) {
            return;
        }

        for (String id : permissionIds) {
//            RoleUser roleUser = new RoleUser();
//            roleUser.setRoleId(id);
            roleUserService.remove(new LambdaQueryWrapperX<RoleUser>()
                    .eq(RoleUser::getRoleId, id));
//            RolePermissRel rolePermissRel = new RolePermissRel();
//            rolePermissRel.setRoleId(id);
            rolePermissRelService.remove(new LambdaQueryWrapperX<RolePermissRel>()
                    .eq(RolePermissRel::getRoleId, id));
            super.removeById(id);
        }
    }

    @Override
    public List<Role> findRoleListByParams(Map<String, Object> params) {
        return roleMapper.findRoleListByParams(params);
    }

    @Override
    public Role findDefaultRoleByType(Integer type) {
        return roleMapper.findDefaultRoleByType(type);
    }

    @Override
    public List<Role> findCommonRoleList(String flag) {
        // 根据会议人员权限标识查询权限数据
        Permission permission = permissionService.getOne(new LambdaQueryWrapperX<Permission>()
                .eq(Permission::getIdentity, flag));
        // 判断权限标识资料是否为空
        if (permission == null) {
            // 返回空的数据
            return new ArrayList<>();
        }
        // 根据权限id查询对应的角色表数据信息
        List<RolePermissRel> rolePermissRels = rolePermissRelService.list(new LambdaQueryWrapperX<RolePermissRel>()
                .eq(RolePermissRel::getPermissId, permission.getPkid()));
        // 判断对应的角色表数据是否为空
        if (rolePermissRels == null || rolePermissRels.size() == 0) {
            // 返回空的数据
            return new ArrayList<>();
        }
        // 角色id集合
        List<String> roleIds = rolePermissRels.stream().map(RolePermissRel::getRoleId).collect(Collectors.toList());
        // 根据角色id集合数据查询角色集合信息
        List<Role> roleList = roleIds.size() > 0 ? roleMapper.findRoleListByRoleIds(roleIds) : new ArrayList<>();
        // 返回数据
        return roleList;
    }


    @Override
    public List<Role> findRoleListByRoleIds(List<String> roleIds) {
        if (CollUtil.isEmpty(roleIds)) {
            return new ArrayList<>();
        }
        return roleMapper.findRoleListByRoleIds(roleIds);
    }

    @Override
    public Map<String, List<Permission>> findRolePermissionListByRoleIds(List<String> roleIds) {


        Map<String, List<Permission>> map = new ConcurrentHashMap<>();

        //获取每个角色所拥有的权限
        List<RolePermissRel> userRolePermissionList = rolePermissRelService.findPermissionListByRoleIds(roleIds);
        //获取每个每个权限的详细信息
        List<String> userRolePermissionIds = userRolePermissionList.parallelStream().map(RolePermissRel::getPermissId).collect(Collectors.toList());
        Map<String, Permission> permissionIdToSelfMap = permissionService.findPermissionListByIds(userRolePermissionIds).parallelStream().collect(Collectors.toMap(BaseEntity::getPkid, o -> o, (o1, o2) -> o1));
        //设置角色权限的权限详细信息
        userRolePermissionList.parallelStream().forEach(rolePermissRel -> rolePermissRel.setPermission(permissionIdToSelfMap.get(rolePermissRel.getPermissId())));

        //将权限按角色分类
        Map<String, List<RolePermissRel>> rolePermissMap = userRolePermissionList.parallelStream().collect(Collectors.groupingBy(RolePermissRel::getRoleId));

        rolePermissMap.forEach((roleId, userRolePermissionList2) -> {
            map.put(roleId, userRolePermissionList2.parallelStream().map(RolePermissRel::getPermission).collect(Collectors.toList()));
        });

        return map;
    }


    @Override
    public List<Role> findListByPermissionIdentify(String permissionIdentify) {
        return roleMapper.findListByPermissionIdentify(permissionIdentify);
    }


    @Override
    public void saveInitializeRole(List<DefaultRolePermissionEnum> defaultRoleMenuEnumList) {

        if (CollUtil.isEmpty(defaultRoleMenuEnumList)) {
            return;
        }
        //已存在的角色名
        Set<String> existRoleNames = super.list(new LambdaQueryWrapperX<Role>()
                        .in(Role::getName, defaultRoleMenuEnumList.stream().map(DefaultRolePermissionEnum::getName).collect(Collectors.toSet())))
                .stream().map(Role::getName).collect(Collectors.toSet());
        // 获取权限标识
        List<MenuEnum> menuEnumList = defaultRoleMenuEnumList.stream().flatMap(e -> e.getMenuEnumList().stream()).collect(Collectors.toList());
        // 获取菜单唯一标识集合
        List<String> menuEnumNames = menuEnumList.stream().map(MenuEnum::getPermission).collect(Collectors.toList());
        List<Menu> menuList = menuService.list(new LambdaQueryWrapperX<Menu>()
                .in(Menu::getPermission, menuEnumNames));
        //每个权限枚举对应的权限数据对象
        Map<String, Menu> menuMap = menuList.parallelStream().filter(e -> org.apache.commons.lang3.StringUtils.isNotBlank(e.getPermission())).collect(Collectors.toMap(Menu::getPermission, e -> e));
        //转为默认角色数据对象（忽略已存在的角色）
        List<Role> defaultRoleList = new ArrayList<>();
        for (DefaultRolePermissionEnum defaultRolePermissionEnum : defaultRoleMenuEnumList) {

            if (existRoleNames.contains(defaultRolePermissionEnum.getName())) {
                continue;
            }
            Role role = new Role();
            role.setPkid(defaultRolePermissionEnum.getId());
            role.setName(defaultRolePermissionEnum.getName());
            role.setCode(defaultRolePermissionEnum.getCode());
            role.setSource(RoleSourceEnum.INTERNAL.getValue());
            role.setRemark(defaultRolePermissionEnum.getName());
            role.setType(defaultRolePermissionEnum.getRoleType().getValue());
            role.setIsDefault(Optional.ofNullable(defaultRolePermissionEnum.getDefault()).orElse(false));

            // 获取这个角色的权限列表
            List<RoleMenu> roleMenuList = Optional.ofNullable(defaultRolePermissionEnum.getMenuEnumList())
                    .orElse(Collections.emptyList())
                    .stream()
                    .map(e -> menuMap.get(e.getPermission()))
                    .filter(Objects::nonNull)
                    .map(e -> new RoleMenu().setRoleId(role.getPkid()).setMenuId(e.getPkid()))
                    .collect(Collectors.toList());
            role.setRoleMenuList(roleMenuList);
            defaultRoleList.add(role);
        }


        if (CollUtil.isNotEmpty(defaultRoleList)) {
            //保存这些角色
            super.saveBatch(defaultRoleList);
            //保存这些角色的权限关联
            roleMenuService.saveBatch(defaultRoleList.stream().flatMap(e -> e.getRoleMenuList().stream()).collect(Collectors.toList()));
        }



    }


    @Override
    public Role getRoleByCode(String code) {
        return super.getOne(new LambdaQueryWrapperX<Role>().eqIfPresent(Role::getCode, code));
    }

    @Override
    public List<String> findRoleNameByUserId(String userId) {
        return roleMapper.findRoleNameByUserId(userId);
    }
}
