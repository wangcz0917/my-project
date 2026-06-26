package com.deskmedia.business.user.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.RoleRoomRel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface RoleRoomRelMapper extends BaseMapper<RoleRoomRel> {

    /**
     * 根据角色id集合查询会议室id集合数据
     *
     * @param roleIds
     * @return java.util.List<java.lang.Integer>
     * @author yangaodi
     * @date 2021/8/11 17:56
     */
    List<RoleRoomRel> findRoleRoomRelByRoleIds(@Param("roleIds") List<String> roleIds,@Param("userId") String userId);

    /**
     * 通过人员Id批量删除人员关系
     * @param param
     * @return void
     */
    void delUserIdAll(Map<String, Object> param);
}
