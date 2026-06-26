package com.deskmedia.business.device.service;


import com.deskmedia.base.BaseService;
import com.deskmedia.business.device.entity.CommandTypeRel;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-19
 */
public interface ICommandTypeRelService extends BaseService<CommandTypeRel> {

    void deleteByPid(String id);

    void deleteByPidOrCid(String id);
}
