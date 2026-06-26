package com.deskmedia.business.user.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.Permission;
import com.deskmedia.business.user.entity.RolePermissRel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface RolePermissRelMapper extends BaseMapper<RolePermissRel> {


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
    RolePermissRel findRoleIsHavePermiss(@Param("roleId") String roleId, @Param("mark") String mark);

    /**
     * 获取人员是否有对应标识的权限
     * @param userId
     * @param mark
     * @return
     */
    RolePermissRel findUserIsHavePermiss(@Param("userId") String userId, @Param("mark") String mark);
	
	/**
     * Created with IntelliJ IDEA.
     * Description: 获取具有指定权限的角色
     *
     * @param mark
     * @return com.deskmedia.core.user.entity.RolePermissRel
     * @Author:chenjiacheng
     * @Date:2018/7/19 9:57
     */
    List<RolePermissRel> findHavePermisRoles(@Param("mark") String mark);



    /**
     * Created with IntelliJ IDEA.
     * Description: 获取角色权限
     *
     * @param roleId
     * @param permissId
     * @return com.deskmedia.core.user.entity.RolePermissRel
     * @Author:chenjiacheng
     * @Date:2018/9/13 9:26
     */
    RolePermissRel findRolePermissRel(@Param("roleId") String roleId, @Param("permissId") String permissId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 删除角色权限
     *
     * @param roleId
     * @param permissId
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/10/31 9:31
     */
    void deleteRolePermissRel(@Param("roleId") String roleId, @Param("permissId") String permissId);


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
     * @date 2021/8/11 17:56
     */
    List<RolePermissRel> findRolePermissRelListByRoleIds(@Param("roleIds") List<String> roleIds);
}
