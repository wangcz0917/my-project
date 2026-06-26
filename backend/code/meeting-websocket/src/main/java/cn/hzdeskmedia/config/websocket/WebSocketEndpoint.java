package cn.hzdeskmedia.config.websocket;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.hzdeskmedia.constant.RocketMqConstant;
import cn.hzdeskmedia.constant.WebSocketConst;
import cn.hzdeskmedia.queue.ConnectTaskExecution;
import cn.hzdeskmedia.queue.QueueConstants;
import cn.hzdeskmedia.redis.MessageTypeEnum;
import cn.hzdeskmedia.redis.RedisConstant;
import cn.hzdeskmedia.util.RedisUtils;
import cn.hzdeskmedia.util.RocketMqUtils;
import cn.hzdeskmedia.util.SpringContextUtil;
import cn.hzdeskmedia.vo.websocket.SessionKey;
import cn.hzdeskmedia.vo.websocket.message.Command;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static cn.hzdeskmedia.constant.WebSocketConst.SESSION_KEY;

/**
 * 创建webSocket处理类
 *
 * @author : Jun -> 2018/12/6 17:35
 * @version : 1.0.0
 */
@Slf4j
public class WebSocketEndpoint extends TextWebSocketHandler {


    /**
     * 区域接入连接数据集合
     */
    private static final Map<Object, ConcurrentHashMap<SessionKey, WebSocketSession>> userHashMap = new ConcurrentHashMap<>();

    /**
     * 使用链表实现的阻塞双向队列
     */
    private static final LinkedBlockingDeque<ConcurrentHashMap<String, Object>> connectQueue = new LinkedBlockingDeque<ConcurrentHashMap<String, Object>>();

    /**
     * 分类区域数据中所有的连接数据对应在那个区域下的集合
     */
    private static final Map<String, ConcurrentHashMap<SessionKey, Object>> sessionKeyAreaHashMap = new ConcurrentHashMap<String, ConcurrentHashMap<SessionKey, Object>>();

    /**
     * Redis缓存存放的数据记录
     */
    private static final Map<String, String> redisConnectData = new ConcurrentHashMap<String, String>();

    /**
     * 用户session集合
     */
    private static ConcurrentHashMap<SessionKey, WebSocketSession> users;

    /**
     * 获取是否开启集群Redis服务器配置
     */
    private static final Boolean aggregateRedisIsOpen = SpringContextUtil.getBean(Environment.class).getProperty("spring.aggregate.redis.isOpen", Boolean.class);

    private static final Boolean rocketMqIsOpen = SpringContextUtil.getBean(Environment.class).getProperty("spring.rocketmq.isOpen", Boolean.class);

    /**
     * 获取Redis服务器地址配置
     */
    private static final String redisHost = SpringContextUtil.getBean(Environment.class).getProperty("spring.redis.host", String.class);

    /**
     * 获取Redis服务器连接端口配置
     */
    private static final Integer redisPort = SpringContextUtil.getBean(Environment.class).getProperty("spring.redis.port", Integer.class);

    /**
     * 获取Redis服务器连接密码配置
     */
    private static final String redisPassword = SpringContextUtil.getBean(Environment.class).getProperty("spring.redis.password", String.class);

    /**
     * 现在服务器要与redis建立通道的名称，用于存储那个通道频道
     */
    private static String nowChannelName;

    /**
     * 之前服务器与redis建立的通道名称，用于清楚之前存储在redis上的数据
     */
    private static String beforeChannelName;

    private final RedisUtils redisUtils = SpringContextUtil.getBean(RedisUtils.class);

    private final RocketMqUtils rocketMqUtils = SpringContextUtil.getBean(RocketMqUtils.class);

    /**
     * 用户消息
     */
    private static final List<String> messagePool;

    static {
        messagePool = new CopyOnWriteArrayList<>();
    }

