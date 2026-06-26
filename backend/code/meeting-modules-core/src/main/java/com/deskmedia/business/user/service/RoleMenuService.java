package com.deskmedia.business.user.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.Menu;
import com.deskmedia.business.user.entity.RoleMenu;
import com.deskmedia.dto.RoleMenuDTO;

import java.util.List;
import java.util.Set;

public interface RoleMenuService extends BaseService<RoleMenu> {

    /**
     * 根据角色id获取菜单id集合
     *
     * @param roleIds
     * @return
     */
    Set<String> getRoleMenuListByRoleId(Set<String> roleIds);

    /**
     * 分配角色菜单
     * @param roleMenuDTO
     */
    void assignRoleMenu(RoleMenuDTO roleMenuDTO);

}
