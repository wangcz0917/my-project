package com.deskmedia.business.nodelayout.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.nodelayout.entity.RoomNodeLayout;
import com.deskmedia.enumer.RoomNodeLayoutIconEnum;

import java.util.List;

public interface RoomNodeLayoutService extends BaseService<RoomNodeLayout> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据终端ID和会议室终端关联ID查询终端布局List
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/10/16 10:53
     */
    List<RoomNodeLayout> getListByRnlIDAndNodeID(String rnlID, String nodeID);




    List<RoomNodeLayout> findByRoomNodeIds(List<String> roomNodeIds);

    /**
     * 保存会议室终端布局
     * @return void
     * @author chenjc
     * @date 17/7/2024 16:32
     */
    void saveNodeLayout(String roomNodeId, String layoutPoint, String layoutStyle, RoomNodeLayoutIconEnum.Type type);
}