    /**
     * 连接成功时候，会触发页面上onOpen方法
     *
     * @author Jun -> 2018/12/7 13:11
     * @since 1.0.0
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.debug("新设备接入，未加入session集合。");
    }

    /**
     * 关闭连接时触发(onClosed)
     *
     * @author Jun -> 2018/12/7 13:11
     * @since 1.0.0
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) {
        log.debug("用户退出，退出的用户ID:{},Session:{}", session.getId(), session.getAttributes().get(SESSION_KEY));
        try {
            // 移除分类区域中的数据
            this.removeQuitConnectData(getSessionKey(session), null);
            if (session.isOpen()) {
                session.close();
            }
        } catch (IOException e) {
            log.error("close session failed, sessionId:{}", session.getId());
        }
    }

    /**
     * js调用webSocket.send时候，会调用该方法
     *
     * @author Jun -> 2018/12/7 13:11
     * @since 1.0.0
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        send(session, message);
    }

    /**
     * js报错时走这里（onError）
     *
     * @author Jun -> 2018/12/7 13:11
     * @since 1.0.0
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        SessionKey key = getSessionKey(session);
        log.debug("webSocket.onError，session info：{}.", key.toString());
        disconnect(key, session);
        // 移除分类区域中的数据
        this.removeQuitConnectData(getSessionKey(session), null);
        if (session.isOpen()) {
            try {
                session.close();
            } catch (Exception e) {
                log.error("onError close session fail, ip:{}, mac:{}", key.getIp(), key.getMac());
            }
        }

    }

    /**
     * 掉线后发送给相对的人员
     *
     * @param key     sessionKey
     * @param session websocketSession
     */
    private void disconnect(SessionKey key, WebSocketSession session) {
        //如果用户类型为 pad，升降机， 升降机大屏， pad大屏则发送掉线通知
        SessionKey.ClientType clientType = key.getClientType();
        if (clientType == SessionKey.ClientType.PAD
                || clientType == SessionKey.ClientType.ELEVATOR
                || clientType == SessionKey.ClientType.PAD_BIG_SCREEN
                || clientType == SessionKey.ClientType.ELEVATOR_BIG_SCREEN) {

            Command.CommandHeader.Visitor visitor = new Command.CommandHeader.Visitor()
                    .setClientType(key.getClientType().getVal())
                    .setMeetingId(key.getMeetingId())
                    .setRoomNos(key.getRoomNos())
                    .setRoomNodeId(key.getRoomNodeId())
                    .setTopicUserId(key.getTopicUserId())
                    .setVisitTime(new Date());
            Command.CommandData.Data data = new Command.CommandData.Data()
                    .setDataMarking(Command.CommandData.Data.DataMarkingEnum.disconnect.name())
                    .setDataContent(JSON.toJSONString(visitor));
            Command.CommandData.Target.Limit limit = new Command.CommandData.Target.Limit()
                    .setMeetingIds(Collections.singletonList(key.getMeetingId()))
                    .setType(Command.CommandData.Target.Limit.Type.Allow)
                    .setRoomNos(key.getRoomNos());

            Command command = Command.getCommand(data, limit);

            String s = JSON.toJSONString(command);
            sendMessageToUsers(new TextMessage(s), command, session, Boolean.FALSE);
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

    /**
     * 是否支持部分用户发送消息
     *
     * @author Jun -> 2018/12/7 13:11
     * @since 1.0.0
     */
    @Override
    public boolean supportsPartialMessages() {
        return true;
    }

    /**
     * 发送消息给所有用户
     *
     * @param session 发送者的session
     * @param message 消息
     */
    public void send(WebSocketSession session, TextMessage message) {
        String payload = message.getPayload();
        Command command = JSON.parseObject(payload, Command.class);
        Command.CommandHeader.CommandType.Type type = Command.CommandHeader.CommandType.Type.getType(command.getCommandHeader().getCommandType().getDispatch());
        assert type != null;
        switch (type) {
            //注册
            case CONNECT:
                connect(session, command);
                break;
            //发送
            case SEND:
                sendMessageToUsers(message, command, session, false);
                break;
            //释放历史数据
            case REPLACE:
                release();
                break;
            //接收
            case RECEIVE:
                receive(session);
                break;
            //存储
            case STORAGE:
                storage(message);
                break;
            //发送并存储
            case SEND_STORAGE:
                sendMessageToUsers(message, command, session, true);
                break;
            //接受历史消息
            case RECEIVE_STORAGE:
                receiveStorage(session);
                break;
            //多媒体
            case MULTIMEDIA:
                break;
            //心跳检测
            case PING:
                sendPong(session, command);
            default:
        }
    }

    /**
     * 回复pong
     *
     * @param session 发送者session
     * @param command 发送命令
     */
    private void sendPong(WebSocketSession session, Command command) {
        command.getCommandHeader().getCommandType().setDispatch(Command.CommandHeader.CommandType.Type.PONG.getValue());
        sendMessage(session, new TextMessage(JSON.toJSONString(command)));
    }

    /**
     * 用户设置为接受消息
     *
     * @param session websocket session
     */
    private void receive(WebSocketSession session) {
        SessionKey key = (SessionKey) session.getAttributes().get(SESSION_KEY);
        key.setIsReceive(Boolean.TRUE);
        log.debug("設置用戶為接收消息,用户id：{}。", session.getId());
    }

    /**
     * 清空所有历史消息
     */
    private void release() {
        messagePool.clear();
    }

    /**
     * 保存消息
     *
     * @param message 消息
     */
    private void storage(TextMessage message) {
        messagePool.add(message.getPayload());
    }

    /**
     * 接受历史消息
     *
     * @param session ：用户session
     */
    private void receiveStorage(WebSocketSession session) {
        for (String message : messagePool) {
            Command command = null;
            try {
                command = JSONObject.parseObject(message, Command.class);
            } catch (Exception e) {
                continue;
            }
            sendMessage(session, new TextMessage(message));
        }
    }

    /**
     * 发送消息给指定用户
     *
     * @param session     用户session
     * @param textMessage 消息
     */
    private synchronized void sendMessage(WebSocketSession session, TextMessage textMessage) {
        //if (isLimit(command.getCommandData().getTarget().getLimits(), (SessionKey) session.getAttributes().get(SESSION_KEY))) {
        //SpringContext.getBean(ThreadPool.class).getBlockWhenExhausted();
        //SpringContext.getApplicationContext().publishEvent(new MessageEvent(session, new TextMessage(message)));
        try {
            if (session.isOpen()) {
                session.sendMessage(textMessage);
            }
        } catch (IOException e) {
            log.error("发送消息失败！", e);
        }
    }

    /**
     * 连接
     *
     * @param session websocket session
     * @param command 客户端发过来的json数据
     */
    private void connect(WebSocketSession session, Command command) {
        try {
            // 连接后
            Map<String, Object> attributes = session.getAttributes();
            SessionKey key = (SessionKey) attributes.get(SESSION_KEY);
            Command.CommandHeader.Visitor visitor = command.getCommandHeader().getVisitor();
            key.setId(session.getId())
                    .setMeetingId(visitor.getMeetingId())
                    .setLeastUnit(visitor.getLeastUnit())
                    .setRoomNos(visitor.getRoomNos())
                    .setRoomNodeId(visitor.getRoomNodeId())
                    .setTopicUserId(visitor.getTopicUserId());
            Integer ct = visitor.getClientType();
            if (ct != null) {
                key.setClientType(SessionKey.ClientType.getClientType(ct));
            }
            // 创建存放接入连接的数据对象map
            ConcurrentHashMap<String, Object> hashMap = new ConcurrentHashMap<>(16);
            // 放入sessionKey数据
            hashMap.put("sessionKey", key);
            // 放入websocketSession连接数据
            hashMap.put("webSocketSession", session);
            // 放入访问者设置的数据
            hashMap.put("visitor", visitor);
            // 放入双向队列中
            connectQueue.add(hashMap);
            // 放入执行对象中
            ConnectTaskExecution connectTaskExecution = new ConnectTaskExecution(connectQueue, sessionKeyAreaHashMap, this,
                    aggregateRedisIsOpen, redisUtils);
            // 提交任务请求
            QueueConstants.SCHEDULED_EXECUTOR_SERVICE.submit(connectTaskExecution);
        } catch (Exception e) {
            log.error("加入失败，失败原因：{}。", e.getMessage());
        }
    }

    /**
     * 根据接入数据分类区域存储接入连接数据
     *
     * @param visitor          接入数据
     * @param sessionKey       连接的key值
     * @param webSocketSession 连接的session
     * @return void
     * @author yangaodi
     * @date 2022/3/1 14:09:17
     */
    public void classifyStoreConnectData(Command.CommandHeader.Visitor visitor, SessionKey sessionKey, WebSocketSession webSocketSession) {
        // 区域标志，默认其他类型
        Object zoneMarker = WebSocketConst.OTHER;
        // 分类存储连接过来的数据
        // 判断《会议》数据不为空不为零
        if (SessionKey.validPrimaryKey(visitor.getMeetingId())) {
            // 是则分到《会议》区域数据中
            // 设置区域标志为《会议》类型的数据
            zoneMarker = visitor.getMeetingId();
        }
        // 获取区域标记下的接入连接数据
        ConcurrentHashMap<SessionKey, WebSocketSession> zoneMarkerHashMap = userHashMap.get(zoneMarker);
        // 判断数据存在当前区域标记下的数据为空
        if (CollectionUtils.isEmpty(zoneMarkerHashMap)) {
            // 为空则创建当前接入的数据
            zoneMarkerHashMap = new ConcurrentHashMap<>(16);
            // 放入当前接入人员session数据
            zoneMarkerHashMap.put(sessionKey, webSocketSession);
        } else {
            // 不为空则说明有当前分类的区域标记下数据，在增加当前接入数据
            // 放入当前接入人员session数据
            zoneMarkerHashMap.put(sessionKey, webSocketSession);
        }
        // 放入分类对象集合中
        userHashMap.put(zoneMarker, zoneMarkerHashMap);
        // 创建对象数据
        ConcurrentHashMap<SessionKey, Object> areaHashMap = new ConcurrentHashMap<>();
        // 放入连接的session数据与分类区域对应的集合中
        areaHashMap.put(sessionKey, zoneMarker);
        // 放入全局数据中
        sessionKeyAreaHashMap.put(sessionKey.getMac(), areaHashMap);
        // 连接数据存入Redis缓存存放的数据记录中
        redisConnectData.put(sessionKey.getMac(), JSONObject.toJSON(visitor).toString());
        // 判断是否开启集群Redis服务器，并且连接的状态为true
//        if (aggregateRedisIsOpen) {
//            // 是则把连接的信息数据放到Redis服务器中
//            // 存放当前频道的数据
//            HashMap<String, String> stringStringHashMap = new HashMap<>(16);
//            // sessionId作为key建，接入的数据作为值存储对象
//            stringStringHashMap.put(sessionKey.getMac(), JSONObject.toJSON(visitor).toString());
//            // 存储到当前频道下map数据
//            redisUtils.hmset(nowChannelName, stringStringHashMap);
//        }
        log.debug("《区域》中数据增加，当前{}区域在线用户:{}, 当前用户增加的数据ID:{},Session:{}", zoneMarker, zoneMarkerHashMap.size(), sessionKey.getId(), sessionKey);
    }

    /**
     * 根据mac地址移除已有链接的session数据
     *
     * @param mac 要移除的mac参数
     * @return void
     * @author yangaodi
     * @date 2022/3/31 11:34:41
     */
    public void removeHaveConnectData(String mac) {
        // 获取自己服务器已有连接的session数据
        ConcurrentHashMap<SessionKey, Object> areaHashMap = sessionKeyAreaHashMap.get(mac);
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
                this.removeQuitConnectData(sessionKeyArea, zoneMarker);
            }
        }
    }

