package cn.hzdeskmedia.redis;

import cn.hzdeskmedia.config.websocket.WebSocketEndpoint;
import cn.hzdeskmedia.vo.websocket.message.Command;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;

import java.util.HashMap;

/**
 * 订阅的消息处理
 *
 * @author hjh
 */
@Slf4j
public class RedisSubscribe {

    public void receiveMessage(String message) {
        // 获取接收到的通道信息，进行转换数据
        HashMap<String, String> hashMap = JSONObject.parseObject(message, HashMap.class);
        // 先获取发送的消息类型
        Integer type = Integer.valueOf(hashMap.get(RedisConstant.TYPE));
        log.info("收到订阅的消息：" + message);
        // 分拣消息类型
        switch (type) {
            // 频道消息的类型为命令
            case 1: {
                // 获取到发送的内容信息
                String payload = hashMap.get(RedisConstant.MESSAGE);
                // 发送的信息放到发送消息对象中
                TextMessage textMessage = new TextMessage(payload);
                // 发送的内容信息转成对象数据
                Command command = JSON.parseObject(payload, Command.class);
                // 发送的命令是否存储
                Boolean isSave = Boolean.valueOf(hashMap.get(RedisConstant.IS_SAVE));
                // 执行当前服务器自己发送消息逻辑
                new WebSocketEndpoint().oneselfSendMessageToUsers(textMessage, command, isSave);
                break;
            }
            // 频道消息的类型为移除
            case 2: {
                // 获取移除数据的数据
                String mac = hashMap.get(RedisConstant.REMOVED_DATA);
                // 移除数据
                new WebSocketEndpoint().removeHaveConnectData(mac);
                break;
            }
            default: {
                break;
            }
        }
    }

}
