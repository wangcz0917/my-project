package com.deskmedia.thread;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.device.entity.CommandType;
import com.deskmedia.business.device.entity.DeviceCommand;
import com.deskmedia.business.device.service.ICommandTypeService;
import com.deskmedia.business.device.service.IDeviceCommandService;
import com.deskmedia.business.device.service.IDeviceProtocolService;
import com.deskmedia.utils.SocketUtils;
import com.deskmedia.utils.SpringBeanUtil;

import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;


public class MonitorThread implements Runnable {
    private Socket socket;

    private static final String READ_STATUS = "44 4D  01 00 00 A3 92";

    public MonitorThread(Socket socket) {
        this.socket = socket;
    }

    //将字节数组转换为16进制字符串
    public String BinaryToHexString(byte[] bytes) {
        String hexStr = "0123456789ABCDEF";
        String result = "";
        String hex = "";
        for (byte b : bytes) {
            hex = String.valueOf(hexStr.charAt((b & 0xF0) >> 4));
            hex += String.valueOf(hexStr.charAt(b & 0x0F));
            result += hex + " ";
        }
        return result;
    }

    @Override
    public void run() {
        try {
            InputStream is = socket.getInputStream();
            int num = 0;
            while (true) {
                //心跳检测，判断socket是否连接正常
                if (num % 50 == 0) {
                    if (!SocketUtils.heartbeatDetection(socket)) {
                        break;
                    }
                }
                int available = is.available();
                if (available != 0) {
                    byte[] bt = new byte[available];
                    is.read(bt);
                    String hexString = BinaryToHexString(bt);
//                  System.out.println("输出:" + HexConvert.BinaryToHexString(bt));
                    hexString = hexString.replaceAll(" ", "")
                            .replaceAll("444D0100024F4BDEF8", "")
                            .replaceAll("444D0100024E4F8DF8", "");//去除空格
                    if (hexString.length() == 28) {
                        hexString = hexString.substring(12);
                        String buttonNum = hexString.substring(6, 8);
                        String status = hexString.substring(8, 10);
                        boolean isOpen = status.equals("01");
                        switch (buttonNum) {
                            case "01": {
                                /*打扫模式*/
                                eventHandle("打扫模式", isOpen);
                                System.out.print("打扫模式" + isOpen);
                                break;
                            }
                            case "02": {
                                /*视听模式*/
                                eventHandle("视听模式", isOpen);
                                System.out.print("视听模式" + isOpen);
                                break;
                            }
                            case "03": {
                                /*普通会议*/
                                eventHandle("普通会议", isOpen);
                                System.out.print("普通会议" + isOpen);
                                break;
                            }
                            case "04": {
                                /*结束会议*/
                                eventHandle("结束会议", isOpen);
                                System.out.print("结束会议" + isOpen);
                                break;
                            }
                            case "05": {
                                /*智能会议*/
                                eventHandle("智能会议", isOpen);
                                System.out.print("智能会议" + isOpen);
                                break;
                            }
                        }
                    }
                    if (StrUtil.isNotBlank(hexString)) {
                        System.out.println("收到消息：" + hexString);
                    }
                }
                num++;
                Thread.sleep(300);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


    public void eventHandle(String event, Boolean isOpen) {
        ICommandTypeService commandTypeService = SpringBeanUtil.getBean(ICommandTypeService.class);
        IDeviceCommandService deviceCommandService = SpringBeanUtil.getBean(IDeviceCommandService.class);
//        CommandType p = new CommandType();
//        p.setDescription(event);
        CommandType commandType = commandTypeService.getOne(new LambdaQueryWrapperX<CommandType>()
                .eq(CommandType::getDescription, event));
        if (ObjectUtil.isNotNull(commandType)) {
            String id = commandType.getPkid();
//            DeviceCommand d = new DeviceCommand();
//            d.setDeviceId(id);
            String actionId = isOpen ? "1" : "2";
//            d.setActionId(actionId);
            DeviceCommand deviceCommand = deviceCommandService.getOne(new LambdaQueryWrapperX<DeviceCommand>()
                    .eq(DeviceCommand::getDeviceId, id)
                    .eq(DeviceCommand::getActionId, actionId));
            if (ObjectUtil.isNotNull(deviceCommand)) {
                IDeviceProtocolService deviceProtocolService = SpringBeanUtil.getBean(IDeviceProtocolService.class);
                deviceProtocolService.sendCommand(deviceCommand.getPkid());
            }

        }

    }

}