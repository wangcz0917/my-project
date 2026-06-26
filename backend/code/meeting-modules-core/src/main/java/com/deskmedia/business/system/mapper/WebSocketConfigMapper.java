package com.deskmedia.business.system.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.system.entity.WebSocketConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface WebSocketConfigMapper extends BaseMapper<WebSocketConfig> {

    /**
     * Description: 批量删除WebSocket
     *
     * @Author Lidx -> 2018/12/6 18:14
     * @Return webSocketConfig
     */
    void delAll(Map<String, Object> param);

    /**
     * Description: 分页模糊查询<WebSocket
     *
     * @Author Lidx -> 2018/12/6 18:14
     * @Return boardroom
     */
    IPage<WebSocketConfig> selectFuzzyName(IPage<WebSocketConfig> page, JSONObject boardroom);

    /**
     * 根据会议室编号获取会议室选定的websocket配置 如果没有则获取默认的配置
     *
     * @param roomId
     * @return com.deskmedia.core.system.entity.WebSocketConfig
     * @Author chenjiacheng
     */
    WebSocketConfig findRoomWebSocketConfig(@Param("roomId") String roomId);

    /**
     * Description: 修改WebSocket默认值WebSocketConfig
     *
     * @return
     * @Author YangAoDi -> 2019/2/26 11:20
     */
    Integer modifyWebSocketDefaultValue();

    /**
     * 获取该会议所在会议室其中一个websocket配置
     *
     * @param meetingId
     * @return com.deskmedia.core.system.entity.WebSocketConfig
     * @Author chenjiacheng
     */
    WebSocketConfig findWebSocketConfigByMeetingId(@Param("meetingId") String meetingId);

    /**
     * 获取该会议所在会议室其中一个websocket配置
     *
     * @param roomNo
     * @return com.deskmedia.core.system.entity.WebSocketConfig
     */
    WebSocketConfig findWebSocketConfigByRoomNo(@Param("roomNo") String roomNo);
}
