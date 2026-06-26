package com.deskmedia.business.device.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.device.entity.DeviceCommand;
import com.deskmedia.business.device.mapper.DeviceCommandMapper;
import com.deskmedia.business.device.service.IDeviceCommandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-16
 */
@Service
public class DeviceCommandServiceImpl extends BaseServiceImpl<DeviceCommandMapper, DeviceCommand> implements IDeviceCommandService {

    @Autowired
    private DeviceCommandMapper deviceCommandMapper;

    @Override
    public DeviceCommand getComboDevice(String name, int deviceType, int actionId) {
        return deviceCommandMapper.getComboDevice(name, deviceType, actionId);
    }
}
