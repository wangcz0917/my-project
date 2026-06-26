package com.deskmedia.business.room.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.room.entity.RoomUserRel;
import com.deskmedia.business.room.mapper.RoomUserRelMapper;
import groovy.util.logging.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Slf4j
@Service
public class RoomUserRelServiceImpl extends BaseServiceImpl<RoomUserRelMapper, RoomUserRel> implements RoomUserRelService {

    @Autowired
    private RoomUserRelMapper roomUserRelMapper;

    @Override
    public List<RoomUserRel> findByRoomNos(List<String> roomNos) {
        if (CollUtil.isEmpty(roomNos)) {
            return new ArrayList<>();
        }
        return roomUserRelMapper.findByRoomNos(roomNos);
    }
}
