package com.deskmedia.business.device.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.device.service.DeviceControlService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.mapper.TcpConfigMapper;
import com.deskmedia.business.system.service.TcpConfigService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.dto.TablePlateInfoDTO;
import com.deskmedia.enumer.ConfigUse;
import com.deskmedia.enumer.LinuxActionType;
import com.deskmedia.enumer.NodeRiseFallCommand;
import com.deskmedia.enumer.NodeTypeEnum;
import com.deskmedia.enumer.config.BoardroomParamConfig;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.utils.HexUtil;
import com.deskmedia.utils.LinuxTablePlateUtils;
import com.deskmedia.utils.SocketUtils;
import com.deskmedia.utils.WakeUpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.ConnectException;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Created on 2020/10/16.
 *
 * @author 叶振东
 */
@Slf4j
@Service
public class DeviceControlServiceImpl implements DeviceControlService {
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private TcpConfigService tcpConfigService;
    @Autowired
    private TcpConfigMapper tcpConfigMapper;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Autowired
    private MeetingService meetingService;

    @Override
    public void sendSignal(Boardroom boardroom, String action, String deviceType, List<String> nodeIds) {

        SystemParamConfig.TcpTimesConfig tcpTimesConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.TCP_TIMES_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.TcpTimesConfig.class)).orElse(null);

        //获取会议室对应的参数配置
        List<String> roomConfigNo = new ArrayList<>();
        roomConfigNo.add(BoardroomParamConfig.LIFTING_COMMAND_TYPE.name());
        roomConfigNo.add(BoardroomParamConfig.TABLE_CARD_THREAD_NUMBER.name());
        Map<String, ParamConfigBusiness> roomConfigMap = paramConfigBusinessService.findList(boardroom.getPkid(), roomConfigNo).stream().collect(Collectors.toMap(ParamConfigBusiness::getConfigNo, config -> config, (c1, c2) -> c1));
        ParamConfigBusiness liftingCommandTypeParam = roomConfigMap.get(BoardroomParamConfig.LIFTING_COMMAND_TYPE.name());
        ParamConfigBusiness tableCardThreadNumberParam = roomConfigMap.get(BoardroomParamConfig.TABLE_CARD_THREAD_NUMBER.name());

        // 升降命令配置默认标准款升降命令
        String riseFallCommand = NodeRiseFallCommand.STANDARD_RISE_FALL_COMMAND.getValue();
        // 默认桌牌线程数
        Integer tableCardThreadNumber = Integer.parseInt(BoardroomParamConfig.TABLE_CARD_THREAD_NUMBER.getValue().toString());

        if (liftingCommandTypeParam != null) {
            riseFallCommand = liftingCommandTypeParam.getConfigValue();
        }
        if (tableCardThreadNumberParam != null) {
            tableCardThreadNumber = Integer.parseInt(tableCardThreadNumberParam.getConfigValue());
        }

        int times = 3;
        int latency = 800;
        int riseTimes = 3;
        int stopTimes = 3;
        int declineTimes = 1;
        if (tcpTimesConfig != null) {
            riseTimes = tcpTimesConfig.getRiseTimes();
            stopTimes = tcpTimesConfig.getStopTimes();
            declineTimes = tcpTimesConfig.getDeclineTimes();
            latency = tcpTimesConfig.getLatency();
        }
        //设备控制类型
        ConfigUse nodeToUse;

        //发送命令集合终端
        Integer[] deviceNum = {ConfigUse.rise.getValue(), ConfigUse.straw.getValue(), ConfigUse.table.getValue()};

        // 如果升降器和麦秆共用一个升降控制板，控制升降器或麦秆的时候用对应TCP配置
        if (riseFallCommand.equals(NodeRiseFallCommand.SCREEN_AND_MIKE_RISE_FALL_COMMAND.getValue())) {
            if ("rise".equals(deviceType) || "straw".equals(deviceType)) {
                nodeToUse = ConfigUse.screenMike;
            } else if ("table".equals(deviceType)) {
                nodeToUse = ConfigUse.table;
            } else {
                nodeToUse = ConfigUse.other;
            }

            //发送命令集合终端
            deviceNum = new Integer[]{ConfigUse.screenMike.getValue(), ConfigUse.table.getValue()};
        } else {
            // 如果是标准升降控制命令或全铝款升降控制命令，那么获取设备对应的TCP配置
            if ("rise".equals(deviceType)) {
                nodeToUse = ConfigUse.rise;
            } else if ("straw".equals(deviceType)) {
                nodeToUse = ConfigUse.straw;
            } else if ("table".equals(deviceType)) {
                nodeToUse = ConfigUse.table;
            } else {
                nodeToUse = ConfigUse.other;
            }
        }

        //定义一个ctp配置集合
        List<TcpConfig> defaultTcpConfigList = new ArrayList<>();

        if ("all".equals(deviceType)) {
            for (Integer num : deviceNum) {
                // 如果是停止方法，去除麦秆TCP配置
                if (!("stop".equals(action) && num.equals(ConfigUse.straw.getValue()))) {
                    //获取设备类型默认对应的TCP配置
                    List<TcpConfig> listtcp = tcpConfigService.findRoomTCPConfig(boardroom.getPkid(), num);
                    // 加入到命令集合
                    defaultTcpConfigList.addAll(listtcp);
                }
            }
        } else {
            //获取设备类型默认对应的TCP配置
            List<TcpConfig> listtcp1 = tcpConfigService.findRoomTCPConfig(boardroom.getPkid(), nodeToUse.getValue());
            // 加入到命令集合
            defaultTcpConfigList.addAll(listtcp1);
        }

        //TCP配置不能为空
        if (defaultTcpConfigList.isEmpty()) {
            throw new OtherException("未获取到升降服务");
        }

        //终端如果为空 则给全部终端发送
        if (nodeIds == null || nodeIds.isEmpty()) {
            // 原先的命令
            String command = null;
            // 全铝款的命令
            String aluminumCommand = null;
            // 升降器和麦秆共用一个控制板命令
            String screenMikeCommand = null;
            String speakCommand = null;
            switch (action) {
                //上升
                case "rise": {
                    // 标准款升降命令
                    command = "5A A5 FE AA 00 00 00 00 00 A8";
                    // 全铝款升降命令
                    aluminumCommand = "FF EE EE EE DD";
                    // 升降器和麦秆共用一个控制板命令
                    if ("rise".equals(deviceType)) {
                        screenMikeCommand = "5A A5 FE AA 00 00 00 00 00 A8";
                    } else if ("straw".equals(deviceType)) {
                        screenMikeCommand = "5A A5 FE 88 00 00 00 00 00 86";
                    } else {
                        screenMikeCommand = "5A A5 FE AC 00 00 00 00 00 AA";
                    }
                    times = riseTimes;
                    break;
                }
                //下降
                case "decline": {
                    // 标准款升降命令
                    command = "5A A5 FE BB 00 00 00 00 00 B9";
                    // 全铝款升降命令
                    aluminumCommand = "FF EE EE EE EE";
                    // 升降器和麦秆共用一个控制板命令
                    if ("rise".equals(deviceType)) {
                        screenMikeCommand = "5A A5 FE BB 00 00 00 00 00 B9";
                    } else if ("straw".equals(deviceType)) {
                        screenMikeCommand = "5A A5 FE 99 00 00 00 00 00 97";
                    } else {
                        screenMikeCommand = "5A A5 FE BD 00 00 00 00 00 BB";
                    }
                    times = declineTimes;
                    // 发言主机命令
                    speakCommand = "FB FF FF 06";
                    break;
                }
                //停止
                case "stop": {
                    // 标准款升降命令
                    command = "5A A5 FE CC 00 00 00 00 00 CA";
                    // 全铝款升降命令
                    aluminumCommand = "FF EE EE EE CC";
                    // 升降器和麦秆共用一个控制板命令
                    if ("rise".equals(deviceType)) {
                        screenMikeCommand = "5A A5 FE CC 00 00 00 00 00 CA";
                    } else if ("straw".equals(deviceType)) {
                        screenMikeCommand = "5A A5 FE 89 00 00 00 00 00 87";
                    } else {
                        screenMikeCommand = "5A A5 FE CE 00 00 00 00 00 CC";
                    }
                    times = stopTimes;
                    break;
                }
                default:
                    command = null;
                    // 全铝款升降命令默认
                    aluminumCommand = null;
                    screenMikeCommand = null;
            }
            // 查找会议室中linux桌牌终端
            if ("all".equals(deviceType) || "table".equals(deviceType)) {
                // 根据会议室编号与终端类型集合与设备id集合获取的终端
                List<TablePlateInfoDTO> tablePlateInfoDTOS = roomNodeRelService.getRoomNodesByRoomNoAndNodeType(boardroom.getRoomNo(),
                        Collections.singletonList(NodeTypeEnum.linuxTablePlate.getValue()));
                // 判断集合是否为非空
                if (CollectionUtil.isNotEmpty(tablePlateInfoDTOS)) {

                    // 使用自定义线程数控制桌牌
                    LinuxTablePlateUtils.controlLinuxTablePlate(tablePlateInfoDTOS, tableCardThreadNumber, LinuxActionType.getValue(action));
                }
                // 判断是否是只发送桌牌的，并且没有发送其他的数据的
                if ("table".equals(deviceType) && CollectionUtil.isEmpty(defaultTcpConfigList)) {
                    // 是则结束发送
                    return;
                }
            }

            ExecutorService cachedThreadPool = Executors.newCachedThreadPool();
            /**
             * 当设备发送全降时，有配置发言主机的，先发送关闭所有命令到发言主机解决全降之后发言主机发出刺耳声音
             */
            // 发送发言主机时判断是否不为空
            if (StringUtils.isNotEmpty(speakCommand)) {
                // 是则获取会议室中配置的发言主机配置
                List<TcpConfig> roomTcpConfig = tcpConfigMapper.findTCPConfigsByRoom(boardroom.getPkid(), ConfigUse.speakHost.getValue());
                // 判断会议室中配置发言主机不为空
                if (CollectionUtil.isNotEmpty(roomTcpConfig)) {
                    // 多个网转串多个发送升降器控制命令
                    for (TcpConfig tcpConfig : roomTcpConfig) {
                        String finalSpeakCommand = speakCommand;
                        int finalLatency = latency;
                        cachedThreadPool.submit(() -> {
                            try {
                                // 发送发言主机关闭所有命令
                                SocketUtils.socketSend(tcpConfig.getIp(), tcpConfig.getPort(), finalSpeakCommand, tcpConfig.getEncoding());
                                //等待配置的毫秒
                                try {
                                    Thread.sleep(finalLatency);
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                            } catch (IOException e) {
                                // 发送失败打印异常
                                log.error("发送发言主机关闭所有命令socket命令连接失败，IP：{}，端口：{}", tcpConfig.getIp(), tcpConfig.getPort());
                            }
                        });
                    }
                }
            }
            // 多个网转串启动多个线程发送升降器控制命令
            for (TcpConfig defaultTcpConfig : defaultTcpConfigList) {
                // 最终发送的命令，默认原先的命令
                String finalCommand = command;
                // 最终发送的命令，判断是否是全铝款升降命令，并且是升降机或麦秆类型网转串
                if (NodeRiseFallCommand.ALUMINUM_RISE_FALL_COMMAND.getValue().equals(riseFallCommand) && (ConfigUse.rise.getValue().equals(defaultTcpConfig.getUses()) || ConfigUse.straw.getValue().equals(defaultTcpConfig.getUses()))) {
                    // 是则使用全铝款升降命令
                    finalCommand = aluminumCommand;
                } else if (NodeRiseFallCommand.SCREEN_AND_MIKE_RISE_FALL_COMMAND.getValue().equals(riseFallCommand)) {
                    finalCommand = screenMikeCommand;
                }
                int finalTimes = times;
                int finalLatency = latency;
                // 最后发送的命令标识
                String finalCommandEnd = finalCommand;
                cachedThreadPool.submit(() -> {
                    for (int i = 0; i < finalTimes; i++) {
                        try {
                            SocketUtils.socketSend(defaultTcpConfig.getIp(), defaultTcpConfig.getPort(), finalCommandEnd, defaultTcpConfig.getEncoding());
                            if (i < finalTimes - 1) {
                                //等待配置的毫秒
                                Thread.sleep(finalLatency);
                            }
                        } catch (ConnectException | InterruptedException e) {
                            log.error("发送socket命令连接失败，IP：{}，端口：{}", defaultTcpConfig.getIp(), defaultTcpConfig.getPort());
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                });
            }

            cachedThreadPool.shutdown();

        } else {
            switch (action) {
                //上升
                case "rise": {
                    times = riseTimes;
                    break;
                }
                //下降
                case "decline": {
                    times = declineTimes;
                    break;
                }
                //停止
                case "stop": {
                    times = stopTimes;
                    break;
                }
            }
            /*对linux桌牌控制*/
            if ("all".equals(deviceType) || "table".equals(deviceType)) {
                // 根据会议室编号与终端类型集合与设备id集合获取的终端
                List<TablePlateInfoDTO> tablePlateInfoDTOS = roomNodeRelService.getRoomNodesByRoomNoAndNodeIds(boardroom.getRoomNo(),
                        Collections.singletonList(NodeTypeEnum.linuxTablePlate.getValue()), nodeIds);
                // 判断集合是否为非空
                if (CollectionUtil.isNotEmpty(tablePlateInfoDTOS)) {
                    // 使用自定义线程数控制桌牌
                    LinuxTablePlateUtils.controlLinuxTablePlate(tablePlateInfoDTOS, tableCardThreadNumber, LinuxActionType.getValue(action));
                }
                // 判断是否是只发送桌牌的，并且没有发送其他的数据的
                if ("table".equals(deviceType) && CollectionUtil.isEmpty(defaultTcpConfigList)) {
                    // 是则结束发送
                    return;
                }
            }
            //获取会议室终端和终端TCP信息 如果终端ID为空则获取该会议室下所有终端
            List<RoomNodeRel> roomNodeTcpInfos = roomNodeRelService.findListByRoomNoAndNodeIds(boardroom.getRoomNo(), nodeIds);


            ExecutorService cachedThreadPool = Executors.newCachedThreadPool();
            // 多个网转串启动多个线程发送升降机控制命令
            for (TcpConfig defaultTcpConfig : defaultTcpConfigList) {
                int finalTimes = times;
                int finalLatency = latency;
                // 赋值发送升降的命令final类型
                String finalRiseFallCommand = riseFallCommand;
                // 提交发送命令增加发送升降的命令值
                cachedThreadPool.submit(() -> sendSignalSelective(roomNodeTcpInfos, defaultTcpConfig, action, finalTimes, finalLatency, finalRiseFallCommand, deviceType));
            }
            cachedThreadPool.shutdown();

        }
    }

    @Override
    public void startup(String roomNo, List<String> nodeIds) {

        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        if (boardroom == null) {
            throw new OtherException("未获取到会议室信息");
        }


        //获取升降终端子网掩码配置
        String elevatorNodeSubnetMask = Optional.ofNullable(paramConfigBusinessService.findOne(boardroom.getPkid(), BoardroomParamConfig.ELEVATOR_NODE_SUBNET_MASK.name())).map(ParamConfigBusiness::getConfigValue).filter(StrUtil::isNotBlank).orElse(BoardroomParamConfig.ELEVATOR_NODE_SUBNET_MASK.getValue().toString());


        List<Node> nodeList = nodeService.findByIds(nodeIds);
        //未指定终端，则全部开机
        if (CollUtil.isEmpty(nodeList)) {
            RoomNodeRel roomNodeRelParam = new RoomNodeRel();
            roomNodeRelParam.setIsEnable(true);
            roomNodeRelParam.setRoomNo(roomNo);
            nodeList = nodeService.listByIds(roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                    .eq(RoomNodeRel::getIsEnable, true)
                    .eq(RoomNodeRel::getRoomNo, roomNo)).stream().map(RoomNodeRel::getNodeId).collect(Collectors.toSet()));
        }


        ExecutorService wakeUpThreadPool = Executors.newSingleThreadExecutor();
        try {
            List<Node> finalNodeList = nodeList;
            wakeUpThreadPool.execute(() -> {
                for (int i = 0; i < 2; i++) {
                    //遍历终端 发送信号
                    for (Node node : finalNodeList) {
                        //终端不能为空
                        if (node != null) {
                            // 获取设备IP
                            String ip = node.getNodeIp();
                            // 获取设备MAC地址
                            String mac = node.getMac();

                            if (StringUtils.isNotEmpty(ip) && StringUtils.isNotEmpty(mac)) {
                                WakeUpUtil.wakeUpDevice(ip, mac, elevatorNodeSubnetMask);
                                try {
                                    Thread.sleep(60);
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    }
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            });
        } finally {
            wakeUpThreadPool.shutdown();
        }
    }


    @Override
    public void deviceSwitchControl(List<RoomNodeRel> roomNodeRelList, boolean isEnable) {
        // 根据会议室编号分组
        Map<String, List<RoomNodeRel>> roomNodeRelMap = roomNodeRelList.stream().collect(Collectors.groupingBy(RoomNodeRel::getRoomNo));
        // 根据分组循环发送
        for (Map.Entry<String, List<RoomNodeRel>> entry : roomNodeRelMap.entrySet()) {
            // 分组下的设备集合数据
            List<RoomNodeRel> roomNodeRels = entry.getValue();
            // 获取会议室终端和终端TCP信息 如果终端ID为空则获取该会议室下所有终端
            String[] roomNodeRelIds = roomNodeRels.stream().map(BaseEntity::getPkid).toArray(String[]::new);
            // 发送websocket通知门牌调用客户端方法
            String socketDownloadCommand = SocketSend.composeSendInfo(isEnable ? "devicesWakeUp" : "devicesDormancy", null, null, null, null, roomNodeRelIds, null);
            // 分组的会议室编号
            String roomNo = entry.getKey();
            // 根据会议室编号查询配置的websocket信息，若没有配置则获取默认的
            WebSocketConfig webSocketConfig = webSocketConfigService.findRoomWebSocketConfigByRoomNo(roomNo);
            // 判断配置的信息是否为空
            if (ObjectUtil.isNull(webSocketConfig)) {
                // 为空抛出异常
                throw new OtherException("未获取到websocket配置");
            }
            // 请求的websocket地址
            String address = webSocketConfig.getAddress();
            // 判断是否开启了内部ip地址配置
            if (ConstKit.DEFAULT_TYPE_ONE == webSocketConfig.getIsOpenInternalAddress()) {
                // 是开启则获取内部的websocketIP地址
                address = webSocketConfig.getInternalAddress();
            }
            // 发送命令
            SocketSend.sendSimple(address, socketDownloadCommand);
        }
    }


    @Override
    public void shutdown(Boardroom boardroom, List<String> nodeIds) throws IOException {
        //获取设备类型默认对应的TCP配置
        ConfigUse scheduleConfig = ConfigUse.schedule;
        List<TcpConfig> list = tcpConfigService.findRoomTCPConfig(boardroom.getPkid(), scheduleConfig.getValue());
        TcpConfig defaultTcpConfig = null;
        if (CollectionUtil.isNotEmpty(list)) {
            defaultTcpConfig = list.get(0);
        } else {
            throw new OtherException("未获取到关机控制服务，服务类型：" + scheduleConfig.getName());
        }

        //TCP配置不能为空
        if (defaultTcpConfig == null) {
            throw new OtherException("未获取到TCP调度服务，服务类型：" + scheduleConfig.getName());
        }

        //获取会议室终端和终端TCP信息 如果终端ID为空则获取该会议室下所有终端
        List<RoomNodeRel> roomNodeTcpInfos = roomNodeRelService.findListByRoomNoAndNodeIds(boardroom.getRoomNo(), nodeIds);

        List<String> macs = new ArrayList<>();

        //遍历终端 发送信号
        for (RoomNodeRel roomNodeRel : roomNodeTcpInfos) {

            Node node = roomNodeRel.getNode();

            //终端不能为空
            if (node == null) {
                continue;
            }

            //获取设备MAC地址
            String mac = node.getMac();

            if (StringUtils.isEmpty(node.getMac())) {
                continue;
            }

            macs.add(mac);

        }

        //发送关机命令前先验证
        String validation = "hhhhhhhhj0000000000000000gggggggg";
        SocketUtils.socketSend(defaultTcpConfig.getIp(), defaultTcpConfig.getPort(), validation, defaultTcpConfig.getEncoding());

        //拼装关机命令
        String command = MessageFormat.format("hhhhhhhhi{0}{1}", CollectionUtil.join(macs, ","), "|;shutdown;Empty,123|2018120514412773916571gggggggg");
        // 发送关机命令(两次修改成一次)
        SocketUtils.socketSend(defaultTcpConfig.getIp(), defaultTcpConfig.getPort(), command, defaultTcpConfig.getEncoding());

    }

    @Override
    public void shutdown(List<Node> nodeList) {

        //获取会议室终端和终端TCP信息 如果终端ID为空则获取该会议室下所有终端
        String[] nodes = nodeList.stream().map(Node::getPkid).toArray(String[]::new);

        // 发送websocket通知门牌调用客户端方法
        String socketDownloadCommand = SocketSend.composeSendInfo("devicesDormancy", null, null, null, null, nodes, null);

        // 循环需要控制的终端绑定的会议室，获取会议室的websocket配置信息
        for (Node node : nodeList) {
            // 获取会议室信息
            Boardroom boardroom = boardroomService.findBoardroomByRoomNo(node.getRoomNo());
            // 获取websocket配置
            WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfig(boardroom.getPkid());
            // 如果没有绑定的websocket配置，则获取默认配置
            if (defaultWebSocketConfig == null) {
                defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfig(null);
                if (defaultWebSocketConfig == null) {
                    throw new OtherException("未获取到websocket配置");
                }
            }
            // 请求的websocket地址
            String address = defaultWebSocketConfig.getAddress();
            // 判断是否开启了内部ip地址配置
            if (ConstKit.DEFAULT_TYPE_ONE == defaultWebSocketConfig.getIsOpenInternalAddress()) {
                // 是开启则获取内部的websocketIP地址
                address = defaultWebSocketConfig.getInternalAddress();
            }
            // 发送命令
            SocketSend.sendSimple(address, socketDownloadCommand);
        }

    }

    /**
     * 根据tcp配置向指定升降机发送命令
     *
     * @param roomNodeTcpInfos
     * @param defaultTcpConfig
     * @param action
     * @return void
     * @author yezhendong
     * @date 2019-07-11
     */
    private void sendSignalSelective(List<RoomNodeRel> roomNodeTcpInfos, TcpConfig defaultTcpConfig, String action, int times, int latency, String riseFallCommand, String deviceType) {
        for (RoomNodeRel roomNodeRel : roomNodeTcpInfos) {

            Node node = roomNodeRel.getNode();
            //终端不能为空
            if (node == null) {
                continue;
            }

            TcpConfig tcpConfig = roomNodeRel.getTcpConfig() == null ? defaultTcpConfig : roomNodeRel.getTcpConfig();
            //TCP配置不能为空
            if (tcpConfig == null) {
                continue;
            }

            // 原先的命令
            String command = null;
            // 全铝款的命令
            String aluminumCommand = null;
            // 升降器和麦秆共用一个控制板命令
            String screenMikeCommand = null;

            //获取设备编号
            String eqNo = node.getDeviceNo();
            if (StringUtils.isEmpty(eqNo) || StringUtils.isEmpty(node.getMac())) {
                continue;
            }

            switch (action) {
                //上升
                case "rise": {
                    // 标准款升降命令
                    command = "5A A5 " + eqNo + " AA 00 00 00 00 00 ";
                    // 校验命令位置
                    command += HexUtil.CalcSum(command);
                    // 全铝款升降命令
                    aluminumCommand = "FF " + eqNo + " 11 10 DD";
                    // 升降器和麦秆共用一个控制板命令
                    if ("rise".equals(deviceType)) {
                        screenMikeCommand = "5A A5 " + eqNo + " AA 00 00 00 00 00 ";
                    } else if ("straw".equals(deviceType)) {
                        screenMikeCommand = "5A A5 " + eqNo + " 88 00 00 00 00 00 ";
                    } else {
                        screenMikeCommand = "5A A5 " + eqNo + " AC 00 00 00 00 00 ";
                    }
                    screenMikeCommand += HexUtil.CalcSum(screenMikeCommand);

                    break;
                }
                //下降
                case "decline": {
                    // 标准款升降命令
                    command = "5A A5 " + eqNo + " BB 00 00 00 00 00 ";
                    // 校验命令位置
                    command += HexUtil.CalcSum(command);
                    // 全铝款升降命令
                    aluminumCommand = "FF " + eqNo + " 11 10 EE";
                    // 升降器和麦秆共用一个控制板命令
                    if ("rise".equals(deviceType)) {
                        screenMikeCommand = "5A A5 " + eqNo + " BB 00 00 00 00 00 ";
                    } else if ("straw".equals(deviceType)) {
                        screenMikeCommand = "5A A5 " + eqNo + " 99 00 00 00 00 00 ";
                    } else {
                        screenMikeCommand = "5A A5 " + eqNo + " BD 00 00 00 00 00 ";
                    }
                    screenMikeCommand += HexUtil.CalcSum(screenMikeCommand);

                    break;
                }
                //停止
                case "stop": {
                    // 标准款升降命令
                    command = "5A A5 " + eqNo + " CC 00 00 00 00 00";
                    // 校验命令位置
                    command += HexUtil.CalcSum(command);
                    // 全铝款升降命令
                    aluminumCommand = "FF " + eqNo + " 11 10 CC";
                    // 升降器和麦秆共用一个控制板命令
                    if ("rise".equals(deviceType)) {
                        screenMikeCommand = "5A A5 " + eqNo + " CC 00 00 00 00 00";
                    } else if ("straw".equals(deviceType)) {
                        screenMikeCommand = "5A A5 " + eqNo + " 89 00 00 00 00 00 ";
                    } else {
                        screenMikeCommand = "5A A5 " + eqNo + " CE 00 00 00 00 00 ";
                    }
                    screenMikeCommand += HexUtil.CalcSum(screenMikeCommand);

                    break;
                }

                default:
                    continue;
            }
            // 最终发送的命令，默认原先的命令
            String finalCommand = command;
            // 最终发送的命令，判断是否是全铝款升降命令，并且是升降机或麦秆类型网转串
            if (NodeRiseFallCommand.ALUMINUM_RISE_FALL_COMMAND.getValue().equals(riseFallCommand) && (ConfigUse.rise.getValue().equals(tcpConfig.getUses()) || ConfigUse.straw.getValue().equals(tcpConfig.getUses()))) {
                // 是则使用全铝款升降命令
                finalCommand = aluminumCommand;
            } else if (NodeRiseFallCommand.SCREEN_AND_MIKE_RISE_FALL_COMMAND.getValue().equals(riseFallCommand)) {
                finalCommand = screenMikeCommand;
            }

            // 最后发送的命令标识
            String finalCommandEnd = finalCommand;

            System.out.println("发送命令：" + finalCommandEnd);

            for (int i = 0; i < times; i++) {
                try {
                    SocketUtils.socketSend(tcpConfig.getIp(), tcpConfig.getPort(), finalCommandEnd, tcpConfig.getEncoding());
                    if (i < times - 1) {
                        //等待配置的毫秒
                        Thread.sleep(latency);
                    }
                } catch (InterruptedException | IOException e) {
                    e.printStackTrace();
                }
            }

        }
    }
}
