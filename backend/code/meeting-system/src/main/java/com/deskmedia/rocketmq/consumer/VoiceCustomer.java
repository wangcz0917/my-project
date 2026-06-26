package com.deskmedia.rocketmq.consumer;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.other.service.impl.CacheService;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.voice.entity.VoiceParagraph;
import com.deskmedia.business.voice.entity.VoiceSentence;
import com.deskmedia.business.voice.service.VoiceParagraphService;
import com.deskmedia.business.voice.service.VoiceSentenceService;
import com.deskmedia.dto.message.messagequeue.AsrResponse;
import com.deskmedia.dto.message.messagequeue.VoiceData;
import com.deskmedia.dto.message.messagequeue.VoiceResultCache;
import com.deskmedia.enumer.VoiceAsrResponseCode;
import com.deskmedia.enumer.VoiceMarking;
import com.deskmedia.socket.SocketClient;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.utils.IUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyContext;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import javax.websocket.ContainerProvider;
import javax.websocket.Session;
import javax.websocket.WebSocketContainer;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static co.elastic.clients.elasticsearch._types.query_dsl.Query.Kind.Wrapper;


@Slf4j
@Component
public class VoiceCustomer {

    /***
     * 响应任务线程池
     */
    static ExecutorService executorService = Executors.newFixedThreadPool(5);

    @Autowired
    private VoiceSentenceService voiceSentenceService;
    @Autowired
    private VoiceParagraphService voiceParagraphService;
    @Autowired
    private CacheService cacheService;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Value("${rocketmq.name-server}")
    private String serverAddr;
    @Value("${rocketmq.consumer.topic}")
    private String topic;
    @Value("${rocketmq.consumer.group}")
    private String group;
    private Session session;

