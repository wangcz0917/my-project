package com.deskmedia.mqtt;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 消息存储实体类
 */
public class MQTTMessageEntity {

    //消息类型
    private Integer kinds;
    //发送方账号
    private String senderId;
    //接收方账号,逗号分隔
    private String receiverIds;
    //发送给哪些主题,逗号分隔
    private String mqTopics;
    //指令名称
    private String command;
    //数据,json
    private String data;

    MQTTMessageEntity(){}

    //初始化1
    MQTTMessageEntity(String JsonData){
        if(StringUtils.isNotEmpty(JsonData)){
            MQTTMessageEntity entity;
            try {
                entity = JSONObject.parseObject(JsonData, MQTTMessageEntity.class);
            }catch (Exception e){
                //数据不能转换为data
                Map<String,String> map = new HashMap<>();
                map.put("data",JsonData);
                entity = JSONObject.parseObject(JSONObject.toJSONString(map), MQTTMessageEntity.class);
            }
            setKinds(entity.getKinds());
            setCommand(entity.getCommand());
            setData(entity.getData());
            setSenderId(entity.getSenderId());
            setReceiverIds(entity.getReceiverIds());
            setMqTopics(entity.getMqTopics());
        }
    }

    //初始化2
    MQTTMessageEntity(int kinds,String command,String data,String mqTopics,String senderId,String receiverIds){
        setKinds(kinds);
        setCommand(command);
        setData(data);
        setSenderId(senderId);
        setReceiverIds(receiverIds);
        setMqTopics(mqTopics);
    }

    public void setKinds(Integer kinds) {
        this.kinds = kinds;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public void setReceiverIds(String receiverIds) {
        this.receiverIds = receiverIds;
    }

    public void setMqTopics(String mqTopics) {
        this.mqTopics = mqTopics;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public void setData(String data) {
        this.data = data;
    }


    public Integer getKinds() {
        return kinds;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getReceiverIds() {
        return receiverIds;
    }

    public String[] findReceiverIdsArray() {
        if(StringUtils.isNotEmpty(this.receiverIds)){
            return this.receiverIds.split(",");
        }else {
            return new String[]{};
        }
    }

    public String getMqTopics() {
        return mqTopics;
    }

    public String[] findMqTopicsArray() {
        if(StringUtils.isNotEmpty(this.mqTopics)){
            return this.mqTopics.split(",");
        }else {
            return new String[]{};
        }
    }

    public String getCommand() {
        return command;
    }

    public String getData() {
        return data;
    }

    public JSONObject findDataObject() {
        if(StringUtils.isNotEmpty(this.data)){
            try {
                return JSONObject.parseObject(this.data);
            }catch (Exception e){
                return new JSONObject();
            }
        }else {
            return new JSONObject();
        }
    }

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
