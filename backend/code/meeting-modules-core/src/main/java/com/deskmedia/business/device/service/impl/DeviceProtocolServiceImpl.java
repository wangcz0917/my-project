package com.deskmedia.business.device.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.device.entity.DeviceCommand;
import com.deskmedia.business.device.entity.DeviceProtocol;
import com.deskmedia.business.device.mapper.DeviceProtocolMapper;
import com.deskmedia.business.device.service.ICommandTypeService;
import com.deskmedia.business.device.service.IDeviceCommandService;
import com.deskmedia.business.device.service.IDeviceProtocolService;
import com.deskmedia.dto.AndroidParamDTO;
import com.deskmedia.dto.ExecuteCommandDTO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-12
 */
@Service
public class DeviceProtocolServiceImpl extends BaseServiceImpl<DeviceProtocolMapper, DeviceProtocol> implements IDeviceProtocolService {
    @Autowired
    private IDeviceProtocolService deviceProtocolService;
    @Autowired
    private ICommandTypeService commandTypeService;
    @Autowired
    private IDeviceCommandService deviceCommandService;

    @Override
    public IPage<DeviceProtocol> getDeviceProtocolPage(int current, int size, DeviceProtocol deviceProtocol) {
        IPage<DeviceProtocol> page = new Page<>(current, size);
        return deviceProtocolService.page(page);
    }

    @Override
    public void sendCommand(String id) {
        DeviceCommand deviceCommand = deviceCommandService.getById(id);
        AndroidParamDTO androidParamDTO = new AndroidParamDTO();
        androidParamDTO.setDeviceId(deviceCommand.getDeviceId());
        androidParamDTO.setActionId(deviceCommand.getActionId());
        List<ExecuteCommandDTO> executeCommandDTOS = commandTypeService.executeCommand(androidParamDTO);
        ExecuteCommandDTO exec = new ExecuteCommandDTO();
        exec.getCommandGroupMap(executeCommandDTOS);
    }
}
