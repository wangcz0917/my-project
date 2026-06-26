package com.deskmedia.handle;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.other.entity.TimingTask;
import com.deskmedia.business.room.mapper.RoomNodeRelMapper;
import com.deskmedia.business.other.mapper.TimingNodeMapper;
import com.deskmedia.business.device.service.DeviceControlService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * 设备操作job
 * @author: zhangs
 * @date: 2019/11/27 09:19
 */
@Slf4j
@Component
public class NodeOperationHandler {


    @Autowired
    private TimingNodeMapper timingNodeMapper;
    @Autowired
    private RoomNodeRelMapper roomNodeRelMapper;
    @Autowired
    private DeviceControlService deviceControlService;

    /**
     * 设备开机脚本
     * @param
     * @return
     * @author: zhangs
     * @date: 2019/11/27 9:21
     **/
    public void nodeStartHandler(String s) {
        // 获取定时任务对象数据
        TimingTask timingTask = JSON.parseObject(s, TimingTask.class);
        // 判断对象数据不为空
        if (ObjectUtil.isNotNull(timingTask)) {
            // 根据定时任务id查询会议室终端集合
            List<RoomNodeRel> roomNodeRelList = timingNodeMapper.selectRoomNodeRelByTaskId(timingTask.getPkid());
            // 判断集合数据不为空
            if (CollectionUtil.isNotEmpty(roomNodeRelList)) {
                // 执行对应的的设备发送开启命令
                deviceControlService.deviceSwitchControl(roomNodeRelList, Boolean.TRUE);
            }
        }
    }

    /**
     * 设备关机脚本
     * @param
     * @return
     * @author: zhangs
     * @date: 2019/11/27 9:21
     **/
    public void nodeShutdownHandler(String s) throws IOException {
        // 获取定时任务对象数据
        TimingTask timingTask = JSON.parseObject(s, TimingTask.class);
        // 判断对象数据不为空
        if (ObjectUtil.isNotNull(timingTask)) {
            // 根据定时任务id查询会议室终端集合
            List<RoomNodeRel> roomNodeRelList = timingNodeMapper.selectRoomNodeRelByTaskId(timingTask.getPkid());
            // 判断集合数据不为空
            if (CollectionUtil.isNotEmpty(roomNodeRelList)) {
                // 执行对应的的设备发送关闭命令
                deviceControlService.deviceSwitchControl(roomNodeRelList, Boolean.FALSE);
            }
        }
    }

}
