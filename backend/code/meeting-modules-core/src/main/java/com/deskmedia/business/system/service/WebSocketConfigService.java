package com.deskmedia.business.system.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.vo.SysSocketResult;


import java.util.ArrayList;

public interface WebSocketConfigService extends BaseService<WebSocketConfig> {

    /**
     * Description: 批量删除WebSocket
     * @Author Lidx -> 2018/12/6 18:12
     * @Return webSocketConfig
     */
    void delAll(ArrayList<WebSocketConfig> webSocketConfig);

    /**
     * Description: 分页模糊查询<WebSocket
     * @Author Lidx -> 2018/12/6 18:12
     * @Return params
     * @Return pageNo
     * @Return pageSize
     */
    IPage<WebSocketConfig> queryFuzzyPageListByWhere(JSONObject params, int pageNo, int pageSize);

    /**
     * 根据会议室编号获取会议室选定的websocket配置 如果没有则获取默认的配置
     * @Author chenjiacheng
     * @param roomId
     * @return com.deskmedia.core.system.entity.WebSocketConfig
     */
    WebSocketConfig findRoomWebSocketConfig(String roomId);

    /**
     * Description: 修改WebSocket默认值WebSocketConfig
     * @Author YangAoDi -> 2019/2/26 11:20
     * @return
     */
    Integer modifyWebSocketDefaultValue();

    /**
     * 获取会议室下一个ws配置，如果没有取默认
     * @param meetingId
     * @return com.deskmedia.core.system.entity.WebSocketConfig
     * @author yezhendong
     * @date 2019/7/29
     */
    WebSocketConfig findRoomWebSocketConfigByMeetingId(String meetingId);

    /**
     * 发送刷新前屏命令
     * @param topicUserIds
     * @param meetingId
     * @return void
     * @author yezhendong
     * @date 2019/12/23
     */
    void refreshScreenByTopicUsers(String[] topicUserIds, String meetingId);

    /**
     * 获取会议室下一个ws配置，如果没有取默认
     * @param roomNo
     * @return com.deskmedia.core.system.entity.WebSocketConfig
     */
    WebSocketConfig findRoomWebSocketConfigByRoomNo(String roomNo);

    void sendMsg(String sendMessageUrl, String nodeId, SysSocketResult text);

    /**
     * 初始化默认websocket信息
     * @param
     * @return com.deskmedia.business.system.entity.WebSocketConfig
     * @author chenjc
     * @date 2024-10-08 15:11
     */
    void initDefaultWebSocketConfigData();
}
