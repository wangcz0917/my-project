package cn.hzdeskmedia.queue;

import cn.hzdeskmedia.config.websocket.WebSocketEndpoint;
import cn.hzdeskmedia.redis.MessageTypeEnum;
import cn.hzdeskmedia.redis.RedisConstant;
import cn.hzdeskmedia.util.RedisUtils;
import cn.hzdeskmedia.vo.websocket.SessionKey;
import cn.hzdeskmedia.vo.websocket.message.Command;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.WebSocketSession;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;

import static cn.hzdeskmedia.constant.WebSocketConst.SESSION_KEY;

/**
 * Created on 2022/3/4.
 * websocket接入连接队列任务执行类
 *
 * @author 杨敖迪
 */
@Slf4j
public class ConnectTaskExecution implements Runnable {
    /**
     * 日志记录器的工厂
     */
    private final static Logger logger = LoggerFactory.getLogger(ConnectTaskExecution.class);

    /**
     * 接入连接的队列数据
     */
    private LinkedBlockingDeque<ConcurrentHashMap<String, Object>> connectQueue;

    /**
     * 分类区域数据中所有的连接数据对应在那个区域下的集合
     */
    private Map<String, ConcurrentHashMap<SessionKey, Object>> sessionKeyAreaHashMap;

    /**
     * 处理任务时接入连接的当前对象
     */
    private WebSocketEndpoint webSocketEndpoint;

    /**
     * 是否开启集群Redis服务器配置
     */
    private Boolean aggregateRedisIsOpen;

    private RedisUtils redisUtils;


    public ConnectTaskExecution(LinkedBlockingDeque<ConcurrentHashMap<String, Object>> connectQueue, Map<String, ConcurrentHashMap<SessionKey, Object>> sessionKeyAreaHashMap,
                                WebSocketEndpoint webSocketEndpoint, Boolean aggregateRedisIsOpen, RedisUtils redisUtils) {
        this.connectQueue = connectQueue;
        this.sessionKeyAreaHashMap = sessionKeyAreaHashMap;
        this.webSocketEndpoint = webSocketEndpoint;
        this.aggregateRedisIsOpen = aggregateRedisIsOpen;
        this.redisUtils = redisUtils;
    }

    @Override
    public void run() {
        try {
            // 开始处理请求队列中的数据,按照队列的FIFO的规则,先处理先放入到队列中的请求
            while (connectQueue != null && connectQueue.size() > 0) {
                // 取出队列中的请求
                ConcurrentHashMap<String, Object> take = connectQueue.take();
                // 取出sessionKey数据
                SessionKey sessionKey = (SessionKey) take.get("sessionKey");
                // 取出websocketSession连接数据
                WebSocketSession webSocketSession = (WebSocketSession) take.get("webSocketSession");
                // 取出访问者设置的数据
                Command.CommandHeader.Visitor visitor = (Command.CommandHeader.Visitor) take.get("visitor");
                // 接入进来之前先判断自己服务器是否已有连接的session数据
                ConcurrentHashMap<SessionKey, Object> areaHashMap = sessionKeyAreaHashMap.get(sessionKey.getMac());
                // 判断数据是否不为空
                if (!CollectionUtils.isEmpty(areaHashMap)) {
                    // 迭代器获取第一个数据
                    Map.Entry<SessionKey, Object> nextMap = areaHashMap.entrySet().iterator().next();
                    // 获取区域中已有的sessionKey
                    SessionKey sessionKeyArea = nextMap.getKey();
                    // 获取区域中已有的区域值
                    Object zoneMarker = nextMap.getValue();
                    // 判断区域值数据是否不为空
                    if (!ObjectUtils.isEmpty(zoneMarker)) {
                        // 是则指定区域先移除之前的连接数据
                        webSocketEndpoint.removeQuitConnectData(sessionKeyArea, zoneMarker);
                    }
                }
//                else {
//                    // 为空在判断是否开启集群Redis服务器配置
//                    if (aggregateRedisIsOpen) {
//                        // 开启了则获取Redis中所及有频道下当前链接的数据
//                        HashMap<String, String> channelsData = redisUtils.getRedisChannelConnectData();
//                        // 根据mac地址获取其他服务器下连接数据对应的频道数据
//                        String channel = channelsData.get(sessionKey.getMac());
//                        // 判断数据不为空
//                        if (!StringUtils.isEmpty(channel)) {
//                            // 不为空则发送频道通知这个服务器把这个链接移除掉
//                            // 创建发送信息集合的对象
//                            HashMap<String, String> stringObjectHashMap = new HashMap<>(16);
//                            // 要移除的数据
//                            stringObjectHashMap.put(RedisConstant.REMOVED_DATA, sessionKey.getMac());
//                            // 消息类型
//                            stringObjectHashMap.put(RedisConstant.TYPE, MessageTypeEnum.Remove.getValue().toString());
//                            // 发送频道通知
//                            redisUtils.publish(channel, JSONObject.toJSONString(stringObjectHashMap));
//                        }
//                    }
//                }
                // 分类存储连接过来的数据
                webSocketEndpoint.classifyStoreConnectData(visitor, sessionKey, webSocketSession);
            }
        } catch (Exception e) {
            logger.error("处理队列数据异常：", e);
        }
    }

    /**
     * 获取sessionKey
     *
     * @param session websocketSession
     * @return sessionKey
     */
    private SessionKey getSessionKey(WebSocketSession session) {
        return (SessionKey) session.getAttributes().get(SESSION_KEY);
    }


}
