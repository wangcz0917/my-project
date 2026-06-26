package com.deskmedia.business.room.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomSerialPortRel;

public interface RoomSerialPortRelService extends BaseService<RoomSerialPortRel> {

    void saveRoomSPRelList(Boardroom.RelServerDTO relServerDTO);

}