    /**
     * 根据session key数据移除退出的连接数据
     *
     * @param sessionKey        连接的key值
     * @param specifyZoneMarker 指定区域
     * @return void
     * @author yangaodi
     * @date 2022/3/1 14:55:30
     */
    public void removeQuitConnectData(SessionKey sessionKey, Object specifyZoneMarker) {
        // 区域标志，默认其他类型
        Object zoneMarker = WebSocketConst.OTHER;
        // 判断《会议》数据不为空不为零
        if (SessionKey.validPrimaryKey(sessionKey.getMeetingId())) {
            // 是则分到《会议》区域数据中
            // 设置区域标志为《会议》类型的数据
            zoneMarker = sessionKey.getMeetingId();
        }
        // 判断指定区域的数据是否不为空
        if (!ObjectUtils.isEmpty(specifyZoneMarker)) {
            // 则使用指定区域的数据
            zoneMarker = specifyZoneMarker;
        }
        // 获取当前移除的连接区域数据
        ConcurrentHashMap<SessionKey, WebSocketSession> zoneMarkerHashMap = userHashMap.get(zoneMarker);
        // 判断获取的区域数据不为空
        if (!CollectionUtils.isEmpty(zoneMarkerHashMap)) {
            // 移除当前连接数据
            zoneMarkerHashMap.remove(sessionKey);
            // 移除连接的session数据与分类区域对应的集合中
            sessionKeyAreaHashMap.remove(sessionKey.getMac());
            log.debug("《区域》中用户退出，当前{}区域剩余在线用户:{}, 移除的用户数据ID:{},Session:{}", zoneMarker, zoneMarkerHashMap.size(), sessionKey.getId(), sessionKey);
            // 再次判断数据是否为空了
            if (CollectionUtils.isEmpty(zoneMarkerHashMap)) {
                // 为空则移除当前区域的类型数据
                userHashMap.remove(zoneMarker);
                log.debug("当前{}《区域》中数据为空，移除{}区域", zoneMarker, zoneMarker);
            }
        }
        // 判断数据不为空
        if (!CollectionUtils.isEmpty(redisConnectData)) {
            // 移除存入Redis缓存存放的数据记录
            redisConnectData.remove(sessionKey.getMac());
        }
        // 判断是否开启集群Redis服务器，并且连接的状态为true
//        if (aggregateRedisIsOpen) {
//            // 是则把移除的信息数据在Redis服务器中移除
//            // 判断连接数据与通道服务ip是否不为空
//            if (nowChannelName != null) {
//                // 判断sessionKey id也不为空
//                if (sessionKey.getMac() != null) {
//                    // 删除当前通道下的储存的连接数据
//                    redisUtils.hdel(nowChannelName, sessionKey.getMac());
//                }
//            }
//        }
    }

