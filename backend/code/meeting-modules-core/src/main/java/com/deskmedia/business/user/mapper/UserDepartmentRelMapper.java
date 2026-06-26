package com.deskmedia.business.user.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.Department;
import com.deskmedia.business.user.entity.UserDepartmentRel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserDepartmentRelMapper extends BaseMapper<UserDepartmentRel> {

    void deleteByuserid(UserDepartmentRel userDepartmentRel);


    /**
     * 获取用户所在部门（含部门领导）
     *
     * @param userId
     * @return java.util.List<com.deskmedia.core.user.entity.Department>
     * @author chenjiacheng
     * @since 2020/6/24 13:41
     */
    List<Department> findDepartmentContainLeaderByUserId(String userId);

    //清空用户部门关联表(系统管理人员不删)
    void clearUserDepartmentRel();

    void deleteBydptid(UserDepartmentRel userDepartmentRel);

    void deleteAll();



    /**
     * 通过人员Id批量删除部门人员关系
     * @param param
     * @return void
     * @author zhouxiong
     * @date 2022年8月20日11:31:23
     */
    void delUserIdAll(Map<String, Object> param);

    List<UserDepartmentRel> findByDepartmentIds(@Param("departmentIds") List<String> departmentIds);

    void deleteByUserIds(@Param("userIds") List<String> userIds);
}
