package com.deskmedia.business.user.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.UserPositionRel;

public interface UserPositionRelService extends BaseService<UserPositionRel> {

    /**
     * 删除人员职务关联信息
     *
     * @param pkid
     */
    void deleteByUserid(String pkid);
}
