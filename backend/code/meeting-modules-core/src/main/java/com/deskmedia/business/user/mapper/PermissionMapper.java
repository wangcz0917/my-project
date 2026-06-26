package com.deskmedia.business.user.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.Permission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {


    IPage<Permission> findPermissionPage(IPage<Permission> page, @Param("params") Map<String, Object> params);


    List<Permission> findPermissionListByIds(@Param("permissIds") List<String> permissIds);
}
