package com.deskmedia.business.device.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.device.entity.DeviceCommand;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-16
 */
public interface IDeviceCommandService extends BaseService<DeviceCommand> {

    //根据名称获取组合设备
    DeviceCommand getComboDevice(String name , int deviceType, int actionId);
}
