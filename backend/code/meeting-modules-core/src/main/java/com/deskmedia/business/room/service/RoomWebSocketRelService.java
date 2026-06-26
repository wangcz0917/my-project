package com.deskmedia.business.room.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomWebSocketRel;

public interface RoomWebSocketRelService extends BaseService<RoomWebSocketRel> {

    void saveRoomWebSocketRelList(Boardroom.RelServerDTO relServerDTO);

}