    public void init() {

        DefaultMQPushConsumer defaultMQPushConsumer = new DefaultMQPushConsumer(group);
        defaultMQPushConsumer.setNamesrvAddr(serverAddr);
        try {
            defaultMQPushConsumer.subscribe(topic, "*");
        } catch (MQClientException e) {
            log.error("订阅出错："+e.getCause());
//            throw new RuntimeException(e);
        }

        defaultMQPushConsumer.setMessageListener(new MessageListenerConcurrently() {
            @SneakyThrows
            @Override
            public ConsumeConcurrentlyStatus consumeMessage(List<MessageExt> msgs, ConsumeConcurrentlyContext context) {
                try{
                    for (MessageExt messageExt : msgs) {

                        String websocketMsg="";
                        String tags = messageExt.getTags();
                        String keys = messageExt.getKeys();
                        String msgBody = new String(messageExt.getBody(), StandardCharsets.UTF_8);
//                    log.info("来自MQ的推送消息={}", msgBody);
//                    log.info("-------"+tags+"-------"+keys);
                        VoiceData voiceData = JSONObject.parseObject(msgBody, VoiceData.class);
                        /*开关语音识别*/
                        if(VoiceMarking.asrResponse.name().equals(tags) ){
                            AsrResponse asrResponse = JSONObject.parseObject(voiceData.getDataContent(), AsrResponse.class);
                            //创建段落 并在缓存中记录
                            if(VoiceAsrResponseCode.START_SUCCESS.code == asrResponse.getCode()){
                                VoiceParagraph voiceParagraph = voiceParagraphService.createVoiceParagraph(asrResponse.getMeetingId(),asrResponse.getTopicId(),asrResponse.getUserId(),null,asrResponse.getVoiceUrl(),asrResponse.getParagraphId());
                                cacheService.set(asrResponse.getMac(),voiceParagraph.getPkid(),60*60*24);
                                /*替换段落id为当前无纸化的段落id*/
                                JSONObject jsonObject = JSONObject.parseObject(voiceData.getDataContent());
                                jsonObject.put("paragraphId",voiceParagraph.getPkid());
                                voiceData.setDataContent(JSONObject.toJSONString(jsonObject));
                            }
                            if(VoiceAsrResponseCode.CLOSE_SUCCESS.code == asrResponse.getCode() ||
                                    VoiceAsrResponseCode.CLOSE_FAIL.code == asrResponse.getCode()){
                                /*识别完成*/
                                if(!ObjectUtils.isEmpty(cacheService.get(asrResponse.getMac()))){
                                    VoiceParagraph voiceParagraph  = voiceParagraphService.getById(String.valueOf(cacheService.get(asrResponse.getMac())));
                                    voiceParagraph.setFinished(true);
                                    voiceParagraphService.updateById(voiceParagraph);
                                }

                                cacheService.del(asrResponse.getMac());
                            }
                            websocketMsg = SocketSend.composeSendInfo(voiceData.getDataMarking(),voiceData.getDataContent(),null,asrResponse.getMeetingId(),ObjectUtils.isEmpty(asrResponse.getUserId())?null: new String[]{asrResponse.getUserId()},null);

                        }
                        //需要存储的语音识别结果
                        if(VoiceMarking.asrResult.name().equals(tags)){
                            VoiceResultCache voiceResultCache = JSONObject.parseObject(voiceData.getDataContent(), VoiceResultCache.class);
                            //持久化结果  //验证是否最终识别结果
                            if(voiceResultCache.isFinished()) {
                                executorService.execute(() -> {

                                    //获取段落信息
                                    Object voiceParagraphId = cacheService.get(voiceResultCache.getAsrKey().getMac());
                                    if (!ObjectUtils.isEmpty(voiceParagraphId)) {
                                        voiceSentenceService.saveVoiceSentence(String.valueOf(voiceParagraphId), voiceResultCache);
                                    } else {
                                        VoiceParagraph voiceParagraph = voiceParagraphService.getOne(new LambdaQueryWrapperX<VoiceParagraph>()
                                                .eq(VoiceParagraph::getGuid, voiceResultCache.getAsrKey().getVoiceParagraph().getPKID()));
                                        if(!ObjectUtils.isEmpty(voiceParagraph)){
                                            voiceSentenceService.saveVoiceSentence(voiceParagraph.getPkid(), voiceResultCache);
                                        }else{
                                            log.error("持久化语音句子时未获取到句子所属的段落信息，句子信息：{}", voiceResultCache);
                                        }
                                    }
                                });
                            }
                            websocketMsg = SocketSend.composeSendInfo(null,voiceResultCache.getAsrKey().getMeetingId(),voiceData.getDataMarking(),voiceData.getDataContent());

                        }

                        //需要修改的发言人
                        if(VoiceMarking.asrVoiceprint.name().equals(tags)){
                            VoiceResultCache voiceResultCache = JSONObject.parseObject(voiceData.getDataContent(), VoiceResultCache.class);
                            //持久化结果  //验证是否最终识别结果
                            if(!ObjectUtils.isEmpty(voiceResultCache.getUserId()) ){
                                executorService.execute(() -> {

                                    //获取段落信息
                                    Object voiceParagraphId = cacheService.get(voiceResultCache.getAsrKey().getMac());
                                    if (!ObjectUtils.isEmpty(voiceParagraphId)) {
                                        VoiceParagraph voiceParagraph = new VoiceParagraph();
                                        voiceParagraph.setPkid(String.valueOf(voiceParagraphId));
                                        voiceSentenceService.updateSpeakerForSentence(voiceParagraph, new String[]{voiceResultCache.getMark()}, voiceResultCache.getUserId());
                                    } else {
                                        VoiceParagraph voiceParagraph = voiceParagraphService.getOne(new LambdaQueryWrapperX<VoiceParagraph>()
                                                .eq(VoiceParagraph::getGuid, voiceResultCache.getAsrKey().getVoiceParagraph().getPKID()));
                                        if(!ObjectUtils.isEmpty(voiceParagraph)){
                                            voiceSentenceService.updateSpeakerForSentence(voiceParagraph, new String[]{voiceResultCache.getMark()}, voiceResultCache.getUserId());
                                        }else{
                                            log.error("修改语音句子发言人时未获取到句子所属的段落信息，句子信息：{}", voiceResultCache);
                                        }
                                    }
                                });
                            }
                        }

                        //需要修改的发言人
                        if(VoiceMarking.asrComplete.name().equals(tags)){
                           JSONObject asrResponse = JSONObject.parseObject(voiceData.getDataContent());
                           VoiceParagraph voiceParagraph = voiceParagraphService.getOne(new LambdaQueryWrapperX<VoiceParagraph>()
                                   .eq(VoiceParagraph::getGuid, asrResponse.getString("paragraphId")));
                            if(!ObjectUtils.isEmpty(voiceParagraph)){
                                asrResponse.put("paragraphId",voiceParagraph.getPkid());
                            }
                            voiceData.setDataContent(JSONObject.toJSONString(asrResponse));
                        }

                        if(!isMessageArrivedEarly(messageExt, 5)){
                            /*其他通知*/
                            if(ObjectUtils.isEmpty(websocketMsg)){
                                websocketMsg = SocketSend.composeSendInfo(null,keys,voiceData.getDataMarking(),voiceData.getDataContent());
                            }
                            /*是否存在缓存  todo 目前是通用单个ws模式*/
                            if(ObjectUtils.isEmpty(cacheService.get("ws"))){
                                //获取websocket配置
                                WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfigByMeetingId(keys);

                                if (defaultWebSocketConfig == null) {
                                    return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
                                }
                                // 请求的websocket地址
                                String address = defaultWebSocketConfig.getAddress();
                                // 判断是否开启了内部ip地址配置
                                if (ConstKit.DEFAULT_TYPE_ONE == defaultWebSocketConfig.getIsOpenInternalAddress()) {
                                    // 是开启则获取内部的websocketIP地址
                                    address = defaultWebSocketConfig.getInternalAddress();
                                }
                                cacheService.set("ws",address);
                            }

                            // 通知客户端
//                        SocketSend.sendSimple(String.valueOf(cacheService.get("ws")), websocketMsg);
                            try {
                                if(ObjectUtils.isEmpty(session) || !session.isOpen()){
                                    WebSocketContainer container = ContainerProvider.getWebSocketContainer();
                                    String wsAdder= IUtils.wssConversionWs(String.valueOf(cacheService.get("ws"))).concat("?mac=voiceCustomer").concat(String.valueOf(System.currentTimeMillis())).concat(String.valueOf(Math.random()))
                                            .concat("&time=").concat(String.valueOf(System.currentTimeMillis()));
                                    URI url = URI.create(wsAdder);
                                    //建立连接
                                    session = container.connectToServer(SocketClient.class, url);
                                }
                                //发送消息
                                session.getBasicRemote().sendText(websocketMsg);
                            }catch (Exception e){
                                log.error("发送websocket消息出错，"+e.getCause());
                            }

                        }
                    }
                }catch (Exception e){
                    log.error("消费消息出错："+e.getCause());
                }


                return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
            }
        });

        try {
            defaultMQPushConsumer.start();
        } catch (MQClientException e) {
            log.error("订阅出错："+e.getCause());
        }


    }
    public static boolean isMessageArrivedEarly(MessageExt message, long durationMinutes) {
        long currentTimeMillis = System.currentTimeMillis();
        long messageStoreTimeMillis = message.getStoreTimestamp();
        long thresholdMillis = TimeUnit.MINUTES.toMillis(durationMinutes);

        // 判断消息的存储时间是否早于当前时间的阈值
        return currentTimeMillis - messageStoreTimeMillis >= thresholdMillis;
    }


}
