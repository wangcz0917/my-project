package com.deskmedia.api.xxm;


import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.device.entity.CommandType;
import com.deskmedia.business.device.entity.DeviceProtocol;
import com.deskmedia.enumer.DeviceControlTypeEnum;
import com.deskmedia.enumer.DeviceProtocolCodeFormatEnum;
import com.deskmedia.enumer.PortEnum;
import com.deskmedia.business.device.service.ICommandTypeService;
import com.deskmedia.business.device.service.IDeviceCommandService;
import com.deskmedia.business.device.service.IDeviceProtocolService;
import com.deskmedia.utils.Result;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-12
 */
@RestController
@RequestMapping("device-protocol")
public class DeviceProtocolController {

    @Autowired
    private IDeviceProtocolService deviceProtocolService;
    @Autowired
    private ICommandTypeService commandTypeService;
    @Autowired
    private IDeviceCommandService deviceCommandService;

    @GetMapping("page-list")
    public Result pageList(int current, int size, DeviceProtocol deviceProtocol) {
        IPage<DeviceProtocol> deviceProtocolPage = deviceProtocolService.getDeviceProtocolPage(current, size, deviceProtocol);
        return Result.ok(deviceProtocolPage);
    }

    @GetMapping("list")
    public Result list(DeviceProtocol deviceProtocol) {
        List<DeviceProtocol> list = deviceProtocolService.list();
        return Result.ok(list);
    }


    @PostMapping("save")
    public Result save(@RequestBody DeviceProtocol deviceProtocol) {
        deviceProtocolService.save(deviceProtocol);
        return Result.ok();
    }

    @GetMapping("get")
    public Result get(@RequestParam String id) {
        DeviceProtocol deviceProtocol = deviceProtocolService.getById(id);
        return Result.ok(deviceProtocol);
    }

    @GetMapping("get-other")
    public Result getOther() {
        List<Map<String, Object>> deviceProtocolCodes = DeviceProtocolCodeFormatEnum.queryAll();
        List<Map<String, Object>> deviceControlTypes = DeviceControlTypeEnum.queryAll();
        Map<String, Object> values = new HashMap<>(2);
        values.put("deviceProtocolCodes", deviceProtocolCodes);
        values.put("deviceControlTypes", deviceControlTypes);
        return Result.ok(values);
    }

    @GetMapping("portEnum")
    public Result portEnum() {
        List<Map<String, Object>> portList = PortEnum.queryAll();
        Map<String, Object> values = new HashMap<>(2);
        values.put("portList", portList);
        return Result.ok(values);
    }

    @PostMapping("update")
    public Result update(@RequestBody DeviceProtocol deviceProtocol) {
        deviceProtocolService.updateById(deviceProtocol);
        return Result.ok();
    }

    @PostMapping("{deviceProtocolId}")
    public Result del(@PathVariable("deviceProtocolId") String id) {
        //查看设备表 有没有用到该协议 用到了不允许删除 协议
        List<CommandType> commandTypeList = commandTypeService.list(new LambdaQueryWrapperX<CommandType>()
                .eq(CommandType::getControlDeviceId, id));
        if (CollectionUtil.isNotEmpty(commandTypeList)) {
            return Result.error("有设备使用该协议，不能删除！");
        }
        deviceProtocolService.removeById(id);
        return Result.ok();
    }

    @GetMapping("sendCommand")
    public Result sendCommand(String id) {
        deviceProtocolService.sendCommand(id);
        return Result.ok();
    }
}

