package com.deskmedia.business.room.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomTcpRel;

public interface RoomTcpRelService extends BaseService<RoomTcpRel> {

    void saveRoomTcpRelList(Boardroom.RelServerDTO relServerDTO);

}
