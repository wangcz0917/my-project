package com.deskmedia.business.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.Permission;


import java.util.List;
import java.util.Map;

public interface PermissionService extends BaseService<Permission> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 删除权限
     *
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/8/28 18:51
     */
    void delAll(List<String> permissionIds);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取模块分页列表
     *
     * @return com.deskmedia.core.user.entity.Permission
     * @Author:guoxiongxiong
     * @Date:2018/7/17 16:01
     */
    IPage<Permission> findPermissionPage(int pageNo, int pageSize, Map<String, Object> params);

    List<Permission> findPermissionListByIds(List<String> permissIds);



    /**
     * 初始化默认模块权限
     * 按照功能模块权限枚举中定义的权限，将其初始化到数据库中
     * @see com.deskmedia.enumer.module.PermissionEnum
     * @author chenjc
     * @date 2024-09-13 15:57
     */
    void saveInitializeDatabase();
}
