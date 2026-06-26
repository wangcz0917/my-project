package com.deskmedia.business.room.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.room.entity.ApConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface ApConfigMapper extends BaseMapper<ApConfig> {

    /**
     * 根据routerId获取基站信息
     *
     * @param routerId
     * @return
     */
    ApConfig findApConfigInfoByRouterId(@Param("routerId") Integer routerId);

    /**
     * 删除所选基站信息
     *
     * @param param
     */
    void delAll(Map<String, Object> param);

    List<ApConfig> findApConfigByRoomId(@Param("roomId") String roomId);
}
