package com.deskmedia.business.room.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.room.entity.PublicNodeBoardroom;
import com.deskmedia.business.room.mapper.PublicNodeBoardroomMapper;
import com.deskmedia.business.room.service.PublicNodeBoardroomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName PublicNodeServiceImpl
 * @description:
 * @author:huangjh
 * @date:2019/4/13 16:57
 */
@Service
public class PublicNodeBoardroomServiceImpl extends BaseServiceImpl<PublicNodeBoardroomMapper, PublicNodeBoardroom> implements PublicNodeBoardroomService {


    @Autowired
    private PublicNodeBoardroomMapper publicNodeBoardroomMapper;

    @Override
    public List<PublicNodeBoardroom> findByRoomNos(List<String> roomNos) {
        if(CollUtil.isEmpty(roomNos)){
            return new ArrayList<>();
        }
        return publicNodeBoardroomMapper.findByRoomNos(roomNos);
    }
}
