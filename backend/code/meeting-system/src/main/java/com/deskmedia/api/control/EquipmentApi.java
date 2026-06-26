package com.deskmedia.api.control;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.device.entity.CommandType;
import com.deskmedia.business.device.entity.DeviceProtocol;
import com.deskmedia.business.device.service.ICommandTypeService;
import com.deskmedia.business.device.service.IDeviceProtocolService;
import com.deskmedia.utils.CRC;
import com.deskmedia.utils.SocketUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 设备控制api
 */
@RestController()
@RequestMapping("/control")
public class EquipmentApi {
    @Autowired
    private ICommandTypeService commandTypeService;
    @Autowired
    private IDeviceProtocolService deviceProtocolService;

    /**
     * 矩阵控制
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     */
    @PostMapping("/matrix")
    public ResultBean matrix(@RequestBody JSONObject params) {
        Integer in = params.getInteger("in");
        Integer out = params.getInteger("out");
        Integer close = params.getInteger("close");
        String deviceId = params.getString("deviceId");
        if (ObjectUtil.isNotNull(in)) {
            in = Math.abs(in);
        }

        if (ObjectUtil.isNotNull(out)) {
            out = Math.abs(out);
        }

        if (ObjectUtil.isNotNull(close)) {
            close = Math.abs(close);
        }

        CommandType commandType = commandTypeService.getById(deviceId);

        String controlDeviceId = commandType.getControlDeviceId();
        DeviceProtocol deviceProtocol = deviceProtocolService.getById(controlDeviceId);
        if (ObjectUtil.isNull(deviceProtocol)) {
            throw new RuntimeException("设备信息异常");
        }

        String ip = deviceProtocol.getIp();
        Integer port = deviceProtocol.getPort();
        Integer code = deviceProtocol.getCode();

        if (ObjectUtil.isNotNull(in) && ObjectUtil.isNotNull(out)) {
            String command = CRC.stringToHex(CRC.stringToAscii(in + "V" + out + "."));
            command = CRC.buildCommand(command, "rs232 3");
            SocketUtils.send(ip, port, command, code);
        }
        if (ObjectUtil.isNotNull(close)) {
            String command;
            if (close == -1) {
                command = CRC.stringToHex(CRC.stringToAscii("All$."));
            } else {
                command = CRC.stringToHex(CRC.stringToAscii(close + "$."));
            }
            command = CRC.buildCommand(command, "rs232 3");
            SocketUtils.send(ip, port, command, code);
        }
        return new ResultBean();
    }
}
