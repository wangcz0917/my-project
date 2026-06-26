package com.deskmedia.business.room.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomApRel;

public interface RoomApRelService extends BaseService<RoomApRel> {

    /**
     * 保存会议室基站配置
     * @param params
     * @param roomId
     */
    void saveRoomApRelList(Boardroom.RelServerDTO relServerDTO);
}
