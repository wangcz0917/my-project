package com.deskmedia.api.xxm;


import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.config.InitializeConfig;
import com.deskmedia.dto.CommandTypeGroupDTO;
import com.deskmedia.dto.DeviceCommandDTO;
import com.deskmedia.dto.GroupDeviceOptionDTO;
import com.deskmedia.business.device.entity.CommandType;
import com.deskmedia.business.device.entity.DeviceCommand;
import com.deskmedia.enumer.DeviceCommandTypeEnum;
import com.deskmedia.enumer.DeviceTypeEnum;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.MatrixPortEnum;
import com.deskmedia.business.device.service.ICommandTypeService;
import com.deskmedia.business.device.service.IDeviceCommandService;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.Result;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * <p>
 * 命令类型 前端控制器
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-16
 */
@RestController
@RequestMapping("/command-type")
public class CommandTypeApi {
    @Autowired
    private ICommandTypeService commandTypeService;

    @Autowired
    private IDeviceCommandService deviceCommandService;

    @Autowired
    private InitializeConfig initializeConfig;

    @Value("${upload.root}")
    private String uploadRoot;


    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;


    @GetMapping("page-list")
    public Result pageList(int current, int size, CommandType commandType) {
        IPage<CommandType> commandTypePage = commandTypeService.getCommandTypePage(current, size, commandType);
        return Result.ok(commandTypePage);
    }

    @GetMapping("tree-list")
    public Result treeList(CommandType commandType) {
        List<CommandType> list = commandTypeService.getCommandTypeTree(commandType);

        List<CommandType> commandTypes = commandTypeService.list();
        Map<String, String> map = commandTypes.stream().collect(Collectors.toMap(CommandType::getPkid, CommandType::getDescription));

        for (CommandType c : list) {
            List<DeviceCommand> deviceCommands = c.getDeviceCommands();
            if (ObjectUtil.isNotNull(deviceCommands)) {
                for (DeviceCommand deviceCommand : deviceCommands) {
                    deviceCommand.setActionName(map.get(deviceCommand.getActionId()));
                }
            }
        }
        return Result.ok(list);
    }

    @GetMapping("list")
    public Result list(CommandType commandType) {
        commandType.setCommandId(DeviceCommandTypeEnum.DEVICE.getValue());
        List<CommandType> list = commandTypeService.getCommandTypeList(commandType);
        return Result.ok(list);
    }

    @PostMapping("save")
    public Result save(@RequestParam(value = "file",required = false) MultipartFile file, @RequestPart(required = false) CommandType commandType) throws IOException {
        String path = "";
        if (commandType == null) {
            return Result.error("参数不能为空");
        }
        if (ObjectUtil.isNotNull(file)) {
            path = uploadRoot + FilePathEnum.device_ico_path.getValue();
            File f = new File(path);
            if (!f.exists()) {
                f.mkdirs();
            }
            String name = file.getOriginalFilename();
            String suffix = name.substring(name.lastIndexOf("."));
            path = path + "/" + UUID.randomUUID().toString().replaceAll(" ", "") + suffix;
            f = new File(path);
            file.transferTo(f);
            commandType.setImageUrl(path.substring(uploadRoot.length()));
            if (minioEnabled){
                fileUtils.saveFile(new FileInputStream(path), path);
            }
        }
        commandType.setCommandId(DeviceCommandTypeEnum.DEVICE.getValue());
        if (ObjectUtil.isNotNull(commandType.getMatrixPort())) {
            commandType.setDeviceType(DeviceTypeEnum.MATRIX_DEVICE.getValue());
            if (BaseEntity.validPrimaryKey(commandType.getPkid())) {
                commandTypeService.updateById(commandType);
            } else {
                commandTypeService.save(commandType);
            }
        } else {
            commandType.setDeviceType(DeviceTypeEnum.SINGLE_DEVICE.getValue());
            commandTypeService.saveCommandTypeAndDeviceCommand(commandType);
        }

        if (minioEnabled) {
            File newFile = FileUtil.newFile(path);
            if (newFile.isFile() && newFile.exists()) {
                newFile.delete();
            }
        }
        return Result.ok();
    }

