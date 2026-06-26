package com.deskmedia.business.system.service;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.mapper.NodeMapper;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.enumer.ClientType;
import com.deskmedia.enumer.MeetingOperationWarEnum;
import com.deskmedia.enumer.ReturnSocketTypeEnum;
import com.deskmedia.enumer.other.ReturnEnum;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.vo.SysSocketResult;
import com.deskmedia.vo.websocket.SessionKey;
import com.deskmedia.vo.websocket.message.Command;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @author: zhangs
 * @date: 2019/4/17 14:39
 */
@Component
@Slf4j
public class WebSocketService {

    @Autowired
    private NodeMapper roomNodeMapper;
    @Autowired
    private NodeService nodeService;

    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private WebSocketService webSocketService;




    /**
     * 发送全部对象
     * @param text
     * @return
     * @author: zhangs
     * @date: 2019/10/29 17:42
     **/
    public void sendAllMsg(SysSocketResult text) {
        sendMsg(null, text);
    }

    /**
     * 根据会议室编号找到相关设备,通知客户端
     * @param roomNodes  会议室列表
     * @param result  返回值
     */
    public void handleMeetingNotifyClient(List<Node> roomNodes, SysSocketResult result){
        roomNodes.forEach(roomNode ->
            sendMsg(roomNode.getPkid(),result)
        );
    }

    @Async
    public void sendMsg(String nodeId, SysSocketResult text){

        WebSocketConfig roomWebSocketConfig = webSocketConfigService.findRoomWebSocketConfig(null);
        // 请求的websocket地址
        String address = roomWebSocketConfig.getAddress();
        // 判断是否开启了内部ip地址配置
        if (ConstKit.DEFAULT_TYPE_ONE == roomWebSocketConfig.getIsOpenInternalAddress()) {
            // 是开启则获取内部的websocketIP地址
            address = roomWebSocketConfig.getInternalAddress();
        }
        // 发送命令
        String sendMessageUrl = address;
        /*Command.CommandData.Data data=new Command.CommandData.Data();
        data.setDataMarking("nodeAuth");
        data.setDataContent(JSON.toJSONString(text.getData()));
        Command.CommandData.Target.Limit limit=new Command.CommandData.Target.Limit();
        if(nodeId==null){
            limit.setClientTypes(Arrays.asList(SessionKey.ClientType.HG_DEVICE));
        }
        limit.setRoomNodeIds(nodeId==null?Collections.emptyList():Arrays.asList(nodeId.longValue()));
        limit.setType(Command.CommandData.Target.Limit.Type.Allow);
        Command command = Command.getCommand(data, limit);
        String param=JSON.toJSONString(command);*/
        try {
            String res =SocketSend.composeSendInfo(text.getType().getDataMarking(),JSON.toJSONString(text),null,null,null,new Integer[]{ClientType.PAD.getValue(), ClientType.DOORPLATE.getValue(), ClientType.HG_DEVICE.getValue()});
            SocketSend.sendSimple(sendMessageUrl,res);

            //String res = HttpUtil.post(sendMessageUrl, param);
            log.debug("WebSocket发送返回：{}","");
        }catch (Exception e){
            log.error("WebSocket发送异常",e );
        }
    }

    @Async
    public void sendAdminMsg(String roomNodeId, SysSocketResult text){
        WebSocketConfig roomWebSocketConfig = webSocketConfigService.findRoomWebSocketConfig(null);
        // 请求的websocket地址
        String address = roomWebSocketConfig.getAddress();
        // 判断是否开启了内部ip地址配置
        if (ConstKit.DEFAULT_TYPE_ONE == roomWebSocketConfig.getIsOpenInternalAddress()) {
            // 是开启则获取内部的websocketIP地址
            address = roomWebSocketConfig.getInternalAddress();
        }
        // 发送命令
        String sendMessageUrl = address;
        Command.CommandData.Data data=new Command.CommandData.Data();
        data.setDataMarking(text.getType().getDataMarking());
        data.setDataContent(JSON.toJSONString(text.getData()));
        Command.CommandData.Target.Limit limit=new Command.CommandData.Target.Limit();
        limit.setClientTypes(Arrays.asList(SessionKey.ClientType.SYSTEM));
        limit.setRoomNodeIds(BaseEntity.invalidPrimaryKey(roomNodeId) ? Collections.emptyList(): Collections.singletonList(roomNodeId));
        limit.setType(Command.CommandData.Target.Limit.Type.Allow);
        Command command = Command.getCommand(data, limit);
        String param=JSON.toJSONString(command);
        String res = HttpUtil.post(sendMessageUrl, param);
        log.debug("WebSocket发送返回：{}",res );
    }

    public void sendWebscoketClient(MeetingOperationWarEnum operationWay, String roomNo, ReturnSocketTypeEnum websocketType) {
        List<Node> roomNodes = nodeService.selectByRoomBoardroomId(roomNo);
        webSocketService.handleMeetingNotifyClient(roomNodes, new SysSocketResult(ReturnEnum.SUCCESS.getCode(), websocketType, operationWay.getCode()));
    }
}
