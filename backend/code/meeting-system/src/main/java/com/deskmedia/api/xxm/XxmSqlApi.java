package com.deskmedia.api.xxm;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.business.device.entity.CommandName;
import com.deskmedia.business.device.entity.CommandTypeRel;
import com.deskmedia.business.device.entity.DeviceCommand;
import com.deskmedia.business.device.entity.DeviceProtocol;
import com.deskmedia.business.device.service.ICommandNameService;
import com.deskmedia.business.device.service.ICommandTypeRelService;
import com.deskmedia.business.device.service.IDeviceCommandService;
import com.deskmedia.business.device.service.IDeviceProtocolService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("xxm/")
@Slf4j
public class XxmSqlApi {

    @Autowired
    private ICommandTypeRelService commandTypeRelService;
    @Autowired
    private ICommandNameService commandNameService;
    @Autowired
    private IDeviceCommandService deviceCommandService;
    @Autowired
    private IDeviceProtocolService deviceProtocolService;

    @GetMapping("/rel")
    public String test() {
        List<CommandTypeRel> commandTypeRels = commandTypeRelService.list();
        return JSON.toJSONString(commandTypeRels);
    }

    @GetMapping("/name")
    public String name() {
        List<CommandName> commandNames = commandNameService.list();
        return JSON.toJSONString(commandNames);
    }

    @GetMapping("/command")
    public String command() {
        List<DeviceCommand> deviceCommands = deviceCommandService.list();
        return JSON.toJSONString(deviceCommands);
    }

    @GetMapping("/protocol")
    public String command(Integer current, Integer size) {
        IPage<DeviceProtocol> deviceProtocolPage = deviceProtocolService.getDeviceProtocolPage(current, size,null);
        return JSON.toJSONString(deviceProtocolPage);
    }
}
