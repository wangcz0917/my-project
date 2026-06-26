package com.deskmedia.business.user.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.UserDetail;

import java.util.List;

public interface UserDetailService extends BaseService<UserDetail> {

    UserDetail findByUserId(String userId);

    List<UserDetail> findListByUserIds(List<String> userIds);

    /**
     * 保存用户详细信息 根据主键是否为空进行添加或修改
     * @param userId 用户id不能为空
     * @param userDetail
     * @return void
     * @author chenjc
     * @date 2023/10/18 19:50
     */
    void saveUserDetail(String userId, UserDetail userDetail);

}