    /**
     * 泛型类，用于存放泛型的方法函数
     *
     * @author yangaodi
     * @return
     * @date 2022/3/2 9:24:30
     */
    static class Generics<T> {
        /**
         * 根据限制的嵌套集合数据合并集合数据
         *
         * @param lists 限制的嵌套集合数据
         * @return java.util.List<T>
         * @author yangaodi
         * @date 2022/3/2 9:25:08
         */
        public List<T> mergeCollection(List<List<T>> lists) {
            // 创建合并的集合对象
            ArrayList<T> objects = new ArrayList<>();
            // 判断数据是否为空
            if (lists == null || lists.size() == 0) {
                // 为空直接返回对象数据
                return objects;
            }
            // 循环嵌套的集合把里面的集合放入合并集合对象中
            lists.forEach(objects::addAll);
            // 去重复的值
            List<T> collect = objects.stream().distinct().collect(Collectors.toList());
            // 返回数据
            return collect;
        }

        /**
         * 根据限制数据与数据标识获取对应的限制集合数据
         *
         * @param limitAllowList
         * @param dataMarker
         * @return java.util.List<T>
         * @author yangaodi
         * @date 2022/3/3 17:47:31
         */
        public List<T> getLimitData(List<Command.CommandData.Target.Limit> limitAllowList, String dataMarker) {
            // 根据数据标识获取对应的数据
            switch (dataMarker) {
                case "meetingIds": {
                    // 获取限制的所有《会议id集合》数据
                    List<List<String>> meetingIdLists = limitAllowList.stream().filter(item -> {
                        // 筛选数据不为空并且获取的数据不为空，并且数据值不为空
                        return item != null && item.getMeetingIds() != null && item.getMeetingIds().size() != 0;
                    }).map(Command.CommandData.Target.Limit::getMeetingIds).collect(Collectors.toList());
                    // 嵌套集合合并数据，得到允许下的《会议id集合》数据
                    return (List<T>) new Generics<String>().mergeCollection(meetingIdLists);
                }
                case "roomNos": {
                    // 获取限制的所有《会议室编号集合》数据
                    List<List<String>> roomNoLists = limitAllowList.stream().filter(item -> {
                        // 筛选数据不为空并且获取的数据不为空，并且数据值不为空
                        return item != null && item.getRoomNos() != null && item.getRoomNos().size() != 0;
                    }).map(Command.CommandData.Target.Limit::getRoomNos).collect(Collectors.toList());
                    // 嵌套集合合并数据，得到允许下的《会议室编号集合》数据
                    return (List<T>) new Generics<String>().mergeCollection(roomNoLists);
                }
                case "clientTypes": {
                    // 获取限制的所有《发送类型集合》数据
                    List<List<SessionKey.ClientType>> clientTypeLists = limitAllowList.stream().filter(item -> {
                        // 筛选数据不为空并且获取的数据不为空，并且数据值不为空
                        return item != null && item.getClientTypes() != null && item.getClientTypes().size() != 0;
                    }).map(Command.CommandData.Target.Limit::getClientTypes).collect(Collectors.toList());
                    // 嵌套集合合并数据，得到允许下的《发送类型集合》数据
                    return (List<T>) new Generics<SessionKey.ClientType>().mergeCollection(clientTypeLists);
                }
                case "roomNodeIds": {
                    // 获取限制的所有《终端id集合》数据
                    List<List<String>> roomNodeIdLists = limitAllowList.stream().filter(item -> {
                        // 筛选数据不为空并且获取的数据不为空，并且数据值不为空
                        return item != null && item.getRoomNodeIds() != null && item.getRoomNodeIds().size() != 0;
                    }).map(Command.CommandData.Target.Limit::getRoomNodeIds).collect(Collectors.toList());
                    // 嵌套集合合并数据，得到允许下的《终端id集合》数据
                    return (List<T>) new Generics<String>().mergeCollection(roomNodeIdLists);
                }
                case "topicUserIds": {
                    // 获取限制的所有《人员id集合》数据
                    List<List<String>> topicUserIdLists = limitAllowList.stream().filter(item -> {
                        // 筛选数据不为空并且获取的数据不为空，并且数据值不为空
                        return item != null && item.getTopicUserIds() != null && item.getTopicUserIds().size() != 0;
                    }).map(Command.CommandData.Target.Limit::getTopicUserIds).collect(Collectors.toList());
                    // 嵌套集合合并数据，得到允许下的《人员id集合》数据
                    return (List<T>) new Generics<String>().mergeCollection(topicUserIdLists);
                }
                default: {
                    return new ArrayList<>();
                }
            }
        }
    }


