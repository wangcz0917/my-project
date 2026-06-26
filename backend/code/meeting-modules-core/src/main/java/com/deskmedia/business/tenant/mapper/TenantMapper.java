package com.deskmedia.business.tenant.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.tenant.entity.Tenant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface TenantMapper extends BaseMapper<Tenant> {

    IPage<Tenant> findPage(IPage<Tenant> page, @Param("sqlCondition") Map<String, Object> sqlCondition);

    List<Tenant> findListByParams(@Param("sqlCondition") Map<String, Object> sqlCondition);

}