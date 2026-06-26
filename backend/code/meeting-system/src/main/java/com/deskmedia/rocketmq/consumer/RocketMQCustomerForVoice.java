//package com.deskmedia.rocketmq.consumer;
//
//import com.alibaba.fastjson.JSONObject;
//import com.deskmedia.base.ConstKit;
//import com.deskmedia.business.other.service.impl.CacheService;
//import com.deskmedia.business.system.entity.WebSocketConfig;
//import com.deskmedia.business.system.service.WebSocketConfigService;
//import com.deskmedia.business.voice.entity.VoiceParagraph;
//import com.deskmedia.business.voice.service.VoiceParagraphService;
//import com.deskmedia.business.voice.service.VoiceSentenceService;
//import com.deskmedia.dto.message.messagequeue.AsrResponse;
//import com.deskmedia.dto.message.messagequeue.VoiceData;
//import com.deskmedia.dto.message.messagequeue.VoiceResultCache;
//import com.deskmedia.enumer.VoiceAsrResponseCode;
//import com.deskmedia.enumer.VoiceMarking;
//import com.deskmedia.socket.SocketSend;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.common.message.MessageExt;
//import org.apache.rocketmq.spring.annotation.ConsumeMode;
//import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
//import org.apache.rocketmq.spring.core.RocketMQListener;
//import org.springframework.beans.BeanUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//import org.springframework.util.ObjectUtils;
//
//import java.nio.charset.StandardCharsets;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//import java.util.concurrent.TimeUnit;
//
//@Slf4j
//@Component
//@RocketMQMessageListener(consumerGroup = "asrVoiceGroup", topic = "asrVoiceTest",consumeMode = ConsumeMode.ORDERLY)
//public class RocketMQCustomerForVoice implements RocketMQListener<MessageExt> {
//
//    /***
//     * 响应任务线程池
//     */
//    static ExecutorService executorService = Executors.newFixedThreadPool(10);
//
//    @Autowired
//    private VoiceSentenceService voiceSentenceService;
//    @Autowired
//    private VoiceParagraphService voiceParagraphService;
//    @Autowired
//    private CacheService cacheService;
//    @Autowired
//    private WebSocketConfigService webSocketConfigService;
//    @Override
//    public void onMessage(MessageExt messageExt) {
//        String websocketMsg="";
//        String tags = messageExt.getTags();
//        String keys = messageExt.getKeys();
//        String msgBody = new String(messageExt.getBody(), StandardCharsets.UTF_8);
//        log.info("来自MQ的推送消息={}", msgBody);
//        log.info("-------"+tags+"-------"+keys);
//        VoiceData voiceData = JSONObject.parseObject(msgBody, VoiceData.class);
//        /*开关语音识别*/
//        if(VoiceMarking.asrResponse.name().equals(tags) ){
//            AsrResponse asrResponse = JSONObject.parseObject(voiceData.getDataContent(), AsrResponse.class);
//            //创建段落 并在缓存中记录
//            if(VoiceAsrResponseCode.START_SUCCESS.code == asrResponse.getCode()){
//                VoiceParagraph voiceParagraph = voiceParagraphService.createVoiceParagraph(asrResponse.getMeetingId(),asrResponse.getTopicId(),asrResponse.getUserId(),null,null);
//                cacheService.set(asrResponse.getMac(),voiceParagraph.getPkid(),60*60*24);
//            }
//            if(VoiceAsrResponseCode.CLOSE_SUCCESS.code == asrResponse.getCode() ||
//                    VoiceAsrResponseCode.CLOSE_FAIL.code == asrResponse.getCode()){
//                cacheService.del(asrResponse.getMac());
//            }
//            websocketMsg = SocketSend.composeSendInfo(voiceData.getDataMarking(),voiceData.getDataContent(),null,asrResponse.getMeetingId(), new String[]{asrResponse.getUserId()},null);
//
//        }
//        //需要存储的语音识别结果
//        if(VoiceMarking.asrResult.name().equals(tags)){
//            VoiceResultCache voiceResultCache = JSONObject.parseObject(voiceData.getDataContent(), VoiceResultCache.class);
//            //持久化结果  //验证是否最终识别结果
//            if(voiceResultCache.isFinished()) {
//                executorService.execute(() -> {
//
//                    //获取段落信息
//                    Object voiceParagraphId = cacheService.get(voiceResultCache.getAsrKey().getMac());
//                    if (!ObjectUtils.isEmpty(voiceParagraphId)) {
//                        voiceSentenceService.saveVoiceSentence(String.valueOf(voiceParagraphId), voiceResultCache);
//                    } else {
//                        log.error("持久化语音句子时未获取到句子所属的段落信息，句子信息：{}", voiceResultCache);
//                    }
//                });
//            }
//            websocketMsg = SocketSend.composeSendInfo(null,voiceResultCache.getAsrKey().getMeetingId(),voiceData.getDataMarking(),voiceData.getDataContent());
//
//        }
//
//        if(!isMessageArrivedEarly(messageExt, 5)){
//            /*其他通知*/
//            if(ObjectUtils.isEmpty(websocketMsg)){
//                websocketMsg = SocketSend.composeSendInfo(null,keys,voiceData.getDataMarking(),voiceData.getDataContent());
//            }
//            /*是否存在缓存  todo 目前是通用单个ws模式*/
//            if(ObjectUtils.isEmpty(cacheService.get("ws"))){
//                //获取websocket配置
//                WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfigByMeetingId(keys);
//
//                if (defaultWebSocketConfig == null) {
//                    return;
//                }
//                // 请求的websocket地址
//                String address = defaultWebSocketConfig.getAddress();
//                // 判断是否开启了内部ip地址配置
//                if (ConstKit.DEFAULT_TYPE_ONE == defaultWebSocketConfig.getIsOpenInternalAddress()) {
//                    // 是开启则获取内部的websocketIP地址
//                    address = defaultWebSocketConfig.getInternalAddress();
//                }
//                cacheService.set("ws",address);
//            }
//
//            // 通知客户端
//            SocketSend.sendSimple(String.valueOf(cacheService.get("ws")), websocketMsg);
//        }
//    }
//
//    public static boolean isMessageArrivedEarly(MessageExt message, long durationMinutes) {
//        long currentTimeMillis = System.currentTimeMillis();
//        long messageStoreTimeMillis = message.getStoreTimestamp();
//        long thresholdMillis = TimeUnit.MINUTES.toMillis(durationMinutes);
//
//        // 判断消息的存储时间是否早于当前时间的阈值
//        return currentTimeMillis - messageStoreTimeMillis >= thresholdMillis;
//    }
//
//}
