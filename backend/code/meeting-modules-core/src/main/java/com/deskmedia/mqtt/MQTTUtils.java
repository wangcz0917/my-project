package com.deskmedia.mqtt;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.net.UnknownHostException;
import java.util.concurrent.*;

/**
 * MQTT工具类操作
 *
 * @author Mr.Qu
 * @since  2020/11/18
 */
@Slf4j
@Component
public class MQTTUtils {

  private static Logger logger = LoggerFactory.getLogger(MQTTUtils.class);

  private static ConcurrentHashMap<String, ExecutorService> causeScheduleMap = new ConcurrentHashMap<>();
  //不用@Autowired
  private MqttClient mqttClient;
  @Autowired
  private MQTTMessage mqttMessage;

  //记录pad主题
  private String pad_topic;

  public String getPad_topic() {
    return pad_topic;
  }

  public void setPad_topic(String pad_topic) {
    this.pad_topic = pad_topic;
  }

  public MqttClient getMqttClient() {
    return mqttClient;
  }

  public void setMqttClient(MqttClient mqttClient) {
    this.mqttClient = mqttClient;
  }

  /**
   * 客户端connect连接mqtt服务器
   *
   * @param username 用户名
   * @param password 密码
   * @param mqttCallback 回调函数
   **/
  public void connect(String url,String clientId,String username, String password,String topics,MqttCallback mqttCallback){
    try {
      //连接前，先断开连接
      close();
      logger.info("--------------------开始连接mqtt服务器--------------------");
      MqttConnectOptions options = mqttConnectOptions(url,clientId,username, password);
      mqttClient.setCallback(mqttCallback);
      mqttClient.connect(options);
      logger.info("--------------------连接mqtt服务器成功--------------------");
      String[] subs= new String[0];
      if(StringUtils.isNotEmpty(topics)){
        subs = topics.split(",");
      }
      //批量订阅主题
      for (int i = 0; i < subs.length; i++) {
        String subsi = subs[i];
        //最后一位让指定所有子主题
        if(subsi.endsWith("?")){
          subsi = subsi.substring(0,subsi.length()-1);
          if(subsi.endsWith("/")){
            subsi = subsi.substring(0,subsi.length()-1);
          }
          sub(subsi + "/#");
        }else {
          sub(subsi);
        }
      }
      //订阅后发送连上的消息
      mqttMessage.online();
    } catch (Exception e) {
      reconnect(url,clientId,username, password,topics,mqttCallback,e.getCause());
    }
  }

  //报错后重连
  public void reconnect(String url,String clientId,String username, String password,String topics, MqttCallback mqttCallback,Throwable cause) {
    //参数IP错误
    if (cause instanceof UnknownHostException) {
      logger.error("连接失败，服务器HOST有误：{}",cause.toString());
      cause.printStackTrace();
    } else if(cause instanceof NullPointerException){
      logger.error("连接失败，数据有误：{}",cause.toString());
      cause.printStackTrace();
    } else if(cause instanceof JSONException){//com.alibaba.fastjson.JSONException
      logger.error("连接失败，数据有误：{}",cause.toString());
      cause.printStackTrace();
    } else {
      logger.error("--------------------准备重连mqtt服务器--------------------{}",cause.toString());
      ExecutorService scheduleOld = causeScheduleMap.get("cause");
      if (scheduleOld != null) {
        scheduleOld.shutdownNow();
        causeScheduleMap.remove("cause");
      }
      //设置倒计时
      ScheduledExecutorService schedule = Executors.newSingleThreadScheduledExecutor();
      schedule.schedule(() -> {
        //重连
        connect(url,clientId,username, password,topics,mqttCallback);
      }, 5, TimeUnit.SECONDS);
      causeScheduleMap.put("cause",schedule);
    }
  }

  /**
   * 获取堆栈信息
   * @param throwable
   * @return
   */
  public static String getStackTrace(Throwable throwable){
    StringWriter sw = new StringWriter();
    try (PrintWriter pw = new PrintWriter(sw)) {
      throwable.printStackTrace(pw);
      return sw.toString();
    }
  }

  /**
   * MQTT连接参数设置
   */
  private MqttConnectOptions mqttConnectOptions(String url,String clientId,String userName, String passWord) throws MqttException {
    mqttClient = new MqttClient(url, clientId, new MemoryPersistence());
    MqttConnectOptions options = new MqttConnectOptions();
    options.setUserName(userName);
    options.setPassword(passWord.toCharArray());
    // 设置超时时间 默认：30
    options.setConnectionTimeout(10);
    options.setAutomaticReconnect(false);//默认：false
    options.setCleanSession(true);//默认：true
    // 设置会话心跳时间 默认：60
    options.setKeepAliveInterval(20);
    // 默认遗嘱消息级别为一级，且不保留
    options.setWill(findPAdtopic(),mqttMessage.offline(clientId).getBytes(),1,false);
    return options;
  }

  /**
   * 断开服务器链接
   */
  public void close() {
    logger.error("--------------------开始断开mqtt服务器--------------------");
    try {
      //发送断开的消息
      mqttMessage.offline(null);
      if(mqttClient != null){
        mqttClient.disconnect();
        mqttClient.close();
      }
    }catch (Exception e){
      logger.error("--------------------断开mqtt服务器失败--------------------{}",e.toString());
    }
  }

  /**
   * 向某个主题发布消息 默认qos：1
   */
  public void pub(String topic, String msg) throws MqttException, UnsupportedEncodingException {
    pub(topic,msg,1);
  }

  /**
   * 向某个主题发布消息
   *
   * @param topic: 发布的主题
   * @param msg: 发布的消息
   * @param qos: 消息质量    Qos：0、1、2
   */
  public void pub(String topic, String msg, int qos) throws MqttException, UnsupportedEncodingException {
    MqttMessage mqttMessage = new MqttMessage();
    mqttMessage.setQos(qos);
    mqttMessage.setPayload(msg.getBytes("UTF-8"));
    MqttTopic mqttTopic = mqttClient.getTopic(topic);
    MqttDeliveryToken token = mqttTopic.publish(mqttMessage);
    token.waitForCompletion();
  }

  /**
   * 订阅某一个主题 ，此方法默认的的Qos等级为：1
   *
   * @param topic 主题
   */
  public void sub(String topic) throws MqttException {
    mqttClient.subscribe(topic);
  }

  /**
   * 订阅某一个主题，可携带Qos
   *
   * @param topic 所要订阅的主题
   * @param qos 消息质量：0、1、2
   */
  public void sub(String topic, int qos) throws MqttException {
    mqttClient.subscribe(topic, qos);
  }

  //JSONObject字段是否是true
  public static boolean isTrue(JSONObject data,String key){
    //boolean类型字符串
    if(data.getString(Command.DEFAULT_KYE_RECORD) != null && data.getString(Command.DEFAULT_KYE_RECORD).equals(Command.TRUE)){
      return true;
    }else {
      return false;
    }
  }
  //获取pad主题
  public String findPAdtopic(){
    return getPad_topic();
  }
}