    /**
     * 根据发送限制数据获取符合发送的连接数据
     *
     * @param limitList 发送限制数据
     * @return java.util.HashMap<cn.hzdeskmedia.vo.websocket.SessionKey, org.springframework.web.socket.WebSocketSession>
     * @author yangaodi
     * @date 2022/3/2 15:53:12
     */
    public HashMap<SessionKey, WebSocketSession> getSendConnectDataByLimit(List<Command.CommandData.Target.Limit> limitList) {
        // 根据限制类型分组
        Map<Command.CommandData.Target.Limit.Type, List<Command.CommandData.Target.Limit>> typeListMap = limitList.stream().collect(Collectors.groupingBy(limit -> limit.getType()));

        //获取允许的数据
        List<Command.CommandData.Target.Limit> limitAllowList = Optional.ofNullable(typeListMap.get(Command.CommandData.Target.Limit.Type.Allow)).orElseGet(ArrayList::new);
        //获取禁止的数据
        List<Command.CommandData.Target.Limit> limitDenyList = Optional.ofNullable(typeListMap.get(Command.CommandData.Target.Limit.Type.Deny)).orElseGet(ArrayList::new);
        //获取所有的连接
        Map<SessionKey, WebSocketSession> webSocketSessionMap = userHashMap.entrySet().parallelStream().flatMap(e -> Stream.of(e.getValue())).flatMap(e -> Stream.of(e.entrySet())).flatMap(Collection::stream).collect(Collectors.toConcurrentMap(Map.Entry::getKey, Map.Entry::getValue, (k1, k2) -> k1));
        //符合发送的连接数据
        HashMap<SessionKey, WebSocketSession> toSendSessionHashMap = new HashMap<>(16);

        //从所有连接中过滤掉符合排除条件的
        for (Command.CommandData.Target.Limit limitDeny : limitDenyList) {
            webSocketSessionMap.entrySet().removeIf(entry -> SessionKey.isDeny(entry.getKey(), limitDeny));
        }
        //从已经剔除拒绝的连接集合中筛选允许的连接
        for (Command.CommandData.Target.Limit limitAllow : limitAllowList) {
            //获取所有符合条件的连接
            toSendSessionHashMap.putAll(webSocketSessionMap.entrySet().parallelStream().filter(webSocketSession -> SessionKey.isAllow(webSocketSession.getKey(), limitAllow)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (k1, k2) -> k1)));
        }

