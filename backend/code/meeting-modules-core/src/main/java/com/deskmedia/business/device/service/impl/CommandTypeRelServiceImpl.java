package com.deskmedia.business.device.service.impl;


import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.device.entity.CommandTypeRel;
import com.deskmedia.business.device.mapper.CommandTypeRelMapper;
import com.deskmedia.business.device.service.ICommandTypeRelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-19
 */
@Service
public class CommandTypeRelServiceImpl extends BaseServiceImpl<CommandTypeRelMapper, CommandTypeRel> implements ICommandTypeRelService {
    @Autowired
    private CommandTypeRelMapper commandTypeRelMapper;

    @Override
    public void deleteByPid(String id) {
        commandTypeRelMapper.deleteByPid(id);
    }

    @Override
    public void deleteByPidOrCid(String id) {
        commandTypeRelMapper.deleteByPidOrCid(id);
    }
}