    @PostMapping("saveOrUpdateAction")
    public Result saveOrUpdateAction(@RequestBody CommandType commandType) {
        if (commandType == null) {
            return Result.error("参数不能为空");
        }
        commandType.setCommandId(DeviceCommandTypeEnum.ACTION.getValue());
        String id = commandType.getPkid();
        if (ObjectUtil.isNotNull(id)) {
            commandTypeService.updateById(commandType);
        } else {
            commandTypeService.save(commandType);
        }
        return Result.ok();
    }

    @GetMapping("deviceTypeEnum")
    public Result portEnum() {
        List<Map<String, Object>> portList = DeviceTypeEnum.queryAll();
        Map<String, Object> values = new HashMap<>(2);
        values.put("deviceTypList", portList);
        return Result.ok(values);
    }

    @GetMapping("/matrixPortEnum")
    public Result MatrixPortEnum() {
        List<Map<String, Object>> portList = MatrixPortEnum.queryAll();
        Map<String, Object> values = new HashMap<>(2);
        values.put("matrixPortList", portList);
        return Result.ok(values);
    }

    @PostMapping("delete/{id}")
    public Result delete(@PathVariable String id) {
        if (id == null) {
            return Result.error("参数不能为空");
        }

//        DeviceCommand c = new DeviceCommand();
//        c.setActionId(id);
        List<DeviceCommand> deviceCommands = deviceCommandService.list(new LambdaQueryWrapperX<DeviceCommand>()
                .eq(DeviceCommand::getActionId, id));
        if (!deviceCommands.isEmpty()) {
            return Result.error("请先删除与该操作绑定的设备");
        }

        commandTypeService.removeById(id);
        return Result.ok();
    }

