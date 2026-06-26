package com.deskmedia.business.device.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.device.entity.*;
import com.deskmedia.business.device.mapper.CommandTypeMapper;
import com.deskmedia.business.device.service.*;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.dto.*;
import com.deskmedia.enumer.DeviceCommandTypeEnum;
import com.deskmedia.enumer.DeviceControlTypeEnum;
import com.deskmedia.enumer.DeviceTypeEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.thread.AddSocketThread;
import com.deskmedia.utils.CRC;
import com.deskmedia.utils.SocketUtils;


import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 命令类型 服务实现类
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-16
 */
@Service
public class CommandTypeServiceImpl extends BaseServiceImpl<CommandTypeMapper, CommandType> implements ICommandTypeService {
    @Autowired
    private ICommandTypeService commandTypeService;
    @Autowired
    private IDeviceCommandService deviceCommandService;
    @Autowired
    private ICommandTypeRelService commandTypeRelService;
    @Autowired
    private ICommandNameService commandNameService;
    @Autowired
    private CommandTypeMapper baseMapper;

    @Autowired
    private BoardroomService boardroomService;

    @Autowired
    private IDeviceProtocolService deviceProtocolService;


    @Override
    public IPage<CommandType> getCommandTypePage(int current, int size, CommandType commandType) {
        IPage<CommandType> page = new Page<>(current, size);
        return baseMapper.getCommandTypesPage(page, commandType);
    }

    @Override
    public List<CommandType> getCommandTypeTree(CommandType commandType) {
        commandType.setCommandId(String.valueOf(DeviceCommandTypeEnum.DEVICE.getValue()));
        List<CommandType> commandTypesList = getCommandTypeList(commandType);
        List<Boardroom> boardrooms = boardroomService.list();
        Map<String, String> boardroomMap = boardrooms.stream().collect(Collectors.toMap(Boardroom::getPkid, Boardroom::getRoomName));
        List<CommandType> rs = new ArrayList<>();

        for (CommandType item : commandTypesList) {
            item.setBoardroomName(boardroomMap.get(item.getBoardroomId()));
            item.setIsParent(true);
            Map<String, CommandTypeGroupDTO> nodeMap = new HashMap<>();
            if (item.getDeviceType().equals(DeviceTypeEnum.COMBINATION_DEVICE.getValue())) {
                CommandTypeGroupDTO commandTypeOne = commandTypeService.getCommandTypeOne(item.getPkid());
                nodeMap = commandTypeOne.getChildrenNodes().stream().collect(Collectors.toMap(CommandTypeGroupDTO::getId, c -> c));
            }
            //将处理好的对象 赋值给当前循环对象  目标对象 源对象
            BeanUtils.copyProperties(childrenRecursionQuery(item, boardroomMap, nodeMap), item);
        }
        return commandTypesList;
    }

