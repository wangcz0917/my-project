package com.deskmedia.business.device.mapper;


import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.device.entity.DeviceCommand;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-16
 */
@Mapper
public interface DeviceCommandMapper extends BaseMapper<DeviceCommand> {


    DeviceCommand getComboDevice(@Param("name")String name, @Param("deviceType")int deviceType, @Param("actionId")int actionId);
}
