package com.deskmedia.api.xxm;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.business.device.entity.CommandType;
import com.deskmedia.enumer.DeviceCommandTypeEnum;
import com.deskmedia.business.device.service.ICommandTypeService;
import com.deskmedia.utils.Result;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-16
 */
@RestController
@RequestMapping("/device-command")
public class DeviceCommandApi {

    @Autowired
    private ICommandTypeService commandTypeService;

    @GetMapping("page-list")
    public Result pageList(int current, int size, CommandType commandType) {
        commandType.setCommandId(DeviceCommandTypeEnum.ACTION.getValue());
        IPage<CommandType> commandTypePage = commandTypeService.getCommandTypePage(current, size, commandType);
        return Result.ok(commandTypePage);
    }
}