    @Override
    public List<CommandType> getCommandTypeList(CommandType commandType) {
        return baseMapper.getCommandTypesList(commandType);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveCommandTypeAndDeviceCommand(CommandType commandType) {
        commandType.setCreateTime(new Date());
        baseMapper.insert(commandType);

        List<DeviceCommand> deviceCommands = new ArrayList<>();

        List<String> deviceActionAlias = commandType.getDeviceActionAlias();
        if (CollectionUtil.isNotEmpty(deviceActionAlias)) {
            String controlDeviceId = commandType.getControlDeviceId();
            DeviceProtocol deviceProtocol = deviceProtocolService.getById(controlDeviceId);

            boolean isControl = ObjectUtil.equal(deviceProtocol.getType(), DeviceControlTypeEnum.CONTROL.getValue());
            deviceActionAlias.forEach(item -> {
                String[] values = item.split("\\$\\#\\$");
                deviceCommands.add(new DeviceCommand().setDeviceId(commandType.getPkid())
                        .setActionId(String.valueOf(values[0]))
                        .setCommand(values[1])
                        .setIsLongConnection(commandType.getIsLongConnection())
                        .setIsHex(commandType.getIsHex())
                        .setExecuteCommand(getExecuteCommand(values[1], isControl, commandType.getIsHex(), commandType.getPort())));
            });
        }
        if (CollectionUtil.isNotEmpty(deviceCommands)) {
            deviceCommandService.saveBatch(deviceCommands);

            //判断是否需要创建监听线程
            List<String> deviceIds = deviceCommands.stream().filter(DeviceCommand::getIsLongConnection).map(DeviceCommand::getDeviceId).collect(Collectors.toList());
//            CommandType c = new CommandType();
//            c.setCommandId(String.valueOf(DeviceCommandTypeEnum.DEVICE.getValue()));
            List<CommandType> commandTypes = list(new LambdaQueryWrapperX<CommandType>()
                    .eq(CommandType::getCommandId, DeviceCommandTypeEnum.DEVICE.getValue()));
            Map<String, String> map = commandTypes.stream().filter(d -> StrUtil.isNotEmpty(d.getControlDeviceId())).collect(Collectors.toMap(CommandType::getPkid, CommandType::getControlDeviceId));
            Set<String> set = new HashSet<>();
            for (String deviceId : deviceIds) {
                set.add(map.get(deviceId));
            }
            List<DeviceProtocol> deviceProtocols = deviceProtocolService.list();
            Map<String, DeviceProtocol> deviceProtocolMap = deviceProtocols.stream().collect(Collectors.toMap(DeviceProtocol::getPkid, v -> v));
            for (String id : set) {
                DeviceProtocol deviceProtocol = deviceProtocolMap.get(id);
                if (ObjectUtil.isNotNull(deviceProtocol)) {
                    String key = deviceProtocol.getIp() + "#" + deviceProtocol.getPort();
                    if (!SocketUtils.socketMap.containsKey(key)) {
                        new Thread(new AddSocketThread(deviceProtocol.getIp(), deviceProtocol.getPort())).start();
                    }
                }
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateCommandTypeAndDeviceCommand(CommandType commandType) {
        commandType.setUpdateTime(new Date());
        baseMapper.updateById(commandType);

        List<DeviceCommand> deviceCommands = commandType.getDeviceCommands();

        List<String> deviceActionAlias = commandType.getDeviceActionAlias();

        List<DeviceCommand> updateDeviceCommandList = new ArrayList<>();
        List<DeviceCommand> addDeviceCommandList = new ArrayList<>();
        //判断嵌套循环里面是否匹配
        boolean isExsist;
        if (CollectionUtil.isNotEmpty(deviceActionAlias)) {
            Integer type = commandType.getDeviceProtocol().getType();

            boolean isControl = ObjectUtil.equal(type, DeviceControlTypeEnum.CONTROL.getValue());

            for (String item : deviceActionAlias) {
                String[] values = item.split("\\$\\#\\$");
                isExsist = true;
                for (DeviceCommand deviceCommand : deviceCommands) {
                    if (values[0].equals(deviceCommand.getActionId())) {
                        DeviceCommand newDeviceCommand = new DeviceCommand();
                        BeanUtils.copyProperties(deviceCommand, newDeviceCommand);
                        newDeviceCommand.setCommand(values[1]);
                        newDeviceCommand.setExecuteCommand(getExecuteCommand(values[1], isControl, commandType.getIsHex(), commandType.getPort()));
                        newDeviceCommand.setIsLongConnection(commandType.getIsLongConnection());
                        newDeviceCommand.setIsHex(commandType.getIsHex());
                        updateDeviceCommandList.add(newDeviceCommand);
                        isExsist = false;
                        break;
                    }
                }
                if (isExsist) {
                    addDeviceCommandList.add(new DeviceCommand().setActionId(values[0])
                            .setCommand(values[1])
                            .setDeviceId(commandType.getPkid())
                            .setIsLongConnection(commandType.getIsLongConnection()));
                }
            }
        }

        //删除单个设备未被使用的动作
        boolean valueIsExsist;
        for (DeviceCommand deviceCmd : deviceCommands) {
            valueIsExsist = true;
            for (DeviceCommand value : updateDeviceCommandList) {
                if (deviceCmd.getPkid().equals(value.getPkid())) {
                    valueIsExsist = false;
                    break;
                }
            }
            if (valueIsExsist) {
                deviceCommandService.removeById(deviceCmd.getPkid());
            }
        }
        if (CollectionUtil.isNotEmpty(updateDeviceCommandList)) {
            for (DeviceCommand deviceCommand : updateDeviceCommandList) {
                deviceCommandService.updateById(deviceCommand);
            }
        }
        if (CollectionUtil.isNotEmpty(addDeviceCommandList)) {
            deviceCommandService.saveBatch(addDeviceCommandList);
        }
    }

    /**
     * 获取最终执行的指令
     */
    public String getExecuteCommand(String command, Boolean isControl, Boolean isHex, String port) {
        if (isControl) {
            if (ObjectUtil.isNull(isHex) || StrUtil.isBlank(port)) {
                return command;
            }
            command = CRC.conversionCommand(command, port, isHex);
        }
        return command;
    }


    @Override
    public List<GroupDeviceOptionDTO> getGroupDeviceList(Boolean isGroupDevice) {
        return baseMapper.getGroupDeviceList(String.valueOf(DeviceCommandTypeEnum.DEVICE.getValue()), isGroupDevice);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveGroupDevice(CommandTypeGroupDTO commandTypeGroupDTO) {
        //添加组合设备数据
        CommandType commandType = new CommandType();
        commandType.setDescription(commandTypeGroupDTO.getTitle());
        commandType.setCommandId(String.valueOf(DeviceCommandTypeEnum.DEVICE.getValue()));
        commandType.setCreateTime(new Date());
        commandType.setBoardroomId(commandTypeGroupDTO.getBoardroomId());
        commandType.setDeviceType(DeviceTypeEnum.COMBINATION_DEVICE.getValue());
        commandType.setImageUrl(commandTypeGroupDTO.getImageUrl());
        save(commandType);

        addBatchGroupDevice(commandType, commandTypeGroupDTO, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateGroupDevice(CommandTypeGroupDTO commandTypeGroupDTO) {
        CommandType commandType = new CommandType();
        commandType.setPkid(commandTypeGroupDTO.getId());
        commandType.setDescription(commandTypeGroupDTO.getTitle());
        commandType.setCommandId(String.valueOf(DeviceCommandTypeEnum.DEVICE.getValue()));
        commandType.setDeviceType(DeviceTypeEnum.COMBINATION_DEVICE.getValue());
        commandType.setBoardroomId(commandTypeGroupDTO.getBoardroomId());
        commandType.setCreateTime(new Date());
        commandType.setImageUrl(commandTypeGroupDTO.getImageUrl());
        baseMapper.updateById(commandType);

        commandTypeRelService.deleteByPid(commandTypeGroupDTO.getId());

//        List<DeviceCommand> deviceCommands = deviceCommandService.queryListByWhere(new DeviceCommand().setDeviceId(commandTypeGroupDTO.getId()));
        List<DeviceCommand> deviceCommands = deviceCommandService.list(new LambdaQueryWrapperX<DeviceCommand>()
                .eq(DeviceCommand::getDeviceId, commandTypeGroupDTO.getId()));

        for (DeviceCommand deviceCommand : deviceCommands) {
            deviceCommandService.removeById(deviceCommand.getPkid());
        }
        addBatchGroupDevice(commandType, commandTypeGroupDTO, deviceCommands);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteGroupDevice(String id) {
//        List<CommandTypeRel> commandTypeRels = commandTypeRelService.queryListByWhere(new CommandTypeRel().setChildId(id));
        List<CommandTypeRel> commandTypeRels = commandTypeRelService.list(new LambdaQueryWrapperX<CommandTypeRel>()
                .eq(CommandTypeRel::getChildId, id));
        if (!commandTypeRels.isEmpty()) {
            throw new OtherException("存在设备与该设备绑定,删除失败!");
        }
        commandTypeRelService.deleteByPidOrCid(id);
//        deviceCommandService.delete(new DeviceCommand().setDeviceId(id));
        deviceCommandService.remove(new LambdaQueryWrapperX<DeviceCommand>()
                .eq(DeviceCommand::getDeviceId, id));
        //删除设备
        removeById(id);
    }

    @Override
    public List<String> getCurentNodeParentNode(String id) {
        List<CommandTypeRel> commandTypeRels = commandTypeRelService.list();
        List<String> currentParentNodeId = new ArrayList<>();
        for (int i = 0; i < commandTypeRels.size(); i++) {
            if (commandTypeRels.get(i).getChildId().equals(id)) {
                //得到所有当前节点的父节点
                currentParentNodeId.add(commandTypeRels.get(i).getParentId());
                //加一个就移除一个
                commandTypeRels.remove(i);
            }
        }
        List<String> parentNodeList = getParentNodeList(currentParentNodeId, commandTypeRels);
        return parentNodeList;
    }

    @Override
    public List<ExecuteCommandDTO> executeCommand(AndroidParamDTO androidParamDTO) {
        List<ExecuteCommandDTO> results = new ArrayList<>();
        ExecuteCommandDTO deviceExecuteCommand = baseMapper.getDeviceExecuteCommand(androidParamDTO.getDeviceId(), androidParamDTO.getActionId());
        // 控制设备编号如果大于0 就是单个设备 否则是组合设备 调用组合设备查询方法
        String controlDeviceId = deviceExecuteCommand.getControlDeviceId();
        if (deviceExecuteCommand != null && (BaseEntity.invalidPrimaryKey(controlDeviceId))) {
            results.addAll(getChildExecuteCommandDTO(deviceExecuteCommand.getId(), deviceExecuteCommand));
            return results;
        }
        results.add(deviceExecuteCommand);
        return results;
    }

    @Override
    public ExecuteCommandDTO getDeviceExecuteCommand(String deviceId, String actionId) {
        return baseMapper.getDeviceExecuteCommand(deviceId, actionId);
    }

    @Override
    public List<CommandType> getDeviceActionList() {
//        CommandType commandType = new CommandType();
//        commandType.setCommandId(String.valueOf(DeviceCommandTypeEnum.ACTION.getValue()));
//        return queryListByWhere(commandType);
        return list(new LambdaQueryWrapperX<CommandType>().eq(CommandType::getCommandId, DeviceCommandTypeEnum.ACTION.getValue()));
    }

//    @Override
//    public CommandTypeGroupDTO getCommandTypeOne(Long id) {
//        CommandTypeGroupDTO commandTypeOne = baseMapper.getCommandTypeOne(id);
//        commandTypeOne.setDeviceActionIds(deviceCommandService.getActionIdsByDeviceId(id));
//        if (commandTypeOne == null) {
//            return commandTypeOne;
//        }
//        List<CommandTypeGroupDTO> childrenNodes = commandTypeOne.getChildrenNodes();
//        //TODO 暂时代码将子设备的动作放入
//        if (CollectionUtil.isNotEmpty(childrenNodes)) {
//            for (CommandTypeGroupDTO commandTypeGroupDTO : childrenNodes) {
//                List<DeviceCommand> deviceCommands = deviceCommandService.queryListByWhere(new DeviceCommand().setDeviceId(commandTypeGroupDTO.getId()));
//                List<DeviceCommandDTO> deviceCommandDTOList = new ArrayList<>();
//                deviceCommands.forEach(deviceCommand -> {
//                    DeviceCommandDTO deviceCommandDTO = new DeviceCommandDTO();
//                    deviceCommandDTO.setId(deviceCommand.getId());
//                    deviceCommandDTO.setTitle(deviceCommand.getActionId() == 1 ? "打开" : "关闭");
//                    deviceCommandDTOList.add(deviceCommandDTO);
//                });
//                commandTypeGroupDTO.setDeviceCommandDTOS(deviceCommandDTOList);
//            }
//        }
//        return commandTypeOne;
//    }

    @Override
    public CommandTypeGroupDTO getCommandTypeOne(String id) {
        CommandTypeGroupDTO commandType = baseMapper.getCommandTypeOne(id);
        CommandTypeGroupDTO commandTypeGroupDTO = new CommandTypeGroupDTO();
        commandTypeGroupDTO.setTitle(commandType.getTitle());
        commandTypeGroupDTO.setId(id);
        commandTypeGroupDTOHandle(commandTypeGroupDTO);

//        List<CommandTypeRel> commandTypeRels = commandTypeRelService.queryListByWhere(new CommandTypeRel().setParentId(id));
        List<CommandTypeRel> commandTypeRels = commandTypeRelService.list(new LambdaQueryWrapperX<CommandTypeRel>()
                .eq(CommandTypeRel::getParentId, id));
        Map<String, CommandTypeGroupDTO> childMap = new HashMap<>();
        List<CommandType> commandTypes = baseMapper.selectList();
        Map<String, CommandType> commandMaps = commandTypes.stream().collect(Collectors.toMap(CommandType::getPkid, (c) -> c));
        for (CommandTypeRel commandTypeRel : commandTypeRels) {
            String cid = commandTypeRel.getChildId();
            if (!childMap.containsKey(cid)) {
                CommandType c = commandMaps.get(cid);
                CommandTypeGroupDTO d = new CommandTypeGroupDTO();
                d.setId(c.getPkid());
                d.setTitle(c.getDescription());
                commandTypeGroupDTOHandle(d);
                d.setDeviceActionIds(null);
                childMap.put(cid, d);
            }
        }

        Map<String, List<Map<String, String>>> map = new HashMap<>();
        Map<String, Map<String, String>> pcMap = new HashMap<>();
        for (CommandTypeRel commandTypeRel : commandTypeRels) {
            String cid = commandTypeRel.getChildId();
            Map<String, String> cidMap = pcMap.get(cid);
            if (ObjectUtil.isNull(cidMap)) {
                cidMap = new HashMap<>();
            }
            cidMap.put(commandTypeRel.getParentActionId(), commandTypeRel.getChildActionId());
            pcMap.put(cid, cidMap);

            String paid = commandTypeRel.getParentId();
            if (map.containsKey(paid)) {
                List<Map<String, String>> list = map.get(paid);
                Map<String, String> mp = new HashMap<>();
                mp.put("cid", commandTypeRel.getChildId());
                mp.put("cActionId", commandTypeRel.getChildActionId());
                list.add(mp);
            } else {
                List<Map<String, String>> list = new ArrayList<>();
                Map<String, String> mp = new HashMap<>();
                mp.put("cid", commandTypeRel.getChildId());
                mp.put("cActionId", commandTypeRel.getChildActionId());
                list.add(mp);
                map.put(paid, list);
            }
        }
        List<String> deviceActionIds = commandTypeGroupDTO.getDeviceActionIds();
        for (String deviceActionId : deviceActionIds) {
            List<Map<String, String>> list = map.get(deviceActionId);
            for (Map<String, String> mp : list) {
                CommandTypeGroupDTO c = childMap.get(mp.get("cid"));
                List<String> daids = c.getDeviceActionIds();
                if (ObjectUtil.isNull(daids)) {
                    daids = new ArrayList<>();
                }
                daids.add(mp.get("cActionId"));
                c.setDeviceActionIds(daids);
            }
        }
        commandTypeGroupDTO.setChildrenNodes(childMap.values().stream().collect(Collectors.toList()));
        commandTypeGroupDTO.setPcMap(pcMap);


        List<DeviceCommand> deviceCommands = deviceCommandService.list();
        Map<String, DeviceCommand> deviceMap = deviceCommands.stream().collect(Collectors.toMap(DeviceCommand::getPkid, d -> d));
        List<String> d1 = commandTypeGroupDTO.getDeviceActionIds();
        List<String> d2 = new ArrayList<>();
        for (String l : d1) {
            d2.add(deviceMap.get(l).getActionId());
        }
        commandTypeGroupDTO.setDeviceActionIds(d2);
        return commandTypeGroupDTO;
    }

    public void commandTypeGroupDTOHandle(CommandTypeGroupDTO commandTypeGroupDTO) {
        List<String> aids = new ArrayList<>();
        List<DeviceCommandDTO> cDtos = new ArrayList<>();
//        List<DeviceCommand> deviceCommands = deviceCommandService.queryListByWhere(new DeviceCommand().setDeviceId(commandTypeGroupDTO.getId()));
        List<DeviceCommand> deviceCommands = deviceCommandService.list(new LambdaQueryWrapperX<DeviceCommand>()
                .eq(DeviceCommand::getDeviceId, commandTypeGroupDTO.getId()));
        for (DeviceCommand deviceCommand : deviceCommands) {
            aids.add(deviceCommand.getPkid());
            DeviceCommandDTO x = new DeviceCommandDTO();
            x.setTitle("1".equals(deviceCommand.getActionId()) ? "打开" : "关闭");
            x.setId(deviceCommand.getPkid());
            cDtos.add(x);
        }
        commandTypeGroupDTO.setDeviceCommandDTOS(cDtos);
        commandTypeGroupDTO.setDeviceActionIds(aids);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addDeviceAction(CommandType commandType) {

        Date date = new Date();
        commandType.setCommandId(String.valueOf(DeviceCommandTypeEnum.ACTION.getValue()));
        commandType.setCreateTime(date);
        commandType.setUpdateTime(date);
        save(commandType);
        saveOrUpdateBatchCommandNames(commandType.getPkid(), commandType.getDeviceActionAlias());
    }

    @Override
    public void updateDeviceAction(CommandType commandType) {
        //删除
//        commandNameService.delete(new CommandName().setCommandId(commandType.getPkid()));
        commandNameService.remove(new LambdaQueryWrapperX<CommandName>().eq(CommandName::getCommandId, commandType.getPkid()));
        commandType.setCommandId(String.valueOf(DeviceCommandTypeEnum.ACTION.getValue()));
        commandType.setUpdateTime(new Date());
//        baseMapper.updateByPrimaryKey(commandType);
        baseMapper.updateById(commandType);
        saveOrUpdateBatchCommandNames(commandType.getPkid(), commandType.getDeviceActionAlias());
    }

    @Override
    public CommandType getDeviceActionInfo(String id) {
        CommandType deviceActionInfo = baseMapper.getDeviceActionInfo(id);
        return deviceActionInfo;
    }

    @Override
    public void deleteDeviceAction(String id) {
//        baseMapper.deleteByPrimaryKey(id);
//        commandNameService.delete(new CommandName().setCommandId(id));
        baseMapper.deleteById(id);
        commandNameService.remove(new LambdaQueryWrapperX<CommandName>().eq(CommandName::getCommandId, id));
    }

    @Override
    public IPage<CommandType> findByPage(int current, int size, String commandId) {
//        CommandType commandType = new CommandType();
//        if (StrUtil.isNotEmpty(commandId)) {
//            commandType.setCommandId(commandId);
//        }
//        return new IPage<>(baseMapper.select(commandType));
        IPage<CommandType> page = new Page<>(current, size);
        LambdaQueryWrapperX<CommandType> wrapper = new LambdaQueryWrapperX<>();
        wrapper.eqIfPresent(CommandType::getCommandId, commandId);
        return baseMapper.selectPage(page, wrapper);
    }

    public void saveOrUpdateBatchCommandNames(String commandTypeId, List<String> deviceActionAlias) {
        List<CommandName> commandNameList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(deviceActionAlias)) {
            deviceActionAlias.forEach(item -> {
                CommandName commandName = new CommandName();
                commandName.setCommandId(commandTypeId);
                commandName.setCreateTime(new Date());
                commandName.setName(item);
                commandNameList.add(commandName);
            });
        }
        if (CollectionUtil.isNotEmpty(commandNameList)) {
            commandNameService.saveBatch(commandNameList);
        }
    }

    /**
     * 递归向下查询子设备，返回设备集合
     *
     * @param deviceId
     * @param deviceExecuteCommand
     * @return
     */
    public List<ExecuteCommandDTO> getChildExecuteCommandDTO(String deviceId, ExecuteCommandDTO deviceExecuteCommand) {
        List<ExecuteCommandDTO> results = new ArrayList<>();
        List<ExecuteCommandDTO> groupDeviceExecuteCommand = baseMapper.getGroupDeviceExecuteCommand(deviceId, deviceExecuteCommand.getDeviceCommandId());
        groupDeviceExecuteCommand.forEach(executeCommandDTO -> {
            if (BaseEntity.invalidPrimaryKey(executeCommandDTO.getControlDeviceId())) {
                results.addAll(getChildExecuteCommandDTO(executeCommandDTO.getId(), executeCommandDTO));
            } else {
                results.add(executeCommandDTO);
            }
        });
        return results;
    }

    /**
     * 递归向下查询数据
     *
     * @param commandType
     * @return
     */
    public CommandType dfsChildData(CommandType commandType, Map<String, CommandTypeGroupDTO> nodeMap, Map<String, Map<String, String>> pcMap) {
        List<CommandType> l = baseMapper.getChildCommandTypeByPid(commandType.getPkid());
        List<CommandType> commandTypesList = new ArrayList<>();

        for (CommandType c : l) {
            CommandType x = new CommandType();
            BeanUtil.copyProperties(c, x);
            commandTypesList.add(x);
        }


        List<CommandType> commandTypes = new ArrayList<>();
        for (CommandType item : commandTypesList) {
            CommandTypeGroupDTO ctg = nodeMap.get(item.getPkid());
            CommandTypeGroupDTO commandTypeGroupDTO = new CommandTypeGroupDTO();
            BeanUtil.copyProperties(ctg, commandTypeGroupDTO);
            Map<String, String> cMap = pcMap.get(item.getPkid());


            if (ObjectUtil.isNotNull(commandTypeGroupDTO)) {

                List<String> pActionIds = commandType.getCommandTypeGroupDTO().getDeviceActionIds();
                Map<String, String> map = commandTypeGroupDTO.getDeviceCommandDTOS().stream().collect(Collectors.toMap(DeviceCommandDTO::getId, DeviceCommandDTO::getTitle));

                List<String> buttonNames = new ArrayList<>();
                for (String pActionId : pActionIds) {
                    String cActionId = cMap.get(pActionId);
                    buttonNames.add(map.getOrDefault(cActionId, "无"));
                }

                commandTypeGroupDTO.setButtonNameList(buttonNames);
            }
            item.setCommandTypeGroupDTO(commandTypeGroupDTO);
            //大于0 是单个设备 否则是组合设备
            if (BaseEntity.invalidPrimaryKey(item.getControlDeviceId())) {
                Map<String, CommandTypeGroupDTO> map = new HashMap<>();
                Map<String, Map<String, String>> map2 = new HashMap<>();
                if (item.getDeviceType().equals(DeviceTypeEnum.COMBINATION_DEVICE.getValue())) {
                    CommandTypeGroupDTO commandTypeOne = commandTypeService.getCommandTypeOne(item.getPkid());
                    map = commandTypeOne.getChildrenNodes().stream().collect(Collectors.toMap(CommandTypeGroupDTO::getId, c -> c));
                    map2 = commandTypeOne.getPcMap();
                }
                commandTypes.add(dfsChildData(item, map, map2));
            } else {
                commandTypes.add(item);
            }
        }
        commandType.setChildren(commandTypes);
        return commandType;
    }

    /**
     * 递归向下查询数据
     *
     * @param commandType
     * @return
     */
    public CommandType childrenRecursionQuery(CommandType commandType, Map<String, String> boardroomMap, Map<String, CommandTypeGroupDTO> nodeMap) {
        List<CommandType> l = baseMapper.getChildCommandTypeByPid(commandType.getPkid());
        List<CommandType> commandTypesList = new ArrayList<>();
        for (CommandType c : l) {
            CommandType x = new CommandType();
            BeanUtil.copyProperties(c, x);
            commandTypesList.add(x);
        }

        List<CommandType> commandTypes = new ArrayList<>();
        for (CommandType item : commandTypesList) {
            item.setBoardroomName(boardroomMap.get(item.getBoardroomId()));
            CommandTypeGroupDTO ctg = nodeMap.get(item.getPkid());
            CommandTypeGroupDTO commandTypeGroupDTO = new CommandTypeGroupDTO();
            BeanUtil.copyProperties(ctg, commandTypeGroupDTO);
            if (ObjectUtil.isNotNull(commandTypeGroupDTO)) {
                Map<String, String> map = commandTypeGroupDTO.getDeviceCommandDTOS().stream().collect(Collectors.toMap(DeviceCommandDTO::getId, DeviceCommandDTO::getTitle));
                List<String> buttonNames = new ArrayList<>();
                List<String> deviceActionIds = commandTypeGroupDTO.getDeviceActionIds();
                for (String deviceActionId : deviceActionIds) {
                    buttonNames.add(map.getOrDefault(deviceActionId, "无"));
                }
                commandTypeGroupDTO.setButtonNameList(buttonNames);
            }
            item.setCommandTypeGroupDTO(commandTypeGroupDTO);
            //大于0 是单个设备 否则是组合设备
            if (BaseEntity.invalidPrimaryKey(item.getControlDeviceId())) {

                Map<String, CommandTypeGroupDTO> map = new HashMap<>();
                Map<String, Map<String, String>> map2 = new HashMap<>();
                if (item.getDeviceType().equals(DeviceTypeEnum.COMBINATION_DEVICE.getValue())) {
                    CommandTypeGroupDTO commandTypeOne = commandTypeService.getCommandTypeOne(item.getPkid());
                    map = commandTypeOne.getChildrenNodes().stream().collect(Collectors.toMap(CommandTypeGroupDTO::getId, c -> c));
                    map2 = commandTypeOne.getPcMap();
                }
                commandTypes.add(dfsChildData(item, map, map2));
            } else {
                commandTypes.add(item);
            }
        }
        commandType.setChildren(commandTypes);
        return commandType;
    }

    /**
     * 取组合设备上一级父节点集合
     *
     * @param paramNodeIds
     * @param commandTypeRels
     * @return
     */
    public List<String> getParentNodeList(List<String> paramNodeIds, List<CommandTypeRel> commandTypeRels) {
        List<String> values = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(paramNodeIds)) {
            for (int i = 0; i < commandTypeRels.size(); i++) {
                for (int j = 0; j < paramNodeIds.size(); j++) {
                    if (commandTypeRels.get(i).getChildId().equals(paramNodeIds.get(j))) {
                        //得到所有当前节点的父节点
                        values.add(commandTypeRels.get(i).getParentId());
                        commandTypeRels.remove(i);
                        break;
                    }
                }
            }
            if (CollectionUtil.isNotEmpty(values)) {
                paramNodeIds.addAll(values);
                getParentNodeList(paramNodeIds, commandTypeRels);
            }
        }
        return paramNodeIds;
    }

    @Override
    public List<CommandType> getDeviceByBoardroomId(String boardroomId) {
//        CommandType c = new CommandType();
//        c.setBoardroomId(boardroomId);
//        List<CommandType> commandTypeList = baseMapper.select(c);
        List<CommandType> commandTypeList = baseMapper.selectList(new LambdaQueryWrapperX<CommandType>()
                .eqIfPresent(CommandType::getBoardroomId, boardroomId));
        if (!commandTypeList.isEmpty()) {
            List<DeviceCommand> deviceCommandList = deviceCommandService.list();
            Map<String, List<DeviceCommand>> deviceCommandMap = deviceCommandList.stream().collect(Collectors.groupingBy(DeviceCommand::getDeviceId));
            for (CommandType commandType : commandTypeList) {
                commandType.setDeviceCommands(deviceCommandMap.get(commandType.getPkid()));
            }
        }
        return commandTypeList;
    }

    /**
     * 批量添加组合设备
     *
     * @param commandType         组合设备
     * @param commandTypeGroupDTO 参数mode
     */
    public void addBatchGroupDevice(CommandType commandType, CommandTypeGroupDTO commandTypeGroupDTO, List<DeviceCommand> deviceCommands) {
        /*
        //添加组合设备动作数据，顺便将主键取出来放入集合 方便关联表根据下表取值
        List<String> parentDeviceActionIds = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(commandTypeGroupDTO.getDeviceActionIds())) {
            for (String deviceId : commandTypeGroupDTO.getDeviceActionIds()) {
                DeviceCommand option = new DeviceCommand();
                option.setDeviceId(commandType.getPkid()).setActionId(deviceId);
                deviceCommandService.save(option);
                parentDeviceActionIds.add(option.getPkid());

                // 得到以前控制设备 deviceCommand 编号集合
                if (CollectionUtil.isNotEmpty(deviceCommands)) {
                    for (DeviceCommand deviceCommand : deviceCommands) {
                        //查到对应的组合设备 子设备节点
                        List<CommandTypeRel> commandTypeRelList1 = commandTypeRelService.queryListByWhere(new CommandTypeRel().setChildActionId(deviceCommand.getPkid()));
                        for (CommandTypeRel commandTypeRel : commandTypeRelList1) {

                            if (deviceCommand.getActionId().equals(option.getActionId())) {
                                //设置组合设备动作编号
                                commandTypeRel.setChildActionId(option.getPkid());
                                //修改commandTypeRel 类
                                Example e = new Example(CommandTypeRel.class);
                                e.and().andEqualTo("pid", commandTypeRel.getParentId())
                                        .andEqualTo("cid", commandTypeRel.getChildId())
                                        .andEqualTo("pActionId", commandTypeRel.getParentActionId());
                                commandTypeRelService.updateByExample(commandTypeRel, e);
                            }
                        }
                    }
                }
            }
        }

        Snowflake snowflake = new Snowflake(0, 0);
        //添加父子设备的关联主键编号以及相应的动作编号
        List<CommandTypeRel> commandTypeRelList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(commandTypeGroupDTO.getChildrenNodes())) {
            for (CommandTypeGroupDTO ctgd : commandTypeGroupDTO.getChildrenNodes()) {
                List<String> deviceActionIds = ctgd.getDeviceActionIds();
                if (CollectionUtil.isNotEmpty(deviceActionIds)) {
                    for (int i = 0; i < deviceActionIds.size(); i++) {
                        String cid = deviceActionIds.get(i);
                        cid =  BaseEntity.invalidPrimaryKey(cid) ? snowflake.nextId() * -1 : cid;
                        CommandTypeRel commandTypeRel = new CommandTypeRel();
                        commandTypeRel.setParentId(commandType.getPkid())
                                .setChildId(ctgd.getId())
                                .setParentActionId(parentDeviceActionIds.get(i))
                                .setChildActionId(cid);

                        commandTypeRelList.add(commandTypeRel);
                    }
                }
            }
        }

        if (CollectionUtil.isNotEmpty(commandTypeRelList)) {
            for (CommandTypeRel commandTypeRel : commandTypeRelList) {
                if (ObjectUtil.isNull(commandTypeRel.getChildActionId())) {
                    long l = snowflake.nextId();
                    commandTypeRel.setChildActionId(snowflake.nextId());
                }
            }
            commandTypeRelService.saveList(commandTypeRelList);
        }*/
    }
}
