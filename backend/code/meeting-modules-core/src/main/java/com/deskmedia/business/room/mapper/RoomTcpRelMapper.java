package com.deskmedia.business.room.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomTcpRel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface RoomTcpRelMapper extends BaseMapper<RoomTcpRel> {

    /**
     * 根据配置id获取关联的会议室编号集合
     *
     * @param tcpId
     * @return java.util.List<java.lang.String>
     * @author yangaodi
     * @date 2022/5/16 14:57:31
     */
    List<Boardroom> getRoomNoListByTcpId(@Param("tcpId") String tcpId);
}
