package com.deskmedia.business.tenant.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.tenant.entity.TenantNode;
import com.deskmedia.enumer.PermitStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TenantNodeMapper extends BaseMapper<TenantNode> {


    List<TenantNode> findListByNodeIds(@Param("nodeIds") List<String> nodeIds);


    void updateNodePermitStatus(@Param("nodeId") String nodeId, @Param("permitStatusEnum") PermitStatus permitStatusEnum);

    Integer checkSystemNodePermitOverMax(@Param("nodeTypes") List<Integer> nodeTypes);

}