package com.deskmedia.business.user.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.Permission;
import com.deskmedia.business.user.entity.RolePermissRel;

import java.util.List;

public interface RolePermissRelService extends BaseService<RolePermissRel> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取角色是否有对应标识的权限
     *
     * @param roleId
     * @param mark
     * @return com.deskmedia.core.user.entity.RolePermissRel
     * @Author:chenjiacheng
     * @Date:2018/7/19 9:57
     */
    boolean findRoleIsHavePermiss(String roleId, String mark);

	/**
     * 获取人员是否有对应标识的权限
     * @param userId
     * @param mark
     * @return
     */
    boolean findUserIsHavePermiss(String userId, String mark);

    List<String> findUsersHavePermiss(String mark);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取具有指定权限的角色
     *
     * @param mark
     * @return com.deskmedia.core.user.entity.RolePermissRel
     * @Author:chenjiacheng
     * @Date:2018/7/19 9:57
     */
    List<RolePermissRel> findHavePermisRoles(String mark);


    /**
     * Created with IntelliJ IDEA.
     * Description:
     *
     * @param roleId
     * @param permissId
     * @return com.deskmedia.core.user.entity.RolePermissRel
     * @Author:chenjiacheng
     * @Date:2018/9/13 9:26
     */
    RolePermissRel findRolePermissRel(String roleId, String permissId);


    /**
     * Created with IntelliJ IDEA.
     * Description:
     *
     * @param roleId
     * @param permissId
     * @return com.deskmedia.core.user.entity.RolePermissRel
     * @Author:chenjiacheng
     * @Date:2018/9/13 9:26
     */
    void deleteRolePermissRel(String roleId, String permissId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存用户权限
     *
     * @param roleId
     * @param permissId
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/13 15:24
     */
    void save(String roleId, String permissId);


    /**
     * 获取角色的权限列表
     * @author chenjiacheng
     * @since 2020/9/11 13:48
     * @param roleId
     * @return void
     */
    List<Permission> findPermissionByRoleId(String roleId);

    /**
     * 根据角色id集合查询权限id集合数据
     *
     * @param roleIds
     * @return java.util.List<java.lang.Integer>
     * @author yangaodi
     * @date 2021/8/11 17:53
     */
    List<String> findPerIdsByRoleIds(List<String> roleIds);

    List<RolePermissRel> findPermissionListByRoleIds(List<String> roleIds);
}
