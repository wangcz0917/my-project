package com.deskmedia.business.user.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.RoleUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface RoleUserMapper extends BaseMapper<RoleUser> {

    public List<RoleUser> findRoleUserList(Map<String, Object> params);

    /**
     * Description: 通过人员id批量删除人物角色
     *
     * @Author Lidx -> 2018/12/7 16:25
     */
    void delAll(Map<String, Object> param);

    /**
     * 根据人员id集合数据查询所有对应的角色数据
     *
     * @param userIds
     * @return java.util.List<com.deskmedia.core.user.entity.RoleUser>
     * @author yangaodi
     * @date 2021/7/13
     */
    List<RoleUser> findRoleUserListByUserIds(@Param("userIds") List<String> userIds);

    /**
     * 根据角色id集合数据查询所有对应的角色数据
     *
     * @param roleIds
     * @return java.util.List<com.deskmedia.core.user.entity.RoleUser>
     * @author yangaodi
     * @date 2021/7/17
     */
    List<RoleUser> findRoleUserListByRoleIds(@Param("roleIds") List<String> roleIds);

    /**
     * 是则查询所有属于会务管理员角色权限的人员id集合
     *
     * @param permission
     * @return java.util.List<java.lang.Integer>
     * @author yangaodi
     * @date 2021/8/11 18:29
     */
    List<String> findUserIdsByPermission(@Param("permission") String permission);

    List<RoleUser> findUsersHavePermiss(@Param("mark")String mark);
}
