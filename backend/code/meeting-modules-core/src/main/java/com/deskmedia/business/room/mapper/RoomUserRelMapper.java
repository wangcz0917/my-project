package com.deskmedia.business.room.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.room.entity.RoomUserRel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface RoomUserRelMapper extends BaseMapper<RoomUserRel> {

    List<RoomUserRel> findByRoomNos(@Param("roomNos") List<String> roomNos);

}
