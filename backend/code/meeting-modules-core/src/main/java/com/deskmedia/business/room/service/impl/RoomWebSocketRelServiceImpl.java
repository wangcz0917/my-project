package com.deskmedia.business.room.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomWebSocketRel;
import com.deskmedia.business.room.entity.RoomWebSocketRel;
import com.deskmedia.business.room.mapper.RoomWebSocketRelMapper;
import com.deskmedia.business.room.service.RoomWebSocketRelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class RoomWebSocketRelServiceImpl extends BaseServiceImpl<RoomWebSocketRelMapper, RoomWebSocketRel> implements RoomWebSocketRelService {


    @Autowired
    private RoomWebSocketRelMapper roomWebSocketRelMapper;

    @Override
    public void saveRoomWebSocketRelList(Boardroom.RelServerDTO relServerDTO) {

        String roomId = relServerDTO.getRoomId();
        Set<String> webSocKetIds = relServerDTO.getWebSocKetIds();

        //获取已有的服务关联
        List<RoomWebSocketRel> existsRoomWebSocketRelList = super.list(new LambdaQueryWrapperX<RoomWebSocketRel>().eq(RoomWebSocketRel::getRoomId, roomId));
        Set<String> existsRoomWebSocketRelIds = existsRoomWebSocketRelList.parallelStream().map(RoomWebSocketRel::getWebSocketId).collect(Collectors.toSet());

        //删除关联
        Set<String> needDeleteRelIds = existsRoomWebSocketRelList.parallelStream().filter(rel -> !webSocKetIds.contains(rel.getWebSocketId())).map(BaseEntity::getPkid).collect(Collectors.toSet());
        super.removeByIds(needDeleteRelIds);

        //新增关联
        Set<String> needSaveRoomWebSocketRelId = webSocKetIds.parallelStream().filter(newRoomWebSocketRelId -> !existsRoomWebSocketRelIds.contains(newRoomWebSocketRelId)).collect(Collectors.toSet());

        //截取WEBSOCKETid
        if (CollUtil.isNotEmpty(needSaveRoomWebSocketRelId)) {
            List<RoomWebSocketRel> roomSerialPortRelList = new ArrayList<>();
            for (String serialPorId : needSaveRoomWebSocketRelId) {
                RoomWebSocketRel roomSerialPortRel = new RoomWebSocketRel();
                roomSerialPortRel.setRoomId(roomId);
                roomSerialPortRel.setWebSocketId(serialPorId);
                roomSerialPortRelList.add(roomSerialPortRel);
            }
            //批量新增会议室WEBSOCKET设置
            super.saveBatch(roomSerialPortRelList);
        }
    }
}