        return toSendSessionHashMap;
    }

    /**
     * 当前服务器自己发送消息逻辑
     *
     * @param message 发送的信息
     * @param command 发送的对象
     * @param isSave  是否保存命令
     * @return void
     * @author yangaodi
     * @date 2022/3/3 19:12:16
     */
    public void oneselfSendMessageToUsers(TextMessage message, Command command, Boolean isSave) {
        // 获取限制集合数据
        List<Command.CommandData.Target.Limit> limitList = command.getCommandData().getTarget().getLimits();
        // 根据发送限制数据获取符合发送的连接数据
        HashMap<SessionKey, WebSocketSession> sendConnectDataByLimit = this.getSendConnectDataByLimit(limitList);


        log.info("当前发送消息内容：" + JSONObject.toJSONString(command) + ",当前消息接收人为：" + JSONUtil.toJsonStr(sendConnectDataByLimit));

        // 循环可以发送的数据
        for (Map.Entry<SessionKey, WebSocketSession> entry : sendConnectDataByLimit.entrySet()) {
            /*try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }*/

            // 判断发送的连接在线
            if (entry.getValue() != null && entry.getValue().isOpen()) {
                // 获取连接的数据
                SessionKey key = entry.getKey();
                // 判断连接的数据是否接受数据
                if (key.getIsReceive() != null && key.getIsReceive()) {
                    // 发送数据
                    sendMessage(entry.getValue(), message);
                }
            } else {
                log.error("发送失败，用户连接已断开。SessionKey.Mac={}", entry.getKey().getMac());
            }
        }
        // 判断是否要保存消息
        if (isSave != null && isSave) {
            // 保存消息
            storage(message);
        }
    }

    /**
     * 执行之前的连接数据存入Redis的连接数据
     *
     * @return void
     * @author yangaodi
     * @date 2022/3/22 9:41:30
     */
