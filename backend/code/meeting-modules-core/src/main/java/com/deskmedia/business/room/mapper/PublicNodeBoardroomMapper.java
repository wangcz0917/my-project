package com.deskmedia.business.room.mapper;


import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.room.entity.PublicNodeBoardroom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface PublicNodeBoardroomMapper extends BaseMapper<PublicNodeBoardroom> {
    List<String> getBoardRoomIdsByNodeName(@Param("nodeNames") List<String> nodeNames);

    List<PublicNodeBoardroom> findByRoomNos(@Param("roomNos")  List<String> roomNos);
}