package com.deskmedia.business.device.service.impl;


import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.device.entity.CommandName;
import com.deskmedia.business.device.mapper.CommandNameMapper;
import com.deskmedia.business.device.service.ICommandNameService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 命令名 服务实现类
 * </p>
 *
 * @author Jun
 * @since 2019-09-05
 */
@Service
public class CommandNameServiceImpl extends BaseServiceImpl<CommandNameMapper, CommandName> implements ICommandNameService {

}
