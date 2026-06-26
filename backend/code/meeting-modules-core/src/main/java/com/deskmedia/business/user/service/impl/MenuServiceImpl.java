package com.deskmedia.business.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ArrayUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.user.entity.*;
import com.deskmedia.business.user.mapper.MenuMapper;
import com.deskmedia.business.user.service.MenuService;
import com.deskmedia.business.user.service.RoleMenuService;
import com.deskmedia.business.user.service.RoleService;
import com.deskmedia.business.user.service.RoleUserService;
import com.deskmedia.dto.MenuDTO;
import com.deskmedia.enumer.MenuStatusEnum;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.enumer.module.MenuTypeEnum;
import com.deskmedia.exception.OtherException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MenuServiceImpl extends BaseServiceImpl<MenuMapper, Menu> implements MenuService {


    @Autowired
    private MenuMapper menuMapper;
    @Resource
    private RoleService roleService;
    @Resource
    private RoleUserService roleUserService;
    @Resource
    private RoleMenuService roleMenuService;

    @Override
    public List<Menu> getMenuList(MenuDTO menuDTO) {
        LambdaQueryWrapperX<Menu> menuLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        menuLambdaQueryWrapperX.in(CollectionUtil.isNotEmpty(menuDTO.getMenuIds()), Menu::getPkid, menuDTO.getMenuIds());
        menuLambdaQueryWrapperX.eq(menuDTO.getStatus() != null, Menu::getStatus, menuDTO.getStatus());
        menuLambdaQueryWrapperX.like(StringUtils.isNotEmpty(menuDTO.getSearch()), Menu::getName, menuDTO.getSearch());
        menuLambdaQueryWrapperX.orderByAsc(Menu::getSort, BaseEntity::getCreateTime);
        return super.list(menuLambdaQueryWrapperX);
    }

    @Override
    public Boolean saveMenu(MenuDTO menuDTO) {
        Menu menu = BeanUtil.copyProperties(menuDTO, Menu.class);
        if (BaseEntity.invalidPrimaryKey(menuDTO.getPkid())) {
            // 新增菜单
            validateParentMenu(menuDTO.getParentId(), null);
            validateMenu(menuDTO.getParentId(), menuDTO.getPermission(), null);
            return super.save(menu);
        } else {
            // 修改菜单
            validateParentMenu(menuDTO.getParentId(), menuDTO.getPkid());
            validateMenu(menuDTO.getParentId(), menuDTO.getPermission(), menuDTO.getPkid());
            return super.updateById(menu);
        }
    }

    @Override
    public void delAll(List<String> menuIds) {

        if (menuIds == null) {
            return;
        }

        super.removeByIds(menuIds);
    }

    @Override
    public void saveInitializeDatabase() {
        log.info("初始化基础数据，默认功能模块，开始");

        List<Menu> existMenuList = super.list();
        Map<String, Menu> menuMap = new HashMap<>();
        List<Menu> menuList = new ArrayList<>();
        List<Menu> treeMenuList = new ArrayList<>();
        // 将节点加入映射中，方便后续查找
        for (MenuEnum menuEnum : MenuEnum.values()) {
            Menu menu = new Menu();
            menu.setCode(menuEnum.name());
            menu.setName(menuEnum.getMenuName());
            menu.setPermission(menuEnum.getPermission());
            menu.setCategory(menuEnum.getCategory());
            menu.setStatus(Boolean.TRUE);
            menu.setType(menuEnum.getType());
            menu.setIcon(menuEnum.getIcon());
            menu.setPath(menuEnum.getPath());
            menu.setComponent(menuEnum.getComponent());
            menu.setComponentName(menuEnum.getComponentName());
            menu.setVisible(Boolean.TRUE);
            menu.setAlwaysShow(Boolean.TRUE);
            menu.setSort(menuEnum.ordinal());
            menu.setParentCode(menuEnum.getParentMenu() != null ? menuEnum.getParentMenu().name() : null);
            menu.setChildrenMenus(new ArrayList<>());
            menuList.add(menu);
            menuMap.put(menuEnum.name(), menu);
        }

        // 递归建立树
        treeMenuList = assembleMenusTree(menuList);

        if (CollectionUtils.isEmpty(existMenuList)) {
            for (Menu menu : treeMenuList) {
                super.save(menu);
                if (CollectionUtils.isNotEmpty(menu.getChildrenMenus())) {
                    for (Menu childMenu : menu.getChildrenMenus()) {
                        childMenu.setParentId(menu.getPkid());
                        super.save(childMenu);
                        if (CollectionUtils.isNotEmpty(childMenu.getChildrenMenus())) {
                            for (Menu thisChildMenu : childMenu.getChildrenMenus()) {
                                thisChildMenu.setParentId(childMenu.getPkid());
                                super.save(thisChildMenu);
                            }
                        }
                    }
                }
            }
        }

        log.info("初始化基础数据，默认功能模块，结束");
    }


    @Override
    public List<Menu> assembleMenusTree(List<Menu> menuList) {
        if (CollectionUtil.isEmpty(menuList)) {
            return Collections.emptyList();
        }
        Map<String, Menu> menuMap = menuList.stream().collect(Collectors.toMap(Menu::getCode, e -> e, (item1, item2) -> item1));

        // 遍历 menu 菜单，查找不是禁用的菜单，添加到 enabledMenus 结果
        List<Menu> menusTree = new ArrayList<>();// 存下递归搜索过被禁用的菜单，防止重复的搜索
        for (Menu menu : menuList) {
            if (StringUtils.isBlank(menu.getParentCode())) {
                menusTree.add(menu);
            } else {
                Menu parent = menuMap.get(menu.getParentCode());
                if (parent != null) {
                    parent.getChildrenMenus().add(menu);
                }
            }
        }
        return menusTree;
    }

    @Override
    public boolean hasAnyPermissions(String userId, String... permissions) {
        // 如果为空，说明已经有权限
        if (ArrayUtil.isEmpty(permissions)) {
            return true;
        }

        // 获得当前登录的角色。如果为空，说明没有权限
        Set<String> roleIdSet = roleUserService.list(new LambdaQueryWrapperX<RoleUser>().eq(RoleUser::getUserId, userId)).stream().map(RoleUser::getRoleId).collect(Collectors.toSet());
        if (CollUtil.isEmpty(roleIdSet)) {
            return false;
        }
        List<Role> roles = roleService.listByIds(roleIdSet);
        if (CollUtil.isEmpty(roles)) {
            return false;
        }

        // 情况一：遍历判断每个权限，如果有一满足，说明有权限
        for (String permission : permissions) {
            if (hasAnyPermission(roles, permission)) {
                return true;
            }
        }

        // 情况二：如果是超管，也说明有权限
        // return roleService.hasAnySuperAdmin(convertSet(roles, RoleDO::getId));
        return false;
    }

    /**
     * 判断指定角色，是否拥有该 permission 权限
     *
     * @param roles      指定角色数组
     * @param permission 权限标识
     * @return 是否拥有
     */
    private boolean hasAnyPermission(List<Role> roles, String permission) {
        Set<String> menuIds = super.list(new LambdaQueryWrapperX<Menu>().eq(Menu::getPermission, permission)).stream().map(Menu::getPkid).collect(Collectors.toSet());
        // 采用严格模式，如果权限找不到对应的 Menu 的话，也认为没有权限
        if (CollUtil.isEmpty(menuIds)) {
            return false;
        }

        // 判断是否有权限
        Set<String> roleIds = roles.stream().map(Role::getPkid).collect(Collectors.toSet());
        for (String menuId : menuIds) {
            // 获得拥有该菜单的角色编号集合
            Set<String> menuRoleIds = roleMenuService.list(new LambdaQueryWrapperX<RoleMenu>().eq(RoleMenu::getMenuId, menuId)).stream().map(RoleMenu::getRoleId).collect(Collectors.toSet());
            // 如果有交集，说明有权限
            if (CollUtil.containsAny(menuRoleIds, roleIds)) {
                return true;
            }
        }
        return false;
    }

    void validateParentMenu(String parentId, String childId) {
        if (BaseEntity.invalidPrimaryKey(parentId)) {
            return;
        }
        // 不能设置自己为父菜单
        if (parentId.equals(childId)) {
            throw new OtherException("不能设置自己为父菜单");
        }
        Menu menu = menuMapper.selectById(parentId);
        // 父菜单不存在
        if (menu == null) {
            throw new OtherException("父菜单不存在");
        }
        // 父菜单必须是目录或者菜单类型
        if (!MenuTypeEnum.CATALOG.getValue().equals(menu.getType())
                && !MenuTypeEnum.MENU.getValue().equals(menu.getType())) {
            throw new OtherException("父菜单的类型必须是目录或者菜单");
        }
    }

    /**
     * 校验菜单名是否重复
     *
     * @param parentId
     * @param permission
     * @param id
     */
    void validateMenu(String parentId, String permission, String id) {
        Menu menu = menuMapper.selectOne(Menu::getParentId, parentId, Menu::getPermission, permission);
        if (menu == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的菜单
        if (id == null) {
            throw new OtherException("已经存在该名字的菜单");
        }
        if (!menu.getPkid().equals(id)) {
            throw new OtherException("已经存在该名字的菜单");
        }
    }
}
