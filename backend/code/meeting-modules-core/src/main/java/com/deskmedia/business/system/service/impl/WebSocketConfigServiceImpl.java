package com.deskmedia.business.system.service.impl;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.node.mapper.NodeMapper;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.room.entity.RoomWebSocketRel;
import com.deskmedia.business.room.mapper.RoomWebSocketRelMapper;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.mapper.WebSocketConfigMapper;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.system.service.WebSocketService;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.vo.SysSocketResult;
import com.deskmedia.vo.websocket.SessionKey;
import com.deskmedia.vo.websocket.message.Command;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Slf4j
@Service
public class WebSocketConfigServiceImpl extends BaseServiceImpl<WebSocketConfigMapper, WebSocketConfig> implements WebSocketConfigService {


    @Autowired
    private WebSocketConfigMapper webSocketConfigMapper;

    @Autowired
    private RoomWebSocketRelMapper roomWebSocketRelMapper;
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private NodeMapper nodeMapper;

    @Override
    public void delAll(ArrayList<WebSocketConfig> webSocketConfig) {
        if (CollectionUtils.isEmpty(webSocketConfig)) {
            return;
        }
        for (WebSocketConfig findWebSocketConfig : webSocketConfig) {
//            RoomWebSocketRel roomWebSocketRel = new RoomWebSocketRel();
//            roomWebSocketRel.setWebSocketId(findWebSocketConfig.getPkid());
            roomWebSocketRelMapper.delete(new LambdaQueryWrapperX<RoomWebSocketRel>()
                    .eq(RoomWebSocketRel::getWebSocketId, findWebSocketConfig.getPkid()));
        }
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("list", webSocketConfig);
        webSocketConfigMapper.delAll(param);
    }

    @Override
    public IPage<WebSocketConfig> queryFuzzyPageListByWhere(JSONObject params, int pageNo, int pageSize) {
        IPage<WebSocketConfig> page = new Page<>(pageNo, pageSize);
        return webSocketConfigMapper.selectFuzzyName(page, params);
    }

    @Override
    public WebSocketConfig findRoomWebSocketConfig(String roomId) {

        //如果会议室id为空 则赋值一个不存在的会议室id表示获取默认websocket配置
        if (!BaseEntity.validPrimaryKey(roomId)) {
            roomId = BaseEntity.PRIMARY_KEY_INVALID_VALUE;
        }

        return webSocketConfigMapper.findRoomWebSocketConfig(roomId);
    }

    @Override
    public Integer modifyWebSocketDefaultValue() {
        return webSocketConfigMapper.modifyWebSocketDefaultValue();
    }

    @Override
    public WebSocketConfig findRoomWebSocketConfigByMeetingId(String meetingId) {
        WebSocketConfig webSocketConfig = null;
        if (null != meetingId) {
            webSocketConfig = webSocketConfigMapper.findWebSocketConfigByMeetingId(meetingId);

        }
        if (webSocketConfig == null) {
            webSocketConfig = webSocketConfigMapper.findRoomWebSocketConfig(null);
        }
        return webSocketConfig;
    }

    @Override
    public void refreshScreenByTopicUsers(String[] topicUserIds, String meetingId) {
        String socketDownloadCommand = SocketSend.composeSendInfo("refreshScreen", "", null, meetingId, topicUserIds, null);
        //获取websocket配置
        WebSocketConfig defaultWebSocketConfig = findRoomWebSocketConfigByMeetingId(meetingId);
        if (defaultWebSocketConfig != null) {
            try {
                // 请求的websocket地址
                String address = defaultWebSocketConfig.getAddress();
                // 判断是否开启了内部ip地址配置
                if (ConstKit.DEFAULT_TYPE_ONE == defaultWebSocketConfig.getIsOpenInternalAddress()) {
                    // 是开启则获取内部的websocketIP地址
                    address = defaultWebSocketConfig.getInternalAddress();
                }
                // 发送命令
                SocketSend.sendSimple(address, socketDownloadCommand);
            } catch (Exception e) {
                log.info("无法连接到WebSocket");
            }
        } else {
            log.info("未找到WebSocket服务");
        }
    }


    @Override
    public WebSocketConfig findRoomWebSocketConfigByRoomNo(String roomNo) {
        WebSocketConfig webSocketConfig = webSocketConfigMapper.findWebSocketConfigByRoomNo(roomNo);
        if (webSocketConfig == null) {
            webSocketConfig = webSocketConfigMapper.findRoomWebSocketConfig(null);
        }
        return webSocketConfig;
    }


    @Override
    public void sendMsg(String sendMessageUrl, String nodeId, SysSocketResult text) {
        Command.CommandData.Data data = new Command.CommandData.Data();
        data.setDataMarking(text.getType().getDataMarking());
        data.setDataContent(JSON.toJSONString(text.getData()));
        Command.CommandData.Target.Limit limit = new Command.CommandData.Target.Limit();
        if (nodeId == null) {
            limit.setClientTypes(Collections.singletonList(SessionKey.ClientType.HG_DEVICE));
        }
        limit.setRoomNodeIds(nodeId == null ? Collections.emptyList() : Collections.singletonList(nodeId));
        limit.setType(Command.CommandData.Target.Limit.Type.Allow);
        Command command = Command.getCommand(data, limit);
        String param = JSON.toJSONString(command);
        try {
            String res = HttpUtil.post(sendMessageUrl, param);
            log.debug("WebSocket发送返回：{}", res);
        } catch (Exception e) {
            log.error("WebSocket发送异常", e);
        }
    }


    @Override
    public void initDefaultWebSocketConfigData() {

        long count = super.count(new LambdaQueryWrapperX<WebSocketConfig>().eq(WebSocketConfig::getIsDefault, 1));
        //已存在默认websocket配置
        if (count != 0) {
            return;
        }

        WebSocketConfig defaultWebSocketConfig = new WebSocketConfig();
        defaultWebSocketConfig.setIsDefault(1);
        defaultWebSocketConfig.setWebsocketName("默认websocket");
        defaultWebSocketConfig.setAddress("ws://192.168.88.3:8070/socket/init");
        defaultWebSocketConfig.setIsDefault(1);
        defaultWebSocketConfig.setIsEnable(1);
        defaultWebSocketConfig.setIsOpenInternalAddress(0);

        super.save(defaultWebSocketConfig);
    }
}
