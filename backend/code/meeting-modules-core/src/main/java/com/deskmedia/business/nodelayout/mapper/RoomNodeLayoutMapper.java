package com.deskmedia.business.nodelayout.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.nodelayout.entity.RoomNodeLayout;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface RoomNodeLayoutMapper extends BaseMapper<RoomNodeLayout> {


    List<RoomNodeLayout> getListByRnlIDAndNodeID(@Param("rnlId") String rnlId, @Param("nodeId") String nodeId);

    /**
     * description 该终端人员未入座 选择人员入座
     * @author ldx
     * @param param
     * @date 2019/5/14 14:20
     * @return
     */
    RoomNodeLayout findRoomNodeLayout(Map<String, Object> param);

    List<RoomNodeLayout> findByRoomNodeIds(@Param("roomNodeIds") List<String> roomNodeIds);
}
