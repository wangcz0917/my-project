package com.deskmedia.api.com;


import com.deskmedia.business.device.service.DeviceControlService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.scheduler.utils.SpringContextUtil;
import com.fazecast.jSerialComm.SerialPort;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author zhouxiong
 * @date 2023/3/24
 */
@Service
public class DataAvailableListenerImpl implements DataAvailableListener{

    private static final Logger logger = LoggerFactory.getLogger(DataAvailableListenerImpl.class);

    private DeviceControlService deviceControlService;
    private BoardroomService boardroomService;
    private ParamConfigSystemService paramConfigSystemService;

    /**
     * 串口存在有效数据
     */
    @Override
    public void dataAvailable(SerialPort serialPort) throws IOException, InterruptedException {

        deviceControlService = SpringContextUtil.getBean(DeviceControlService.class);
        boardroomService = SpringContextUtil.getBean(BoardroomService.class);
        paramConfigSystemService = SpringContextUtil.getBean(ParamConfigSystemService.class);

        //获取命令延迟时间
        String comTimesConfig = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.COM_TIMES_CONFIG);

        //延迟命令
        Thread.sleep(Integer.valueOf(comTimesConfig) * 1000);

        logger.info("=========获取com口监听数据=========");
        //当前监听器监听到的串口返回数据 back
        byte[] back = SerialPortManager.readFromPort(serialPort);

        if (back!=null&& back.length!=0){
            //获取监听到的数据
            String cmd = new String(back);
            logger.info("com口发送的命令："+cmd);

            try {

                //操作类型
                String action = "";

                //终端ID
                List<String> nodeIds = null;

                //判断命令的完整性
                if (!cmd.startsWith("DM")){
                    logger.error("com口发送的命令不完整："+cmd);
                }else if (!cmd.endsWith("END")){
                    logger.error("com口发送的命令不完整："+cmd);
                }else{

                    //通过正则获取会议室id
                    String regEx = "[^0-9]";
                    Pattern pattern = Pattern.compile(regEx);
                    Matcher matcher = pattern.matcher(cmd);
                    String roomId = matcher.replaceAll("").trim();

                    if (StringUtils.isEmpty(roomId)){
                        logger.error("com口发送的命令不完整，缺少会议室id："+cmd);
                        return;
                    }

                    //当前操作的会议室
                    Boardroom boardroom = boardroomService.getById(roomId);
                    if (boardroom == null){
                        logger.error("未查询到指定会议室信息，会议室id："+roomId);
                        return;
                    }

                    //判断com口发送的命令操作类型
                    if (cmd.contains("DDDDD")){
                        //升降机全升命令
                        action = "rise";
                        deviceControlService.sendSignal(boardroom, action, "rise", nodeIds);
                    }else if (cmd.contains("CCCCC")){
                        //升降机全降命令
                        action = "decline";
                        deviceControlService.sendSignal(boardroom, action, "rise", nodeIds);
                    }else if (cmd.contains("AAAAA")){
                        //开机命令
                        deviceControlService.startup(boardroom.getRoomNo(), nodeIds);
                    }else if (cmd.contains("BBBBB")){
                        //关机命令
                        deviceControlService.shutdown(boardroom, nodeIds);
                    }else if (cmd.contains("EEEEE")){
                        //麦秆全升命令
                        action = "rise";
                        deviceControlService.sendSignal(boardroom, action, "straw", nodeIds);
                    }else if (cmd.contains("FFFFF")){
                        //麦秆全降命令
                        action = "decline";
                        deviceControlService.sendSignal(boardroom, action, "straw", nodeIds);
                    }else if (cmd.contains("GGGGG")){
                        //电子桌牌全升命令
                        action = "rise";
                        deviceControlService.sendSignal(boardroom, action, "table", nodeIds);
                    }else if (cmd.contains("HHHHH")){
                        //电子桌牌全降命令
                        action = "decline";
                        deviceControlService.sendSignal(boardroom, action, "table", nodeIds);
                    }
                }
            }catch (Exception e){
                e.printStackTrace();
            }

        }
    }
}
