package com.deskmedia.business.device.mapper;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.device.entity.CommandType;
import com.deskmedia.dto.CommandTypeGroupDTO;
import com.deskmedia.dto.ExecuteCommandDTO;
import com.deskmedia.dto.GroupDeviceOptionDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * <p>
 * 命令类型 Mapper 接口
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-16
 */
@Mapper
public interface CommandTypeMapper extends BaseMapper<CommandType> {

    /**
     * 查询设备列表 包含开关命令以及设备协议
     *
     * @param current
     * @param size
     * @param commandType
     * @return
     */
    IPage<CommandType> getCommandTypesPage(IPage<CommandType> page, @Param("query") CommandType commandType);

    /**
     * 查询设备列表 包含开关命令以及设备协议（不分页）
     *
     * @param commandType
     * @return
     */
    List<CommandType> getCommandTypesList(@Param("query") CommandType commandType);

    /**
     * 得到组合设备
     *
     * @param commandId
     * @param isGroupDevice 是否是组合设备是 true 否 false
     * @return
     */
    List<GroupDeviceOptionDTO> getGroupDeviceList(@Param("commandId") String commandId, @Param("isGroupDevice") Boolean isGroupDevice);

    /**
     * 查询设备是不是单个设备,是的话直接执行命令，否则，根据设备id查询子设备
     *
     * @param deviceId
     * @param actionId
     * @return
     */
    ExecuteCommandDTO getDeviceExecuteCommand(@Param("deviceId") String deviceId, @Param("actionId") String actionId);

    /**
     * 递归查询组合设备命令
     *
     * @param deviceId
     * @param actionId
     * @return
     */
    List<ExecuteCommandDTO> getGroupDeviceExecuteCommand(@Param("deviceId") String deviceId, @Param("actionId") String actionId);

    /**
     * 查看组合设备数据
     *
     * @param id 组合设备编号
     * @return
     */
    CommandTypeGroupDTO getCommandTypeOne(@Param("id") String id);

    /**
     * 根据父节点查询子节点
     *
     * @param pid
     * @return
     */
    List<CommandType> getChildCommandTypeByPid(@Param("pid") String pid);

    /**
     * 得到设备动作列表
     *
     * @param id
     * @return
     */
    CommandType getDeviceActionInfo(@Param("id") String id);
}
