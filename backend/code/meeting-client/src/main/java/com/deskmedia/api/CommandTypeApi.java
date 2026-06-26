package com.deskmedia.api;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.device.entity.CommandType;
import com.deskmedia.business.device.entity.DeviceCommand;
import com.deskmedia.business.device.entity.DeviceProtocol;
import com.deskmedia.dto.AndroidParamDTO;
import com.deskmedia.dto.ExecuteCommandDTO;
import com.deskmedia.enumer.ControlDataReadTypeEnum;
import com.deskmedia.enumer.DeviceTypeEnum;
import com.deskmedia.enumer.DoorLockStatus;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.device.service.ICommandTypeService;
import com.deskmedia.business.device.service.IDeviceCommandService;
import com.deskmedia.business.device.service.IDeviceProtocolService;
import com.deskmedia.init.DoorInit;
import com.deskmedia.init.DoorUtil;
import com.deskmedia.utils.CRC;
import com.deskmedia.utils.SocketUtils;
import com.deskmedia.vo.HCNetSDK;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("commandType")
public class CommandTypeApi extends BaseApi {
    @Autowired
    private ICommandTypeService commandTypeService;
    @Autowired
    private IDeviceCommandService deviceCommandService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private IDeviceProtocolService deviceProtocolService;

    public static HCNetSDK hCNetSDK;


    @Value("${haikang.userName}")
    private String hkuserName;
    @Value("${haikang.password}")
    private String hkpassword;
    @Value("${haikang.path}")
    private String hkpath;
    @Value("${haikang.ip}")
    private String hkIp;
    @Value("${haikang.port}")
    private short hkPort;


    private static final String READ_WINDOW_STATUS = "55AAAA553022010A0A00000001020001010100000000";

    private static final String WINDOW_PRE = "0A0A0000000102";

    /**
     * 根据会议室id获取会议室下所有设备
     */
    @GetMapping("/getDeviceByRoomNo")
    public ResultBean getDeviceByRoomNo(String roomNo) {
        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        Map<String, Object> res = new HashMap<>();
        if (ObjectUtil.isNotNull(boardroom)) {
            List<CommandType> devices = commandTypeService.getDeviceByBoardroomId(boardroom.getPkid());
            devices = devices.stream().filter(d -> !ObjectUtil.equal(false, d.getIsShow())).collect(Collectors.toList());
            Map<Integer, List<CommandType>> deviceMap = devices.stream().filter(d -> ObjectUtil.isNotNull(d.getDeviceType())).collect(Collectors.groupingBy(CommandType::getDeviceType));
            for (Integer key : deviceMap.keySet()) {
                if (key.equals(DeviceTypeEnum.MATRIX_DEVICE.getValue())) {
                    Map<String, List<CommandType>> m = new HashMap<>();
                    List<CommandType> commandTypes = deviceMap.get(key);
                    m.put("in", commandTypes.stream().filter(c -> ObjectUtil.isNotNull(c.getMatrixPort()) && c.getMatrixPort() > 0).collect(Collectors.toList()));
                    m.put("out", commandTypes.stream().filter(c -> ObjectUtil.isNotNull(c.getMatrixPort()) && c.getMatrixPort() < 0).collect(Collectors.toList()));
                    res.put(DeviceTypeEnum.getName(key), m);
                } else {
                    res.put(DeviceTypeEnum.getName(key), deviceMap.get(key));
                }
            }

        }
        return ok(res);
    }


