package com.deskmedia.mqtt;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.enumer.IMqttNodeStatusEnum;
import com.deskmedia.business.mqtt.service.IMqttNodeService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class MQTTMessage {

    private static final Logger logger = LoggerFactory.getLogger(MQTTMessage.class);
    @Autowired
    private MQTTUtils mqttUtils;
    @Autowired
    private IMqttNodeService imqttNodeService;

    /**
     * 接收主题信息
     * 消息解密 receiveJson = new String(Base64.decode(receiveJson));
     * @param topic
     * @param receiveJson
     */
    public void receive(String topic, String receiveJson){
        //消息不为空
        if(StringUtils.isNotEmpty(receiveJson)){
            MQTTMessageEntity message = new MQTTMessageEntity(receiveJson);
            //接收到的消息是否是自己发送的
            String cid = mqttUtils.getMqttClient().getClientId();
            boolean isOur = (message.getSenderId() != null && cid.equals(message.getSenderId()))?true:false;
            if(message.getCommand() != null){
                logger.info("收到来自 【{}】 {} 的消息：{}",topic,message.getSenderId(),message.toString());
                //判断当前链接是否是系统连接
                boolean isSystem = (cid.indexOf("SYSTEM")>-1)?true:false;
                //非系统服务，不处理事务
                if(!isSystem){
                    return;
                }
                switch (message.getCommand()){
                    //状态
                    case Command.SYSTEM_STATUS:{
                        JSONObject data = message.findDataObject();
                        imqttNodeService.updateInsertMqttNode(message.getSenderId(),(mqttUtils.isTrue(data,Command.DEFAULT_KYE_RECORD)? IMqttNodeStatusEnum.ONLINE.getCode() : IMqttNodeStatusEnum.OFFLINE.getCode()));
                    }
                }
            }else{
                logger.error("收到来自 【{}】 {} 无指令的消息：{}",topic,message.getSenderId(),receiveJson);
            }
        }else {
            logger.error("收到来自 【{}】 的空消息",topic);
        }
    }

    /**
     * 发送断开的消息
     */
    public String offline(String ClientId){
        //发送断开的命令
        Map<String,Object> map = new HashMap<>();
        map.put(Command.DEFAULT_KYE_RECORD,Command.FALSE);
        //根据传入的ClientId判断是否需要发送相关的信息
        if(StringUtils.isEmpty(ClientId)){
            sendPadData(Command.SYSTEM_STATUS,JSONObject.toJSONString(map));
        }
        MQTTMessageEntity message = new MQTTMessageEntity(MQTTMessageKindsEnum.DATA.value,Command.SYSTEM_STATUS,JSONObject.toJSONString(map),findPAdtopic(),ClientId,Command.COMMON_All);
        return JSONObject.toJSONString(message);
    }
    /**
     * 发送连上的消息
     */
    public void online(){
        //发送连上的命令
        Map<String,Object> map = new HashMap<>();
        map.put(Command.DEFAULT_KYE_RECORD,Command.TRUE);
        sendPadData(Command.SYSTEM_STATUS, JSONObject.toJSONString(map));
    }
    /**
     * 发送pad数据
     * @param command
     * @param sendJsonData
     */
    public void sendPadData(String command,String sendJsonData){
        sendData(findPAdtopic(),command,sendJsonData);
    }
    /**
     * 发送pad消息通知
     */
    public void sendPadMessage(String command,String sendJsonData){
        sendMessage(findPAdtopic(),command,sendJsonData);
    }
    /**
     * 发送pad命令
     */
    public void sendPadCode(String command,String sendJsonData){
        sendCode(findPAdtopic(),command,sendJsonData);
    }
    /**
     * 发送数据
     */
    public void sendData(String topics, String command,String sendJsonData){
        int kinds = MQTTMessageKindsEnum.DATA.value;//默认发送普通数据
        String receiverIds = Command.COMMON_All;//默认所有人
        send(kinds,topics, sendJsonData ,command,receiverIds);
    }
    /**
     * 发送消息通知
     */
    public void sendMessage(String topics, String command,String sendJsonData){
        int kinds = MQTTMessageKindsEnum.MESSAGE.value;//默认发送消息通知
        String receiverIds = Command.COMMON_All;//默认所有人
        send(kinds,topics, sendJsonData ,command,receiverIds);
    }
    /**
     * 发送命令
     */
    public void sendCode(String topics, String command,String sendJsonData){
        int kinds = MQTTMessageKindsEnum.CODE.value;//默认发送命令
        String receiverIds = Command.COMMON_All;//默认所有人
        send(kinds,topics, sendJsonData ,command,receiverIds);
    }
    /**
     * 发送主题信息：基础方法
     * @param kinds 消息类型
     * @param topics 需要通知的主题（逗号分割）
     * @param sendJsonData 发送的json数据
     * @param command 指令
     * @param receiverIds 消息处理人员的mqtt编号（逗号分割）
     */
    public void send(int kinds,String topics, String sendJsonData ,String command, String receiverIds){
        try {
            String[] subs= new String[0];
            if(StringUtils.isNotEmpty(topics)){
                subs = topics.split(",");
            }
            for (int i = 0; i < subs.length; i++) {
                String subsi = subs[i];
                //最后一位让指定所有子主题
                if(subsi.endsWith("?") || subsi.endsWith("#")){
                    throw new Exception("禁止发送对象是模糊的主题！");
                }else {
                    String cid;
                    try {
                        cid = mqttUtils.getMqttClient().getClientId();
                    }catch (Exception e){
                        throw new Exception("未获取到接入端信息，无法发送消息！");
                    }
                    MQTTMessageEntity message = new MQTTMessageEntity(kinds,command,sendJsonData,subsi,cid,receiverIds);
                    mqttUtils.pub(topics,message.toString());
                }
            }
        } catch (Exception e) {
            //发送结果也发给后台（sendJson中的返回接口路径）
            logger.error("发送 " + topics + " 的消息失败：{}", e.getMessage());
        }
    }
    //获取pad主题
    public String findPAdtopic(){
        return mqttUtils.findPAdtopic();
    }
}
