package com.deskmedia.business.user.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.UserDepartmentRel;

import java.util.List;

public interface UserDepartmentRelService extends BaseService<UserDepartmentRel> {

    /**
     * 根据dptid删除人员部门关联信息
     *
     * @param pkid
     */
    void deleteByDptID(String pkid);


    List<UserDepartmentRel> findByDepartmentIds(List<String> departmentIds);

    void deleteByUserIds(List<String> userIds);
}