//    public static void executeNoStoredRedisConnect(Jedis jedis) {
//        // 获取Redis缓存存放的数据记录
//        Iterator<Map.Entry<String, String>> it = redisConnectData.entrySet().iterator();
//        // 循环迭代执行数据
//        while (it.hasNext()) {
//            // 获取迭代的数据
//            Map.Entry<String, String> entry = it.next();
//            // 存放当前频道的数据
//            HashMap<String, String> stringStringHashMap = new HashMap<>(16);
//            // sessionId作为key建，接入的数据作为值存储对象
//            stringStringHashMap.put(entry.getKey(), entry.getValue());
//            // 存储到当前频道下map数据
//            jedis.hmset(nowChannelName, stringStringHashMap);
//        }
//    }

    /**
     * 发送消息逻辑
     *
     * @param message TextMessage
     * @param command message对象
     * @param session 用户session
     * @param isSave  是否保存
     */
    public void sendMessageToUsers(TextMessage message, Command command, WebSocketSession session, Boolean isSave) {
        // 判断是否开启集群Redis服务器，并且连接的状态为true
        if (aggregateRedisIsOpen) {
            // 开启时发送消息时获取Redis服务器中连接的数据是否有符合发送条件的
            // 获取限制集合数据
//            List<Command.CommandData.Target.Limit> limitList = command.getCommandData().getTarget().getLimits();
            // 获取发送消息限制中的所有《会议id集合》限制
//            List<Long> meetingIds = new Generics<Long>().getLimitData(limitList, "meetingIds");
//            // 获取发送消息限制中的所有《会议室编号集合》限制
//            List<String> roomNos = new Generics<String>().getLimitData(limitList, "roomNos");
//            // 获取发送消息限制中的所有《发送类型集合》限制
//            List<SessionKey.ClientType> clientTypes = new Generics<SessionKey.ClientType>().getLimitData(limitList, "clientTypes");
//            // 获取发送消息限制中的所有《终端id集合》限制
//            List<Long> roomNodeIds = new Generics<Long>().getLimitData(limitList, "roomNodeIds");
//            // 获取发送消息限制中的所有《人员id集合》限制
//            List<Long> topicUserIds = new Generics<Long>().getLimitData(limitList, "topicUserIds");
//            // 获取所有连接的通道频道
//            Set<String> channels = redisUtils.sGet(RedisConstant.CHANNEL);
//            // 记录需要通知到的通道
//            Set<String> noticeChannel = new HashSet<>();
//            // 循环所有通道获取连接信息
//            for (String channel : channels) {
//                // 根据通道获取连接的集合信息
//                List<String> channelConnect = redisUtils.hvals(channel);
//                // 循环连接的信息对象
//                for (String s : channelConnect) {
//                    // 声明一个是否符合发送条件的状态
//                    boolean isConform = Boolean.FALSE;
//                    // 通道下的连接数据
//                    Command.CommandHeader.Visitor visitor = JSONObject.parseObject(s, Command.CommandHeader.Visitor.class);
//                    // 判断《会议id集合》限制是否不为空，并且连接的数据包含
//                    if (!StringUtils.isEmpty(meetingIds) && meetingIds.contains(visitor.getMeetingId())) {
//                        // 包含则设置为符合条件
//                        isConform = Boolean.TRUE;
//                    }
//                    // 判断《会议室编号集合》限制是否不为空，并且连接的数据包含
//                    if (!StringUtils.isEmpty(roomNos) && roomNos.contains(visitor.getRoomNo())) {
//                        // 包含则设置为符合条件
//                        isConform = Boolean.TRUE;
//                    }
//                    // 判断《发送类型集合》限制是否不为空，并且连接的数据包含
//                    if (!StringUtils.isEmpty(clientTypes) && clientTypes.contains(SessionKey.ClientType.getClientType(visitor.getClientType()))) {
//                        // 包含则设置为符合条件
//                        isConform = Boolean.TRUE;
//                    }
//                    // 判断《终端id集合》限制是否不为空，并且连接的数据包含
//                    if (!StringUtils.isEmpty(roomNodeIds) && roomNodeIds.contains(visitor.getRoomNodeId())) {
//                        // 包含则设置为符合条件
//                        isConform = Boolean.TRUE;
//                    }
//                    // 判断《人员id集合》限制是否不为空，并且连接的数据包含
//                    if (!StringUtils.isEmpty(topicUserIds) && topicUserIds.contains(visitor.getTopicUserId())) {
//                        // 包含则设置为符合条件
//                        isConform = Boolean.TRUE;
//                    }
//                    // 判断这个连接是否符合发送的
//                    if (isConform) {
//                        // 符合则记录到需要通知的通道数据中
//                        noticeChannel.add(channel);
//                        // 跳出循环
//                        break;
//                    }
//                }
//            }
//            log.info("发送通道集合数据：" + noticeChannel.stream().collect(Collectors.joining("、")));
            // 循环通知的通道频道信息，发送
//            for (String channel : noticeChannel) {
                // 创建发送信息集合的对象
                HashMap<String, String> stringObjectHashMap = new HashMap<>(16);
                // 放入发送的信息
                stringObjectHashMap.put(RedisConstant.MESSAGE, message.getPayload());
                // 放入发送的信息对象
                stringObjectHashMap.put(RedisConstant.COMMAND, command.toString());
                // 放入是否存储发送命令的数据
                stringObjectHashMap.put(RedisConstant.IS_SAVE, isSave.toString());
                // 消息类型
                stringObjectHashMap.put(RedisConstant.TYPE, MessageTypeEnum.Command.getValue().toString());
                // 发送频道通知
                redisUtils.publish(RedisConstant.CHANNEL, JSONObject.toJSONString(stringObjectHashMap));
//            }
        }
        else if (rocketMqIsOpen){
            HashMap<String, String> stringObjectHashMap = new HashMap<>(16);
            // 放入发送的信息
            stringObjectHashMap.put(RocketMqConstant.MESSAGE, message.getPayload());
            // 放入发送的信息对象
            stringObjectHashMap.put(RocketMqConstant.COMMAND, command.toString());
            // 放入是否存储发送命令的数据
            stringObjectHashMap.put(RocketMqConstant.IS_SAVE, isSave.toString());
            // 消息类型
            stringObjectHashMap.put(RocketMqConstant.TYPE, MessageTypeEnum.Command.getValue().toString());

            rocketMqUtils.pushMessage(RocketMqConstant.TOPIC, JSONObject.toJSONString(stringObjectHashMap));
        }
        else {
            // 没有开启则发送自己的服务器
            this.oneselfSendMessageToUsers(message, command, isSave);
        }
    }

    /**
     * 判断用户是否在限制列表
     *
     * @param limits 限制条件
     * @param key    sessionKey
     * @return 是否在限制列表
     */
    private static boolean isLimit(List<Command.CommandData.Target.Limit> limits, SessionKey key) {
        boolean isAllow = true;
        for (Command.CommandData.Target.Limit limit : limits) {
            if (limit.getType() == Command.CommandData.Target.Limit.Type.Allow) {
                isAllow = isAllow(key, limit);
            } else {
                isAllow = !isDeny(key, limit);
            }
            if (!isAllow) {
                break;
            }
        }
        return isAllow;
    }

    private static List<String> getLongCollection(List<String> list) {
        if (CollectionUtils.isEmpty(list)) {
            return null;
        } else {
            list.removeAll(Collections.singleton(null));
            return CollectionUtils.isEmpty(list) ? null : list;
        }
    }

    private static List<String> getStringCollection(List<String> list) {
        if (CollectionUtils.isEmpty(list)) {
            return null;
        } else {
            list.removeIf(Objects::isNull);
            return CollectionUtils.isEmpty(list) ? null : list;
        }
    }

    /**
     * 是否在允许列表
     *
     * @param user  sessionKey
     * @param limit limit
     * @return 是否在允许列表
     */
    private static boolean isAllow(SessionKey user, Command.CommandData.Target.Limit limit) {

        List<String> meetingIds = getLongCollection(limit.getMeetingIds());
        List<String> roomNos = getStringCollection(limit.getRoomNos());
        List<String> roomNodeIds = getLongCollection(limit.getRoomNodeIds());
        List<String> topicUserIds = getLongCollection(limit.getTopicUserIds());
        List<SessionKey.ClientType> clientTypes = limit.getClientTypes();
        //是否同一个会议
        if (meetingIds != null && user.getMeetingId() != null) {
            if (!meetingIds.contains(user.getMeetingId()) && CollectionUtils.isEmpty(roomNos)) {
                return Boolean.FALSE;
            } else if (roomNos == null && roomNodeIds == null && topicUserIds == null && clientTypes == null) {
                return Boolean.TRUE;
            }
        }
        //是否同一个会议室
        if (roomNos != null && CollUtil.isNotEmpty(user.getRoomNos())) {
            if (CollUtil.isNotEmpty(CollUtil.intersection(roomNos, user.getRoomNos()))) {
                return false;
            } else if (roomNodeIds == null && topicUserIds == null && clientTypes == null) {
                return Boolean.TRUE;
            }
        }
        //验证类型
        if (!CollectionUtils.isEmpty(clientTypes)) {
            if (clientTypes.contains(user.getClientType())) {
                return Boolean.TRUE;
            }
        }
        //验证终端id
        if (roomNodeIds != null && user.getRoomNodeId() != null) {
            if (roomNodeIds.contains(user.getRoomNodeId())) {
                return Boolean.TRUE;
            }
        }
        //验证与会人员
        if (topicUserIds != null && user.getTopicUserId() != null) {
            if (topicUserIds.contains(user.getTopicUserId())) {
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }

    /**
     * 是否在禁止列表
     *
     * @param user  sessionKey
     * @param limit 条件
     * @return 是否在禁止列表
     */
    private static boolean isDeny(SessionKey user, Command.CommandData.Target.Limit limit) {
        List<String> meetingIds = getLongCollection(limit.getMeetingIds());
        List<String> topicUserIds = getLongCollection(limit.getTopicUserIds());

        // 1.如果无会议编号 ==>阻止
        if (meetingIds != null && !meetingIds.isEmpty() && user.getMeetingId() != null) {
            // 2.如果不包含会议编号 ==>阻止
            if (meetingIds.contains(user.getMeetingId())) {
                // 3.大屏 放行
                if (user.getClientType() != null && (SessionKey.ClientType.ELEVATOR_BIG_SCREEN == user.getClientType() || SessionKey.ClientType.PAD_BIG_SCREEN == user.getClientType())) {
                    return false;
                } else {
                    // 4.如果包含这个人 ==>阻止
                    return user.getTopicUserId() == null || (topicUserIds != null && topicUserIds.size() > 0 && topicUserIds.contains(user.getTopicUserId()));
                }

            } else {
                return true;
            }
        } else {
            return true;
        }
    }

    /**
     * 获取所有用户
     *
     * @return 用户集合
     */
    public static Map<Object, ConcurrentHashMap<SessionKey, WebSocketSession>> getUserHashMap() {
        return userHashMap;
    }

    /**
     * 服务器启动之后获取之前的通道与现在的通道名称
     *
     * @return void
     * @author yangaodi
     * @date 2022/7/15 15:59
     */
    public void prepareChannelName() {
        // 获取之前的通道名称
        beforeChannelName = redisUtils.getBeforeChannelName();
        // 获取现在服务器要与redis建立通道的名称
        nowChannelName = redisUtils.getNowChannelName();
        // 判断现在服务器要与redis建立通道的名称是否为空
        if (StringUtils.isEmpty(nowChannelName)) {
            // 抛出异常
            throw new NullPointerException("获取现在服务器要与redis建立通道的名称为空！");
        }
    }

    /**
     * 获取当前服务器启动之后的通道名称
     *
     * @return java.lang.String
     * @author yangaodi
     * @date 2022/7/15 14:35
     */
    public static String getCurrentNowChannelName() {
        return nowChannelName;
    }

    /**
     * 获取当前服务器启动之后之前存储的通道名称
     *
     * @return java.lang.String
     * @author yangaodi
     * @date 2022/7/15 14:35
     */
    public static String getCurrentBeforeChannelName() {
        return beforeChannelName;
    }

}
