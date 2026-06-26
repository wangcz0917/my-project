package com.deskmedia.business.room.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomTcpRel;
import com.deskmedia.business.room.mapper.RoomTcpRelMapper;
import com.deskmedia.business.room.service.RoomTcpRelService;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.business.system.mapper.TcpConfigMapper;
import com.deskmedia.enumer.ConfigUse;
import com.deskmedia.iotKeyBoard.InitializeIotKeyBoard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


@Service
public class RoomTcpRelServiceImpl extends BaseServiceImpl<RoomTcpRelMapper, RoomTcpRel> implements RoomTcpRelService {


    @Autowired
    private TcpConfigMapper tcpConfigMapper;
    @Autowired
    private InitializeIotKeyBoard initializeIotKeyBoard;

    @Override
    public void saveRoomTcpRelList(Boardroom.RelServerDTO relServerDTO) {

        String roomId = relServerDTO.getRoomId();
        Set<String> tcpIds = relServerDTO.getTcpIds();

        //获取已有的服务关联
        List<RoomTcpRel> existsRoomTcpRelList = super.list(new LambdaQueryWrapperX<RoomTcpRel>().eq(RoomTcpRel::getRoomId, roomId));
        Set<String> existsRoomTcpRelIds = existsRoomTcpRelList.parallelStream().map(RoomTcpRel::getTcpId).collect(Collectors.toSet());

        //删除关联
        Set<String> needDeleteRelIds = existsRoomTcpRelList.parallelStream().filter(rel -> !tcpIds.contains(rel.getTcpId())).map(BaseEntity::getPkid).collect(Collectors.toSet());
        super.removeByIds(needDeleteRelIds);

        //新增关联
        Set<String> needSaveRoomTcpRelId = tcpIds.parallelStream().filter(newRoomTcpRelId -> !existsRoomTcpRelIds.contains(newRoomTcpRelId)).collect(Collectors.toSet());

        //截取TCPid
        if (CollUtil.isNotEmpty(needSaveRoomTcpRelId)) {
            List<RoomTcpRel> roomSerialPortRelList = new ArrayList<>();
            for (String serialPorId : needSaveRoomTcpRelId) {
                RoomTcpRel roomSerialPortRel = new RoomTcpRel();
                roomSerialPortRel.setRoomId(roomId);
                roomSerialPortRel.setTcpId(serialPorId);
                roomSerialPortRelList.add(roomSerialPortRel);
            }
            //批量新增会议室TCP设置
            super.saveBatch(roomSerialPortRelList);
        }

        // 根据会议室新增或则修改的配置TCPId查询关联的iot按键板的集合数据
        List<TcpConfig> tcpConfigList = tcpConfigMapper.findRelationRoomTcpConfigByTcpIdList(new ArrayList<>(tcpIds), ConfigUse.iotKeyboard.getValue());
        // 循环iot按键板配置信息重新监听数据
        for (TcpConfig tcpConfig : tcpConfigList) {
            // 先中断之前的线程
            initializeIotKeyBoard.interruptThread(ConstKit.IOT_KEY_BOARD.concat(tcpConfig.getPkid()));
            // 执行单个iot按键板线程
            initializeIotKeyBoard.executionThread(tcpConfig);
        }

    }
}
