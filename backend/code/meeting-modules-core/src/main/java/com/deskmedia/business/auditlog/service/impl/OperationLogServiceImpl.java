package com.deskmedia.business.auditlog.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.auditlog.entity.OperationLog;
import com.deskmedia.business.auditlog.mapper.OperationLogMapper;
import com.deskmedia.business.auditlog.service.OperationLogService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户操作日志 服务实现类
 * </p>
 *
 * @author lyk
 * @since 2025-04-08
 */
@Service
public class OperationLogServiceImpl extends BaseServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

}
