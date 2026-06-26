package com.deskmedia.iotKeyBoard;

import cn.hutool.core.collection.CollectionUtil;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.enumer.ConfigUse;
import com.deskmedia.business.room.mapper.RoomTcpRelMapper;
import com.deskmedia.business.system.mapper.TcpConfigMapper;
import com.deskmedia.business.device.service.DeviceControlService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Created on 2022/5/16.
 * 初始化iot按键板
 *
 * @author 杨敖迪
 */
@Slf4j
@Component
public class InitializeIotKeyBoard {
    /**
     * 日志记录
     */
    private final static Logger logger = LoggerFactory.getLogger(InitializeIotKeyBoard.class);

    @Autowired
    private TcpConfigMapper tcpConfigMapper;
    @Autowired
    private RoomTcpRelMapper roomTcpRelMapper;
    @Autowired
    private DeviceControlService deviceControlService;


    /**
     * 初始化方法
     *
     * @return void
     * @author yangaodi
     * @date 2022/5/16 9:52:50
     */
    public void init() {
        // 创建查询TCP对iot按键板配置范例对象
//        Example example = new Example(TcpConfig.class);
//        // 设置查询条件,类型为iot按键板的
//        example.and().andEqualTo("uses", ConfigUse.iotKeyboard.getValue())
//                // 并且是开启的状态下
//                .andEqualTo("isEnable", ConstKit.DEFAULT_INTEGER_TYPE_ONE);
        // 查询iot按键板配置信息集合数据
        List<TcpConfig> tcpConfigs = tcpConfigMapper.selectList(new LambdaQueryWrapperX<TcpConfig>()
                .eq(TcpConfig::getUses, ConfigUse.iotKeyboard.getValue())
                .eq(TcpConfig::getIsEnable, ConstKit.DEFAULT_INTEGER_TYPE_ONE));
        // 循环进行监听
        for (TcpConfig tcpConfig : tcpConfigs) {
            // 执行单个iot按键板线程
            this.executionThread(tcpConfig);
        }
    }

    /**
     * 执行单个iot按键板线程
     *
     * @param tcpConfig iot按键板配置对象
     * @return void
     * @author yangaodi
     * @date 2022/5/16 10:05:05
     */
    public void executionThread(TcpConfig tcpConfig) {
        // 查询iot按键板配置与会议室对应的会议室编号数据集合
        List<Boardroom> roomList = roomTcpRelMapper.getRoomNoListByTcpId(tcpConfig.getPkid());
        // 判断配置是否未绑定会议室
        if (CollectionUtil.isEmpty(roomList)) {
            logger.error("{}:{}》》》配置未绑定会议室不执行监听", tcpConfig.getIp(), tcpConfig.getPort());
        } else {
            // 创建执行iot按键板监听对象
            ExecuteIotKeyBoardMonitor executeIotKeyBoardMonitor = new ExecuteIotKeyBoardMonitor(tcpConfig, roomList, deviceControlService);
            // 开始监听执行
            executeIotKeyBoardMonitor.start();
        }
    }

    /**
     * 中断指定的iot按键板的线程
     *
     * @param threadName
     * @return void
     * @author yangaodi
     * @date 2022/5/16 9:56:27
     */
    public void interruptThread(String threadName) {
        // 获取当前线程中的线程组
        ThreadGroup currentGroup = Thread.currentThread().getThreadGroup();
        // 获取线程活跃数量
        int noThreads = currentGroup.activeCount();
        // 创建线程数组对象
        Thread[] lstThreads = new Thread[noThreads];
        // 枚举列出
        currentGroup.enumerate(lstThreads);
        // 循环线程组
        for (int i = 0; i < noThreads; i++) {
            // 线程的名称
            String name = lstThreads[i].getName();
            // 判断是否是关闭的线程名称
            if (threadName.equals(name)) {
                // 中断指定的线程
                lstThreads[i].interrupt();
                try {
                    lstThreads[i].join();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                lstThreads[i].stop();
                // 跳出循环
                break;
            }
        }
    }

}
