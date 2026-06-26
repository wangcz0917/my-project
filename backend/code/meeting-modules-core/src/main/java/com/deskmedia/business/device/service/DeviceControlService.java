package com.deskmedia.business.device.service;

import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomNodeRel;

import java.io.IOException;
import java.util.List;

/**
 * Created on 2020/10/16.
 *
 * @author 叶振东
 */
public interface DeviceControlService {
    
    /**
     * 升降停控制
     * @param boardroom
     * @param action
     * @param deviceType
     * @param nodeIds
     * @return void
     * @author yezhendong
     * @date 2020/10/16
     */
    void sendSignal(Boardroom boardroom, String action, String deviceType, List<String> nodeIds);

    /**
     * 开机
     * @param roomNo
     * @param nodeIds
     * @return void
     * @author yezhendong
     * @date 2020/10/16
     */
    void startup(String roomNo, List<String> nodeIds);

    /**
     * 关机
     * @param boardroom
     * @param nodeIds
     * @return void
     * @author yezhendong
     * @date 2020/10/16
     */
    void shutdown(Boardroom boardroom, List<String> nodeIds) throws IOException;


    void shutdown(List<Node> nodeList) throws IOException;

    /**
     * 设备开关控制
     *
     * @param roomNodeRelList 会议室终端集合
     * @param isEnable        是否开关设备
     * @return void
     * @author yangaodi
     * @date 2022/1/14 9:48:29
     */
    void deviceSwitchControl(List<RoomNodeRel> roomNodeRelList, boolean isEnable);
}
