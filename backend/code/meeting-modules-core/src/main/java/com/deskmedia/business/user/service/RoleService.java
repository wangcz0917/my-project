package com.deskmedia.business.user.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.Permission;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.enumer.module.DefaultRolePermissionEnum;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface RoleService extends BaseService<Role> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取所有角色
     *
     * @param
     * @return java.util.List<com.deskmedia.core.user.entity.Role>
     * @Author:chenjiacheng
     * @Date:2018/9/12 14:10
     */
    List<Role> findRoleList();


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取角色拥有的所有权限名
     *
     * @param roleId
     * @return java.util.List<java.util.Map < java.lang.String, java.lang.Object>>
     * @Author:chenjiacheng
     * @Date:2018/9/12 17:52
     */
    List<String> findRolePermissionIdList(String roleId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 修改用户权限
     *
     * @param params
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/12 18:24
     */
    void updateRolePermission(JSONObject params);


    /**
     * Created with IntelliJ IDEA.
     * Description: 删除角色
     *
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/8/28 18:51
     */
    void delAll(List<String> permissionIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据类型获取角色
     *
     * @param
     * @return java.util.List<com.deskmedia.core.user.entity.Role>
     * @Author:guoxiongxiong
     * @Date:2018/9/12 14:10
     */
    List<Role> findRoleListByParams(Map<String, Object> params);


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据类型获取默认角色
     *
     * @Author:chenjiacheng
     * @Date:2018/12/4 10:14
     */
    Role findDefaultRoleByType(Integer type);

    /**
     * 根据权限标识查询对应的角色信息
     *
     * @param flag
     * @return java.util.List<com.deskmedia.core.user.entity.Role>
     * @author yangaodi
     * @date 2021/7/31 14:15
     */
    List<Role> findCommonRoleList(String flag);

    List<Role> findRoleListByRoleIds(List<String> roleIds);

    Map<String, List<Permission>> findRolePermissionListByRoleIds(List<String> roleIds);

    List<Role> findListByPermissionIdentify(String permissionIdentify);

    /**
     * 初始化指定角色及权限
     * 按照角色枚举中定义的角色与他们的权限，将其初始化到数据库中
     *
     * @author chenjc
     * @date 2024-09-13 15:54
     * @see com.deskmedia.enumer.module.DefaultRolePermissionEnum
     */
    void saveInitializeRole(List<DefaultRolePermissionEnum> defaultRolePermissionEnumList);

    /**
     * 根据角色code获取角色信息
     *
     * @param code
     * @return
     */
    Role getRoleByCode(String code);

    List<String> findRoleNameByUserId(String userId);
}
