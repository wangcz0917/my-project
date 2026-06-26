package com.deskmedia.business.device.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.device.entity.DeviceProtocol;


/**
 * <p>
 * 服务类
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-12
 */
public interface IDeviceProtocolService extends BaseService<DeviceProtocol> {

    /**
     * 分页查询设备协议
     *
     * @param current   当前页码
     * @param size   每页多少条记录
     * @param deviceProtocol 设备协议对象
     * @return
     */
    IPage<DeviceProtocol> getDeviceProtocolPage(int current, int size, DeviceProtocol deviceProtocol);


    void sendCommand(String id);

}
