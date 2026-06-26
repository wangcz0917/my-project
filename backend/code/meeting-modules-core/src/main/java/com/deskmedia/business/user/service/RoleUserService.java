package com.deskmedia.business.user.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.RoleUser;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface RoleUserService extends BaseService<RoleUser> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取用户角色
     *
     * @param
     * @return java.util.List<com.deskmedia.core.user.entity.Role>
     * @Author:guoxiongxiong
     * @Date:2018/9/12 14:10
     */
    List<RoleUser> findRoleUserList(Map<String, Object> params);

    /**
     * Created with IntelliJ IDEA.
     * Description:保存用户角色
     *
     * @param
     * @return java.util.List<com.deskmedia.core.user.entity.Role>
     * @Author:guoxiongxiong
     * @Date:2018/9/12 14:10
     */
    void SetUserRole(String userId, List<String> roleIds);

    void delUserRole(String userId, String roleId);

    void addUserRole(String userId, String roleId);
    /**
     * 根据用户编号获取角色id集合
     *
     * @params: userId
     * @return: List<Integer>
     * @author: huangqiang
     * @date: 2019/5/22-17:26
     * @description 根据用户编号获取角色id集合
     */
    Set<String> getRoleIdsByUserId(String userId);

    /**
     * 根据人员id集合数据查询所有对应的角色数据
     *
     * @param userIds
     * @return java.util.List<com.deskmedia.core.user.entity.RoleUser>
     * @author yangaodi
     * @date 2021/7/13
     */
    List<RoleUser> findRoleUserListByUserIds(List<String> userIds);

    /**
     * 根据角色id集合数据查询所有对应的角色数据
     *
     * @param roleIds
     * @return java.util.List<com.deskmedia.core.user.entity.RoleUser>
     * @author yangaodi
     * @date 2021/7/17
     */
    List<RoleUser> findRoleUserListByRoleIds(List<String> roleIds);

    /**
     * 根据人员id与角色权限标识查询人员是否有这个权限
     *
     * @param userId
     * @param permission
     * @return boolean
     * @author yangaodi
     * @date 2021/8/11 17:41
     */
    boolean findUserToRolePermission(String userId, String permission);

    /**
     * 是则查询所有属于会务管理员角色权限的人员id集合
     *
     * @param permission
     * @return java.util.List<java.lang.Integer>
     * @author yangaodi
     * @date 2021/8/11 18:27
     */
    List<String> findUserIdsByPermission(String permission);

    /**
     * 批量为用户分配角色
     *
     * @param userIds
     * @param roleIds
     * @return void
     * @author yangaodi
     * @date 2022/2/24 14:10:40
     */
    void setBatchUserRole(List<String> userIds, List<String> roleIds);

}
