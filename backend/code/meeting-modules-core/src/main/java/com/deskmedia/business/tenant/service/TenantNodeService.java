package com.deskmedia.business.tenant.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.tenant.entity.TenantNode;


import java.util.List;

public interface TenantNodeService extends BaseService<TenantNode> {



    List<TenantNode> findListByNodeIds(List<String> nodeIds);


    TenantNode findTenantNode(String tenantId, String nodeId, Boolean permitStatus);



    /**
     * 修改租户终端许可状态
     * @param tenantId
     * @param nodeId
     * @param permitStatus
     */
    void updateNodePermitStatus(String tenantId, String nodeId, Boolean permitStatus);



    /**
     * 获取租户中已授权的终端总数
     * @return java.lang.Integer
     * @author chenjc
     * @date 6/9/2024 10:22
     */
    Boolean checkSystemNodePermitOverMax();



}