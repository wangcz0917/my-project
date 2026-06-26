package com.deskmedia.business.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.device.entity.CommandType;
import com.deskmedia.dto.AndroidParamDTO;
import com.deskmedia.dto.CommandTypeGroupDTO;
import com.deskmedia.dto.ExecuteCommandDTO;
import com.deskmedia.dto.GroupDeviceOptionDTO;


import java.util.List;

/**
 * <p>
 * 命令类型 服务类
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-16
 */
public interface ICommandTypeService extends BaseService<CommandType> {

    /**
     * 设备分页查询
     *
     * @param current
     * @param size
     * @param commandType
     * @return
     */
    IPage<CommandType> getCommandTypePage(int current, int size, CommandType commandType);

    /**
     * 得到集合的树形菜单
     *
     * @param commandType
     * @return
     */
    List<CommandType> getCommandTypeTree(CommandType commandType);

    /**
     * 得到设备控制列表
     *
     * @param commandType 设备类
     * @return
     */
    List<CommandType> getCommandTypeList(CommandType commandType);

    /**
     * 添加设备(添加开、关 命令)
     *
     * @param commandType huangqiang
     */
    void saveCommandTypeAndDeviceCommand(CommandType commandType);

    /**
     * 修改设备(添加开、关 命令)
     *
     * @param commandType
     */
    void updateCommandTypeAndDeviceCommand(CommandType commandType);

    /**
     *得到组合设备
     * @param isGroupDevice 是否是组合设备 true 是 false 否
     * @return
     */
    List<GroupDeviceOptionDTO> getGroupDeviceList(Boolean isGroupDevice);

    /**
     * 添加组合设备
     *
     * @param commandTypeGroupDTO
     */
    void saveGroupDevice(CommandTypeGroupDTO commandTypeGroupDTO);

    /**
     * 修改组合设备
     */
    void updateGroupDevice(CommandTypeGroupDTO commandTypeGroupDTO);

    /**
     * 删除分组设备或者单个设备
     *
     * @param id
     */
    void deleteGroupDevice(String id);

    /**
     * 得到当前节点的所有父节点，避免A嵌套B B嵌套A 导致死循环
     *
     * @param id
     */
    List<String> getCurentNodeParentNode(String id);

    /**
     * 打开或者关闭组合设备
     *
     * @param androidParamDTO
     */
    List<ExecuteCommandDTO> executeCommand(AndroidParamDTO androidParamDTO);

    /**
     * 查询设备是不是单个设备,是的话直接执行命令，否则，根据设备id查询子设备
     *
     * @param deviceId
     * @param actionId
     * @return
     */
    ExecuteCommandDTO getDeviceExecuteCommand(String deviceId, String actionId);

    /**
     * 得到系统设备动作列表
     * @return
     */
    List<CommandType> getDeviceActionList();

    /**
     * 得到单个组合设备详情数据
     * @param id
     * @return
     */
    CommandTypeGroupDTO getCommandTypeOne(String id);

    /**
     * 添加设备动作
     * @param commandType
     */
    void addDeviceAction(CommandType commandType);

    /**
     * 修改设备动作
     * @param commandType
     */
    void updateDeviceAction(CommandType commandType);

    /**
     * 得到设备动作详情
     * @param id
     * @return
     */
    CommandType getDeviceActionInfo(String id);

    /**
     * 删除设备动作
     * @param id
     */
    void deleteDeviceAction(String id);

    IPage<CommandType> findByPage(int current, int size, String commandId);

    List<CommandType> getDeviceByBoardroomId(String boardroomId);
}
