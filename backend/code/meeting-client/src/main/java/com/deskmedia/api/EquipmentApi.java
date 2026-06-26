package com.deskmedia.api;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.device.entity.CommandType;
import com.deskmedia.enumer.ControlDataReadTypeEnum;
import com.deskmedia.business.device.entity.DeviceCommand;
import com.deskmedia.business.device.entity.DeviceProtocol;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.device.service.ICommandTypeService;
import com.deskmedia.business.device.service.IDeviceCommandService;
import com.deskmedia.business.device.service.IDeviceProtocolService;
import com.deskmedia.utils.CRC;
import com.deskmedia.utils.HexUtil;
import com.deskmedia.utils.SocketUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设备控制api
 */
@RestController()
@RequestMapping("/control")
public class EquipmentApi extends BaseApi {
    @Autowired
    private ICommandTypeService commandTypeService;
    @Autowired
    private IDeviceProtocolService deviceProtocolService;

    @Autowired
    private IDeviceCommandService deviceCommandService;

    @Autowired
    private BoardroomService boardroomService;
    //矩阵状态读取返回16进制截取头
    private static final String pre = "444D4000";
    //矩阵状态读取返回16进制截取尾
    private static final String end = "20417564696F2039362D2D3E30342C20";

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
            String command = CRC.conversionCommand(in + "V" + out + ".", commandType.getPort(), commandType.getIsHex());
            SocketUtils.send(ip, port, command, code);
        }
        if (ObjectUtil.isNotNull(close)) {
            String command;
            if (close == -1) {
                command = "All$.";
            } else {
                command = close + "$.";
            }
            command = CRC.conversionCommand(command, commandType.getPort(), commandType.getIsHex());
            SocketUtils.send(ip, port, command, code);
        }
        return ok();
    }

    /**
     * 矩阵控制
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     */
    @PostMapping("/matrixStatus")
    public ResultBean matrixStatus(@RequestBody JSONObject params) {
        Integer in = params.getInteger("in");
        String deviceId = params.getString("deviceId");
        if (ObjectUtil.isNotNull(in)) {
            in = Math.abs(in);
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
        List<Integer> rs = new ArrayList<>();
        if (ObjectUtil.isNotNull(in)) {
            String command =  CRC.conversionCommand("Status.",commandType.getPort(),false);
            Map<String, String> msg = new HashMap<>();
            ControlDataReadTypeEnum type = ControlDataReadTypeEnum.matrixStatus;
            try {
                SocketUtils.send(ip, port, command, code, msg, type, commandType.getPort());
                while (!msg.containsKey(type.getMessage())) {
                    Thread.sleep(200);
                }
                if (StrUtil.isBlank(msg.get(type.getMessage()))) {
                    return fail("读取设备状态超时");
                }
            } catch (Exception e) {
                return fail("读取设备状态异常");
            }
            String data = msg.get(type.getMessage());
            data = data.substring(data.indexOf(pre) + pre.length() + 4, data.indexOf(end));

            data = HexUtil.convertHexToString(data);
            Map<Integer, List<Integer>> rsMap = videoStringHandle(data);
            rs = rsMap.getOrDefault(in, rs);
        }

        return ok(rs);
    }

    @GetMapping("/readTemperatureAndHumidity")
    public ResultBean readTemperatureAndHumidity(String roomNo) throws InterruptedException {
        if (ObjectUtil.isNull(roomNo)) {
            return fail("会议室编号不能为空");
        }
        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        if(boardroom==null){
            return fail("不存在的会议室");
        }
//        CommandType c = new CommandType();
//        c.setDescription("读取温湿度");
//        c.setBoardroomId(boardroom.getPkid());
        CommandType commandType = commandTypeService.getOne(new LambdaQueryWrapperX<CommandType>()
                .eq(CommandType::getDescription, "读取温湿度")
                .eq(CommandType::getBoardroomId, boardroom.getPkid()));
        if (ObjectUtil.isNull(commandType)) {
            return fail("没有找到读取温湿度的设备");
        }
        String controlDeviceId = commandType.getControlDeviceId();
        DeviceProtocol deviceProtocol = deviceProtocolService.getById(controlDeviceId);
        if (ObjectUtil.isNull(deviceProtocol)) {
            return fail("设备信息异常");
        }

        String ip = deviceProtocol.getIp();
        Integer port = deviceProtocol.getPort();
        Integer code = deviceProtocol.getCode();
//        DeviceCommand d = new DeviceCommand();
//        d.setDeviceId(commandType.getPkid());
//        d.setActionId("1");
        DeviceCommand deviceCommand = deviceCommandService.getOne(new LambdaQueryWrapperX<DeviceCommand>()
                .eq(DeviceCommand::getDeviceId, commandType.getPkid())
                .eq(DeviceCommand::getActionId, "1"));
        if (ObjectUtil.isNull(deviceCommand)) {
            return fail("获取读取温湿度命令异常");
        }
        String executeCommand = deviceCommand.getExecuteCommand();
        Map<String, String> rs = new HashMap<>();
        ControlDataReadTypeEnum type = ControlDataReadTypeEnum.temperatureAndHumidity;

        SocketUtils.send(ip, port, executeCommand, code, rs, type, commandType.getPort());
        while (!rs.containsKey(type.getMessage())) {
            Thread.sleep(200);
        }
        if (StrUtil.isBlank(rs.get(type.getMessage()))) {
            return fail("读取温湿度超时");
        }

        String data = rs.get(type.getMessage());
        int idx = data.indexOf(type.getFeature()) + type.getFeature().length();
        String temperature = data.substring(idx, idx + 4);
        String humidity = data.substring(idx + 4, idx + 8);
        rs.put("temperature", Integer.parseInt(temperature, 16) / 10.0 + "℃");
        rs.put("humidity", Integer.parseInt(humidity, 16) / 10.0 + "%RH");
        return ok(rs);
    }


    private static Map<Integer, List<Integer>> videoStringHandle(String s) {
        s = s.replace("STATUS:", "").trim();
        String[] split = s.split(",");
        Map<Integer, List<Integer>> map = new HashMap<>();
        for (String x : split) {
            if (x.trim().startsWith("Video")) {
                x = x.replace("Video", "").trim();
                String[] sp = x.split("-->");
                String in = sp[0];
                String out = sp[1];
                Integer o = Integer.valueOf(out) * -1;
                Integer i = Integer.valueOf(in);
                if (map.containsKey(i)) {
                    List<Integer> list = map.get(i);
                    list.add(o);
                } else {
                    List<Integer> l = new ArrayList<>();
                    l.add(o);
                    map.put(i, l);
                }
            }
        }
        return map;
    }
}
