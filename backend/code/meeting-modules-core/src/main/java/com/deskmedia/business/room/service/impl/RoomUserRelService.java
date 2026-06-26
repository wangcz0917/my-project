package com.deskmedia.business.room.service.impl;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.room.entity.RoomUserRel;

import java.util.List;

public interface RoomUserRelService extends BaseService<RoomUserRel> {

    List<RoomUserRel> findByRoomNos(List<String> roomNos);

}
