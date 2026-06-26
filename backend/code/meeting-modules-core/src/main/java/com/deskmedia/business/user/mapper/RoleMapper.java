package com.deskmedia.business.user.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface RoleMapper extends BaseMapper<Role> {


    List<Role> findRoleList();

    List<Role> findRoleListByParams(Map<String, Object> params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取角色拥有的所有权限名
     * @param roleId
     * @Author:chenjiacheng
     * @Date:2018/9/12 17:52
     */
    List<String> findRolePermissionIdList(String roleId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 将指定类型下的默认角色改为非默认角色
     *
     * @param roleType
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/10/10 16:41
     */
    void updataRoleNotDefaultByRoleType(Integer roleType);


    Role findDefaultRoleByType(Integer type);

    /**
     * 根据角色id集合数据查询角色集合信息
     *
     * @param roleIds
     * @return java.util.List<com.deskmedia.core.user.entity.Role>
     * @author yangaodi
     * @date 2021/7/31 14:19
     */
    List<Role> findRoleListByRoleIds(@Param("roleIds") List<String> roleIds);

    List<Role> findListByPermissionIdentify(@Param("permissionIdentify") String permissionIdentify);

    List<String> findRoleNameByUserId(@Param("userId") String userId);

}