    @PostMapping("save-group")
    public Result saveGroup(@RequestParam(value = "file",required = false) MultipartFile file, @RequestPart(required = false) CommandTypeGroupDTO commandTypeGroupDTO) throws IOException {
        String path = "";
        if (commandTypeGroupDTO == null) {
            return Result.error("参数不能为空");
        }
        if (ObjectUtil.isNotNull(file)) {
            path = uploadRoot + FilePathEnum.device_ico_path.getValue();
            File f = new File(path);
            if (!f.exists()) {
                f.mkdirs();
            }
            String name = file.getOriginalFilename();
            String suffix = name.substring(name.lastIndexOf("."));
            path = path + "/" + UUID.randomUUID().toString().replaceAll(" ", "") + suffix;
            f = new File(path);
            file.transferTo(f);
            commandTypeGroupDTO.setImageUrl(path.substring(uploadRoot.length()));
            if (minioEnabled){
                fileUtils.saveFile(new FileInputStream(path), path);
            }
        }
        if (minioEnabled) {
            try {
                File newFile = FileUtil.newFile(path);
                if (newFile.isFile() && newFile.exists()) {
                    newFile.delete();
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        commandTypeService.saveGroupDevice(commandTypeGroupDTO);
        return Result.ok();
    }

    @PostMapping("update")
    public Result update(@RequestParam(value = "file",required = false) MultipartFile file, @RequestPart(required = false) CommandType commandType) throws IOException {
        String path = "";
        if (commandType == null) {
            return Result.error("参数不能为空");
        }
        if (ObjectUtil.isNotNull(file)) {
            path = uploadRoot + FilePathEnum.device_ico_path.getValue();
            File f = new File(path);
            if (!f.exists()) {
                f.mkdirs();
            }
            String name = file.getOriginalFilename();
            String suffix = name.substring(name.lastIndexOf("."));
            path = path + "/" + UUID.randomUUID().toString().replaceAll(" ", "") + suffix;
            f = new File(path);
            if (minioEnabled){
                fileUtils.saveFile(new FileInputStream(path), path);
            }
            file.transferTo(f);
            commandType.setImageUrl(path.substring(uploadRoot.length()));
        }
        if (minioEnabled) {
            try {
                File newFile = FileUtil.newFile(path);
                if (newFile.isFile() && newFile.exists()) {
                    newFile.delete();
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        commandTypeService.updateCommandTypeAndDeviceCommand(commandType);
        return Result.ok();
    }

    @PostMapping("update-group")
    public Result updateGroup(@RequestParam(value = "file",required = false) MultipartFile file, @RequestPart(required = false) CommandTypeGroupDTO commandTypeGroupDTO) throws IOException {
        if (commandTypeGroupDTO == null) {
            return Result.error("参数不能为空");
        }
        if (ObjectUtil.isNotNull(file)) {
            String path = uploadRoot + FilePathEnum.device_ico_path.getValue();
            File f = new File(path);
            if (!f.exists()) {
                f.mkdirs();
            }
            String name = file.getOriginalFilename();
            String suffix = name.substring(name.lastIndexOf("."));
            path = path + "/" + UUID.randomUUID().toString().replaceAll(" ", "") + suffix;
            f = new File(path);
            file.transferTo(f);
            commandTypeGroupDTO.setImageUrl(path.substring(uploadRoot.length()));
        }
        commandTypeService.updateGroupDevice(commandTypeGroupDTO);
        return Result.ok();
    }

    /**
     * 设备动作列表
     *
     * @return
     */
    @GetMapping("device-action-list")
    public Result getDeviceActionList() {
        List<CommandType> list = commandTypeService.getDeviceActionList();
        return Result.ok(list);
    }

    /**
     * 设备分组列表
     *
     * @return
     */
    @GetMapping("device-group-list")
    public Result getDeviceGroupList() {
        List<GroupDeviceOptionDTO> list = commandTypeService.getGroupDeviceList(true);

        List<CommandType> commandTypes = commandTypeService.list();
        Map<String, String> map = commandTypes.stream().collect(Collectors.toMap(CommandType::getPkid, CommandType::getDescription));

        for (GroupDeviceOptionDTO groupDeviceOptionDTO : list) {
            List<DeviceCommandDTO> deviceCommandDTOList = groupDeviceOptionDTO.getDeviceCommandDTOList();
            if (ObjectUtil.isNotNull(deviceCommandDTOList)) {
                for (DeviceCommandDTO deviceCommandDTO : deviceCommandDTOList) {
                    deviceCommandDTO.setTitle(map.get(deviceCommandDTO.getActionId()));
                }
            }
        }
        return Result.ok(list);
    }


    /**
     * 得到单个组合设备详情
     *
     * @param id
     * @return
     */
    @GetMapping("load")
    public Result getCommandTypeOne(@RequestParam String id) {
        CommandTypeGroupDTO commandTypeOne = commandTypeService.getCommandTypeOne(id);
        commandTypeOne.setPcMap(null);
        return Result.ok(commandTypeOne);
    }


    /**
     * 得到当前设备分组的父节点
     *
     * @param id
     * @return
     */
    @GetMapping("device-group-parent-node/{id}")
    public Result getDeviceGroupParentNode(@PathVariable("id") String id) {
        List<String> curentNodeParentNode = commandTypeService.getCurentNodeParentNode(id);
        return Result.ok(curentNodeParentNode);
    }


    @PostMapping("/{id}")
    public Result del(@PathVariable("id") String id) {
        commandTypeService.deleteGroupDevice(id);
        return Result.ok();
    }

    @GetMapping("/page")
    public Result pageList(int current, int size, String commandId) {
        IPage<CommandType> IPage = commandTypeService.findByPage(current, size, commandId);
        return Result.ok(IPage);
    }
}

