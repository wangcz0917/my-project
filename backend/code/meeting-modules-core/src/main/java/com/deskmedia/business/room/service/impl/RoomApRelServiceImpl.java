package com.deskmedia.business.room.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomApRel;
import com.deskmedia.business.room.entity.RoomApRel;
import com.deskmedia.business.room.mapper.RoomApRelMapper;
import com.deskmedia.business.room.service.RoomApRelService;
import groovy.util.logging.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RoomApRelServiceImpl extends BaseServiceImpl<RoomApRelMapper, RoomApRel> implements RoomApRelService {

    @Autowired
    private RoomApRelMapper roomApRelMapper;

    @Override
    public void saveRoomApRelList(Boardroom.RelServerDTO relServerDTO) {
        String roomId = relServerDTO.getRoomId();
        Set<String> tableApIds = relServerDTO.getTableApIds();

        //获取已有的服务关联
        List<RoomApRel> existsRoomApRelList = super.list(new LambdaQueryWrapperX<RoomApRel>()
                .eq(RoomApRel::getRoomId, roomId));
        Set<String> existsRoomApRelIds = existsRoomApRelList.parallelStream().map(RoomApRel::getApId).collect(Collectors.toSet());

        //删除关联
        Set<String> needDeleteRelIds = existsRoomApRelList.parallelStream().filter(rel -> !tableApIds.contains(rel.getApId())).map(BaseEntity::getPkid).collect(Collectors.toSet());
        super.removeByIds(needDeleteRelIds);

        //新增关联
        Set<String> needSaveRoomApRelId = tableApIds.parallelStream().filter(newRoomApRelId -> !existsRoomApRelIds.contains(newRoomApRelId)).collect(Collectors.toSet());

        //截取APid
        if(CollUtil.isNotEmpty(needSaveRoomApRelId)) {
            List<RoomApRel> roomSerialPortRelList = new ArrayList<>();
            for (String serialPorId : needSaveRoomApRelId) {
                RoomApRel roomSerialPortRel = new RoomApRel();
                roomSerialPortRel.setRoomId(roomId);
                roomSerialPortRel.setApId(serialPorId);
                roomSerialPortRelList.add(roomSerialPortRel);
            }
            //批量新增会议室AP设置
            super.saveBatch(roomSerialPortRelList);
        }
    }
}
