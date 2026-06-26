package com.deskmedia.business.nodelayout.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.nodelayout.entity.RoomNodeLayout;
import com.deskmedia.business.nodelayout.mapper.RoomNodeLayoutMapper;
import com.deskmedia.business.nodelayout.service.RoomNodeLayoutService;
import com.deskmedia.enumer.RoomNodeLayoutIconEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Service
public class RoomNodeLayoutServiceImpl extends BaseServiceImpl<RoomNodeLayoutMapper, RoomNodeLayout> implements RoomNodeLayoutService {


    @Autowired
    private RoomNodeLayoutMapper roomNodeLayoutMapper;

    @Override
    public List<RoomNodeLayout> getListByRnlIDAndNodeID(String rnlID, String nodeID) {
        return roomNodeLayoutMapper.getListByRnlIDAndNodeID(rnlID, nodeID);
    }


    @Override
    public List<RoomNodeLayout> findByRoomNodeIds(List<String> roomNodeIds) {
        if (CollUtil.isEmpty(roomNodeIds)) {
            return new ArrayList<>();
        }
        return roomNodeLayoutMapper.findByRoomNodeIds(roomNodeIds);
    }


    public void saveNodeLayout(String roomNodeId, String layoutPoint, String layoutStyle, RoomNodeLayoutIconEnum.Type type) {

        //保存会议室终端布局信息-终端布局
        if (RoomNodeLayoutIconEnum.Type.device.equals(type)) {
//            List<RoomNodeLayout> roomNodeLayoutList = super.findByFieldValues(RoomNodeLayout.Fields.roomNodeId, Collections.singletonList(roomNodeId));
            List<RoomNodeLayout> roomNodeLayoutList = super.list(new LambdaQueryWrapperX<RoomNodeLayout>()
                    .eq(RoomNodeLayout::getRoomNodeId, roomNodeId));
            RoomNodeLayout nodeLayoutEn = roomNodeLayoutList.stream().filter(e -> RoomNodeLayoutIconEnum.Type.device.name().equals(e.getLayoutType())).findFirst().orElseGet(RoomNodeLayout::new);
            nodeLayoutEn.setRoomNodeId(roomNodeId);
            nodeLayoutEn.setLayoutPoint(StrUtil.isNotBlank(layoutPoint) ? layoutPoint : nodeLayoutEn.getLayoutPoint());
            nodeLayoutEn.setLayoutStyle(layoutStyle);
            nodeLayoutEn.setLayoutType(RoomNodeLayoutIconEnum.Type.device.name());
            this.saveOrUpdate(nodeLayoutEn);

        }

        //保存会议室终端布局信息-终端座位布局
        if (RoomNodeLayoutIconEnum.Type.chair.equals(type)) {
//            List<RoomNodeLayout> roomNodeLayoutList = super.findByFieldValues(RoomNodeLayout.Fields.roomNodeId, Collections.singletonList(roomNodeId));
            List<RoomNodeLayout> roomNodeLayoutList = super.list(new LambdaQueryWrapperX<RoomNodeLayout>()
                    .eq(RoomNodeLayout::getRoomNodeId, roomNodeId));
            RoomNodeLayout positionLayoutEn = roomNodeLayoutList.stream().filter(e -> RoomNodeLayoutIconEnum.Type.chair.name().equals(e.getLayoutType())).findFirst().orElseGet(RoomNodeLayout::new);
            positionLayoutEn.setRoomNodeId(roomNodeId);
            positionLayoutEn.setLayoutPoint(StrUtil.isNotBlank(layoutPoint) ? layoutPoint : positionLayoutEn.getLayoutPoint());
            positionLayoutEn.setLayoutStyle(layoutStyle);
            positionLayoutEn.setLayoutType(RoomNodeLayoutIconEnum.Type.chair.name());
            this.saveOrUpdate(positionLayoutEn);
        }


    }
}
