package com.deskmedia.business.room.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomSerialPortRel;
import com.deskmedia.business.room.mapper.RoomSerialPortRelMapper;
import com.deskmedia.business.room.service.RoomSerialPortRelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class RoomSerialPortRelServiceImpl extends BaseServiceImpl<RoomSerialPortRelMapper, RoomSerialPortRel> implements RoomSerialPortRelService {


    @Autowired
    private RoomSerialPortRelMapper roomSerialPortRelMapper;

    @Override
    public void saveRoomSPRelList(Boardroom.RelServerDTO relServerDTO) {
        String roomId = relServerDTO.getRoomId();
        Set<String> serialPortIds = relServerDTO.getSerialPortIds();

        //获取已有的服务关联
        List<RoomSerialPortRel> existsRoomSerialPortRelList = super.list(new LambdaQueryWrapperX<RoomSerialPortRel>().eq(RoomSerialPortRel::getRoomId, roomId));
        Set<String> existsRoomSerialPortIds = existsRoomSerialPortRelList.parallelStream().map(RoomSerialPortRel::getSerialPortId).collect(Collectors.toSet());

        //删除关联
        Set<String> needDeleteRelIds = existsRoomSerialPortRelList.parallelStream().filter(rel -> !serialPortIds.contains(rel.getSerialPortId())).map(BaseEntity::getPkid).collect(Collectors.toSet());
        super.removeByIds(needDeleteRelIds);

        //新增关联
        Set<String> needSaveRoomSerialPortId = serialPortIds.parallelStream().filter(newRoomSerialPortId -> !existsRoomSerialPortIds.contains(newRoomSerialPortId)).collect(Collectors.toSet());

        //截取串口id
        if (CollUtil.isNotEmpty(needSaveRoomSerialPortId)) {
            List<RoomSerialPortRel> roomSerialPortRelList = new ArrayList<>();
            for (String serialPorId : needSaveRoomSerialPortId) {
                RoomSerialPortRel roomSerialPortRel = new RoomSerialPortRel();
                roomSerialPortRel.setRoomId(roomId);
                roomSerialPortRel.setSerialPortId(serialPorId);
                roomSerialPortRelList.add(roomSerialPortRel);
            }
            //批量新增会议室串口设置
            super.saveBatch(roomSerialPortRelList);
        }
    }
}