    /**
     * 根据会议室id获取会议室下所有设备和状态值
     */
    @GetMapping("/getDeviceStatusByRoomNo")
    public ResultBean getDeviceStatusByRoomNo(String roomNo) {
        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        Map<String, Object> res = new HashMap<>();
        if (ObjectUtil.isNotNull(boardroom)) {
            List<CommandType> devices = commandTypeService.getDeviceByBoardroomId(boardroom.getPkid());
            devices = devices.stream().filter(d -> !ObjectUtil.equal(false, d.getIsShow())).collect(Collectors.toList());
            Map<Integer, List<CommandType>> deviceMap = devices.stream().filter(d -> ObjectUtil.isNotNull(d.getDeviceType())).collect(Collectors.groupingBy(CommandType::getDeviceType));
            List<CommandType> singleDevices = deviceMap.get(DeviceTypeEnum.SINGLE_DEVICE.getValue());
            List<CommandType> doors = new ArrayList<>();
            List<CommandType> windows = new ArrayList<>();
            if (ObjectUtil.isNotNull(singleDevices) && !singleDevices.isEmpty()) {
                doors = singleDevices.stream().filter(c -> c.getDescription().contains("门")).collect(Collectors.toList());
                windows = singleDevices.stream().filter(c -> c.getDescription().contains("窗")).collect(Collectors.toList());
            }
            if (!doors.isEmpty()) {
                DoorInit.initParems(hkpath, hkIp, hkPort, hkuserName, hkpassword);
                Integer doorStatus = DoorUtil.getDoorStatus();
                for (CommandType commandType : doors) {
                    commandType.setIsOpen(ObjectUtil.equal(doorStatus, DoorLockStatus.open.getValue()));
                }
            }

            if (!windows.isEmpty()) {
                String controlDeviceId = windows.get(0).getControlDeviceId();
                DeviceProtocol deviceProtocol = deviceProtocolService.getById(controlDeviceId);
                if (ObjectUtil.isNull(deviceProtocol)) {
                    throw new RuntimeException("设备信息异常");
                }

                String ip = deviceProtocol.getIp();
                Integer port = deviceProtocol.getPort();
                Integer code = deviceProtocol.getCode();

                for (CommandType window : windows) {
//                    DeviceCommand d = new DeviceCommand();
//                    d.setDeviceId(window.getPkid());
                    List<DeviceCommand> deviceCommands = deviceCommandService.list(new LambdaQueryWrapperX<DeviceCommand>()
                            .eq(DeviceCommand::getDeviceId, window.getPkid()));
                    //读取窗帘指令
                    String command = CRC.conversionCommand(READ_WINDOW_STATUS, window.getPort(), deviceCommands.get(0).getIsHex());
                    Map<String, String> msg = new HashMap<>();
                    ControlDataReadTypeEnum type = ControlDataReadTypeEnum.WINDOW_STATUS;
                    try {
                        SocketUtils.send(ip, port, command, code, msg, type, window.getPort());
                        while (!msg.containsKey(type.getMessage())) {
                            Thread.sleep(200);
                        }
                        String status = msg.get(type.getMessage());
                        if (StrUtil.isBlank(status)) {
                            //读取温湿度失败
                            continue;
                        }
                        int idx = status.indexOf(WINDOW_PRE) + WINDOW_PRE.length();
                        status = status.substring(idx, idx + 2);
                        window.setIsOpen(!status.equals("00"));
                    } catch (Exception e) {
                        //读取温湿度失败
                        continue;
                    }


                }
            }

            for (Integer key : deviceMap.keySet()) {
                if (key.equals(DeviceTypeEnum.MATRIX_DEVICE.getValue())) {
                    Map<String, List<CommandType>> m = new HashMap<>();
                    List<CommandType> commandTypes = deviceMap.get(key);
                    m.put("in", commandTypes.stream().filter(c -> ObjectUtil.isNotNull(c.getMatrixPort()) && c.getMatrixPort() > 0).collect(Collectors.toList()));
                    m.put("out", commandTypes.stream().filter(c -> ObjectUtil.isNotNull(c.getMatrixPort()) && c.getMatrixPort() < 0).collect(Collectors.toList()));
                    res.put(DeviceTypeEnum.getName(key), m);
                } else {
                    res.put(DeviceTypeEnum.getName(key), deviceMap.get(key));
                }
            }

        }
        return ok(res);
    }

    @GetMapping("sendCommand")
    public ResultBean sendCommand(String id) {
        DeviceCommand deviceCommand = deviceCommandService.getById(id);
        CommandType commandType = commandTypeService.getById(deviceCommand.getDeviceId());
        if (ObjectUtil.equal(commandType.getDescription(), "门禁")) {
            String command = deviceCommand.getCommand();
            try {
                // TODO 后续根据会议室获取门禁配置地址
                DoorInit.initParems(hkpath, hkIp, hkPort, hkuserName, hkpassword);
                DoorUtil.OpOrCl_Door(-1, Integer.valueOf(command));
            } catch (Exception e) {
                return fail("执行门禁操作出错");
            }

        } else {
            AndroidParamDTO androidParamDTO = new AndroidParamDTO();
            androidParamDTO.setDeviceId(deviceCommand.getDeviceId());
            androidParamDTO.setActionId(deviceCommand.getActionId());
            List<ExecuteCommandDTO> executeCommandDTOS = commandTypeService.executeCommand(androidParamDTO);
            ExecuteCommandDTO exec = new ExecuteCommandDTO();
            exec.getCommandGroupMap(executeCommandDTOS);
        }

        return new ResultBean();
    }
}
