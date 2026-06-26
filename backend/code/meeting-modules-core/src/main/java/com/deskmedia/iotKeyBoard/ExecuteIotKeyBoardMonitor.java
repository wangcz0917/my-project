package com.deskmedia.iotKeyBoard;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.business.device.service.DeviceControlService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.concurrent.BasicThreadFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Created on 2022/5/13.
 * 执行iot按键板监听
 *
 * @author 杨敖迪
 */
@Slf4j
public class ExecuteIotKeyBoardMonitor extends Thread {
    /**
     * 日志记录
     */
    private final static Logger logger = LoggerFactory.getLogger(ExecuteIotKeyBoardMonitor.class);
    /**
     * 连接的socket
     */
    private Socket socket;
    /**
     * 执行的任务计划
     */
    private static ScheduledFuture<?> scheduledFuture;
    /**
     * 是否已经开启断开检测的状态
     */
    private static boolean isOpenDisconnectStatus = Boolean.TRUE;
    /**
     * 监听的对象数据
     */
    private TcpConfig tcpConfig;
    /**
     * 配置对应的会议室集合
     */
    private List<Boardroom> roomList;
    /**
     * 执行命令对象数据
     */
    private DeviceControlService deviceControlService;


    /**
     * 监听类文件重载方法
     *
     * @param tcpConfig iot按键板配置对象
     * @return
     * @author yangaodi
     * @date 2022/5/16 9:26:56
     */
    public ExecuteIotKeyBoardMonitor(TcpConfig tcpConfig, List<Boardroom> roomList, DeviceControlService deviceControlService) {
        this.tcpConfig = tcpConfig;
        this.roomList = roomList;
        this.deviceControlService = deviceControlService;
    }


    @Override
    public void start() {
        // 设置线程名称，iot按键板标识名称+对象的id
        this.setName(ConstKit.IOT_KEY_BOARD.concat(tcpConfig.getPkid().toString()));
        // 打印开始信息
        logger.info("start方法被调用，当前开始名称为《{}》iot按键板线程", this.getName());
        // 开始执行
        super.start();
    }

