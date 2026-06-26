package com.deskmedia.business.user.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.RoleRoomRel;

import java.util.List;

public interface RoleRoomRelService extends BaseService<RoleRoomRel> {

    /**
     * 根据角色id集合查询会议室id集合数据
     *
     * @param roleIds
     * @return java.util.List<java.lang.Integer>
     * @author yangaodi
     * @date 2021/8/11 17:53
     */
    List<RoleRoomRel> findRoleRoomRelByRoleIds(List<String> roleIds,String userId);

    /**
     * 修改且保存
     * @param roleRoomRel
     */
    void updateRoleRoomRel(RoleRoomRel roleRoomRel);
}
