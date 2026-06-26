package com.deskmedia.business.tenant.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.tenant.entity.Tenant;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface TenantService extends BaseService<Tenant> {

    IPage<Tenant> findPage(Integer pageNum, Integer pageSize, Map<String, Object> sqlCondition);

    List<Tenant> findList(Map<String, Object> sqlCondition);

    void deleteByIds(Set<String> tenantIds);

    void saveTenant(String uploadRoot, Tenant tenant);

    /**
     * 初始化默认租户数据
     * @author chenjc
     * @date 2024-10-08 16:55
     */
    Tenant initDefaultTenantData(String uploadRoot);

}