    @Override
    public void run() {
        // 开始执行前连接iot按键板的服务器
        this.socket = connect();
        // 开始运行
        super.run();
        // 打印运行信息
        logger.info("run方法被调用，当前执行名称为《{}》iot按键板线程", this.getName());
        // 创建单个执行线程
        ScheduledExecutorService scheduledExecutorService = new ScheduledThreadPoolExecutor(1, new BasicThreadFactory.Builder().namingPattern("ping-tot-keyBoard-%d").daemon(Boolean.TRUE).build());
        // 创建每隔5s定时获取连接正常任务
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                // 捕获异常
                try {
                    // 获取java中telnet测试IP和端口号是否连通
                    boolean connected = telnetPort();
                    // 判断不联通的状态
                    if (!connected) {
                        // 打印异常信息
                        logger.error("iot按键板ping值返回：false,服务器连接不通：{}：{}", tcpConfig.getIp(), tcpConfig.getPort());
                        // 判断连接信息不为空
                        if (!ObjectUtils.isEmpty(socket)) {
                            try {
                                // 关闭当前socket连接
                                socket.close();
                            } catch (IOException ex) {
                                ex.printStackTrace();
                            }
                        }
                        // 连接异常则停止检测
                        scheduledFuture.cancel(false);
                        // 关闭检测设置状态
                        isOpenDisconnectStatus = Boolean.FALSE;
                    }
                    // 异常捕获
                } catch (Exception e) {
                    // 判断连接信息不为空
                    if (!ObjectUtils.isEmpty(socket)) {
                        try {
                            // 关闭当前socket连接
                            socket.close();
                        } catch (IOException ex) {
                            ex.printStackTrace();
                        }
                    }
                    // 连接异常则停止检测
                    scheduledFuture.cancel(false);
                    // 关闭检测设置状态
                    isOpenDisconnectStatus = Boolean.FALSE;
                    // 打印异常信息
                    logger.error("iot按键板连接soket检测到异常：{}：{}", tcpConfig.getIp(), tcpConfig.getPort(), e);
                }
            }
        };
        // 执行任务设置时间段
        scheduledFuture = scheduledExecutorService.scheduleAtFixedRate(runnable, 0, 5, TimeUnit.SECONDS);
        // 数据解析的集合对象值
        List<String> list = new LinkedList<>();
        // 执行条件，线程没有被中断
        while (!Thread.currentThread().isInterrupted()) {
            // 字节输入流
            InputStream input = null;
            // 捕获异常
            try {
                // 判断连接信息为空或则关闭的状态情况下
                if (socket == null || socket.isClosed()) {
                    // 重新连接
                    this.socket = connect();
                    // 跳出本次循环
                    continue;
                }
                // 判断检测状态是否是关闭的
                if (!isOpenDisconnectStatus) {
                    // 设置开启检测状态
                    isOpenDisconnectStatus = Boolean.TRUE;
                    // 是则开启检测
                    scheduledFuture = scheduledExecutorService.scheduleAtFixedRate(runnable, 0, 5, TimeUnit.SECONDS);
                    // 跳出本次循环
                    continue;
                }
                // 清除一下数据
                list.clear();
                // 创建byte字节对象类型
                byte[] data = new byte[14];
                // 获取返回一个从服务器返回的数据
                input = socket.getInputStream();
                // 读取数据到字节对象中
                int len = input.read(data);
                // 判断数据大小大于零
                if (len > 0) {
                    // 循环解析
                    for (byte datum : data) {
                        // 流转换为十六进制字符串
                        String hex = Integer.toHexString(datum & 0xFF).toUpperCase();
                        // 判断数据等于1
                        if (hex.length() == 1) {
                            // 位数计算
                            hex = 0 + hex;
                        }
                        // 放入集合中
                        list.add(hex);
                    }
                    // 接收按钮的事件数据
                    List<String> buttonList = new ArrayList<String>(Arrays.asList("AA", "BB", "CC"));
                    // 集合长度为14:其中7-11为变化数据,7-8组网ID,9-10发送者ID,11动作==>AA单击 CC双击 BB长按
                    if (!(list.get(7) + list.get(8)).equals("0000") && buttonList.contains(list.get(11))) {
                        // 判断接收到的操作
                        String action = list.get(11).equals("AA") ? "单击" : list.get(11).equals("BB") ? "长按" : list.get(11).equals("CC") ? "双击" : "未知";
                        // 打印接收到的数据
                        logger.info("接收到iot按键板的信息，组网id(接收板)为：{}，发送者id（按钮）为：{}，操作的命令为：{}", list.get(7) + list.get(8), list.get(9) + list.get(10), action);
                        // 按钮id
                        String buttonId = list.get(9) + list.get(10);
                        // 处理执行操作的命令
                        this.executionOperateOrder(buttonId, action);
                    }
                }
            } catch (Exception e) {
                // 判断连接信息不为空
                if (!ObjectUtils.isEmpty(input)) {
                    try {
                        // 关闭字节输入流
                        input.close();
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                }
                // 判断连接信息不为空
                if (!ObjectUtils.isEmpty(socket)) {
                    try {
                        // 关闭当前socket连接
                        socket.close();
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                }
                // 判断还没有中断线程
                if (!Thread.currentThread().isInterrupted()) {
                    // 异常之后重新连接
                    this.socket = connect();
                    // 错误打印
                    logger.error("iot按键板线程中执行任务出错", e);
                }
            }
        }
        // 执行完毕之后停止检测
        scheduledFuture.cancel(false);
        // 关闭检测设置状态
        isOpenDisconnectStatus = Boolean.FALSE;
    }

    @Override
    public void interrupt() {
        // 打印中断信息
        logger.info("interrupt方法被调用，正在停止名称为《{}》iot按键板线程", this.getName());
        // 判断连接信息不为空
        if (!ObjectUtils.isEmpty(socket)) {
            try {
                // 关闭当前socket连接
                socket.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
        // 执行完毕之后停止检测
        scheduledFuture.cancel(false);
        // 关闭检测设置状态
        isOpenDisconnectStatus = Boolean.FALSE;
        // 标记线程中断停止
        super.interrupt();
    }

    /**
     * Socket连接
     *
     * @return java.net.Socket
     * @author yangaodi
     * @date 2022/5/14 9:05:09
     */
    public Socket connect() {
        // 异常捕获
        try {
            // 根据地址端口连接
            Socket socket = new Socket(tcpConfig.getIp(), tcpConfig.getPort());
            // 设置连接超时时间10秒
            socket.setSoTimeout(10 * 1000);
            // 日志打印
            logger.info("已成功连接到iot按键板服务器:{}:{}", tcpConfig.getIp(), tcpConfig.getPort());
            // 返回连接的对象
            return socket;
            // 捕获到异常处理
        } catch (IOException e) {
            // 错误打印
            logger.error("连接到iot按键板服务器失败:{}:{}", tcpConfig.getIp(), tcpConfig.getPort(), e);
        }
        // 返回为空对象
        return null;
    }

    /**
     * java中telnet测试IP和端口号是否连通
     *
     * @return boolean
     * @author yangaodi
     * @date 2021/12/15 19:45:20
     */
    public boolean telnetPort() throws IOException {
        // 创建连接对象
        Socket connect = new Socket();
        // 设置默认连接不通的
        boolean res = false;
        // 建立连接
        connect.connect(new InetSocketAddress(tcpConfig.getIp(), tcpConfig.getPort()), 3000);
        // 能telnet通返回true，否则返回false，//通过现有方法查看连通状态
        res = connect.isConnected();
        // 关闭连接
        connect.close();
        // 返回结果
        return res;
    }

    /**
     * 处理执行操作的命令
     *
     * @param action
     * @return void
     * @author yangaodi
     * @date 2022/5/16 14:25:43
     */
    public void executionOperateOrder(String buttonId, String action) {
        // 判断配置是否未绑定会议室
        if (CollectionUtil.isEmpty(roomList)) {
            logger.error("{}:{}配置未绑定会议室不发送命令", tcpConfig.getIp(), tcpConfig.getPort());
            return;
        }
        // 捕获异常
        try {
            // 命令类型
            Integer commandType = -1;
            // 获取配置的按钮数据
            String configData = tcpConfig.getConfigData();
            // 判断数据不为空
            if (StringUtils.isNotEmpty(configData)) {
                // 配置按钮数据对象数组化
                JSONArray objects = JSONArray.parseArray(configData);
                // 筛选出对应的按钮id对象数据
                Object controlId1 = objects.stream().filter(item -> {
                    // 获取每项的对象值
                    JSONObject jsonObject = JSONObject.parseObject(item.toString());
                    // 获取设置的按钮id
                    String controlId = jsonObject.getString("controlId");
                    // 返回符合按钮id的对象
                    return buttonId.equals(controlId);
                }).findFirst().orElse(null);
                // 判断获取的按钮数据不为空
                if (controlId1 != null) {
                    // 对应按钮id的对象数据
                    JSONObject jsonObject = JSONObject.parseObject(controlId1.toString());
                    // 获取按钮数组数据
                    JSONArray button = jsonObject.getJSONArray("button");
                    // 循环按钮数组数据
                    for (Object object : button) {
                        // 按钮数据对象化
                        JSONObject jsonObject1 = JSONObject.parseObject(object.toString());
                        // 获取按钮的名称
                        String label = jsonObject1.getString("label");
                        // 获取指定的命令类型
                        Integer model = jsonObject1.getInteger("model");
                        // 判断当前执行的按钮与按钮数组中的数据是否一致
                        if (action.equals(label)) {
                            // 一致则获取命令类型
                            commandType = model;
                        }
                    }
                }
            }
            // 筛选执行命令类型
            switch (commandType) {
                case 0: {
                    logger.info("执行《全升》命令");
                    // 循环当前iot按键板绑定的会议室编号集合发送命令
                    for (Boardroom boardroom : roomList) {
                        // 创建单个执行线程
                        ScheduledExecutorService scheduledExecutorService = new ScheduledThreadPoolExecutor(1, new BasicThreadFactory.Builder().namingPattern("ping-tot-keyBoard-%d").daemon(Boolean.TRUE).build());
                        // 异步线程执行发送命令
                        Runnable runnable = new Runnable() {
                            @Override
                            public void run() {
                                // 发送命令
                                deviceControlService.sendSignal(boardroom, "rise", "rise", null);
                            }
                        };
                        scheduledExecutorService.submit(runnable);
                    }
                    break;
                }
                case 1: {
                    logger.info("执行《全降》命令");
                    // 循环当前iot按键板绑定的会议室编号集合发送命令
                    for (Boardroom boardroom : roomList) {
                        // 创建单个执行线程
                        ScheduledExecutorService scheduledExecutorService = new ScheduledThreadPoolExecutor(1, new BasicThreadFactory.Builder().namingPattern("ping-tot-keyBoard-%d").daemon(Boolean.TRUE).build());
                        // 异步线程执行发送命令
                        Runnable runnable = new Runnable() {
                            @Override
                            public void run() {
                                // 发送命令
                                deviceControlService.sendSignal(boardroom, "decline", "rise", null);
                            }
                        };
                        scheduledExecutorService.submit(runnable);
                    }
                    break;
                }
                case 2: {
                    logger.info("执行《全开》命令");
                    // 循环当前iot按键板绑定的会议室编号集合发送命令
                    for (Boardroom boardroom : roomList) {
                        // 创建单个执行线程
                        ScheduledExecutorService scheduledExecutorService = new ScheduledThreadPoolExecutor(1, new BasicThreadFactory.Builder().namingPattern("ping-tot-keyBoard-%d").daemon(Boolean.TRUE).build());
                        // 异步线程执行发送命令
                        Runnable runnable = new Runnable() {
                            @Override
                            public void run() {
                                // 发送命令
                                deviceControlService.startup(boardroom.getRoomNo(), null);
                            }
                        };
                        scheduledExecutorService.submit(runnable);
                    }
                    break;
                }
                case 3: {
                    logger.info("执行《全关》命令");
                    // 循环当前iot按键板绑定的会议室编号集合发送命令
                    for (Boardroom boardroom : roomList) {
                        // 创建单个执行线程
                        ScheduledExecutorService scheduledExecutorService = new ScheduledThreadPoolExecutor(1, new BasicThreadFactory.Builder().namingPattern("ping-tot-keyBoard-%d").daemon(Boolean.TRUE).build());
                        // 异步线程执行发送命令
                        Runnable runnable = new Runnable() {
                            @Override
                            public void run() {
                                // 异常捕获
                                try {
                                    // 发送命令
                                    deviceControlService.shutdown(boardroom, new ArrayList<>());
                                } catch (IOException e) {
                                    logger.error("发送会议室为：{}关机名称时报错：", boardroom.getRoomNo(), e);
                                }
                            }
                        };
                        scheduledExecutorService.submit(runnable);
                    }
                    break;
                }
                default: {
                    logger.info("未设置执行命令！");
                    break;
                }
            }
        } catch (Exception e) {
            logger.error("处理执行操作的命令报错：", e);
        }
    }
}
