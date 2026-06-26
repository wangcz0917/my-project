package com.deskmedia.business.auditlog.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.auditlog.entity.LoginLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {
}
