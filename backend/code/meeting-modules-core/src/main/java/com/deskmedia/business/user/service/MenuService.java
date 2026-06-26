package com.deskmedia.business.user.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.Menu;
import com.deskmedia.dto.MenuDTO;

import java.util.List;
import java.util.Set;

public interface MenuService extends BaseService<Menu> {

    /**
     * 获取菜单集合
     *
     * @param menuIds
     * @return
     */
    List<Menu> getMenuList(MenuDTO menuDTO);

    /**
     * 保存菜单
     *
     * @param menuDTO
     * @return
     */
    Boolean saveMenu(MenuDTO menuDTO);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除菜单
     *
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/8/28 18:51
     */
    void delAll(List<String> menuIds);

    /**
     * 初始化默认菜单权限
     * 按照菜单权限枚举中定义的权限，将其初始化到数据库中
     */
    void saveInitializeDatabase();

    /**
     * 组装菜单列表
     *
     * @param menuList
     * @return
     */
    List<Menu> assembleMenusTree(List<Menu> menuList);

    /**
     * 判断用户是否包含权限
     *
     * @param userId
     * @param permissions
     * @return
     */
    public boolean hasAnyPermissions(String userId, String... permissions);

}
