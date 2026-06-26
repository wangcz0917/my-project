package com.deskmedia.mqtt;

import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * MQTT回调函数
 *
 * @author Mr.Qu
 * @since 2020/11/18
 */
@Slf4j
@Component
public class MQTTCallback implements MqttCallback {

  private static final Logger logger = LoggerFactory.getLogger(MQTTCallback.class);

  private static String clientId = "Client" + (int) (Math.random() * 100000000);
  @Autowired
  private MQTTUtils mqttUtils;
  @Autowired
  private MQTTMessage mqttMessage;
  @Autowired
  private ParamConfigSystemService paramConfigSystemService;

  static {
    try {
      //本机host设置连接名称
      InetAddress addr = InetAddress.getLocalHost();
      clientId = addr.getHostAddress();
    } catch (UnknownHostException e) {
      logger.info("--------------------获取本机host失败！--------------------");
    }
  }

  /**
   * MQTT 断开连接会执行此方法
   */
  @Override
  public void connectionLost(Throwable cause) {
    logger.info("--------------------通知重连mqtt服务器--------------------:{}",cause.getMessage());
    //取系统设置受否开启
    List<ParamConfigSystem> paramConfigSystemList = paramConfigSystemService.findList(Command.PARA_NOS);
    //转map
    Map<String, String> paraConfigItemMap = paramConfigSystemList.stream().collect(Collectors.toMap(ParamConfigSystem::getConfigNo, ParamConfigSystem::getConfigValue));
    boolean openSystem = (StringUtils.isNotEmpty(paraConfigItemMap.get(Command.MQTT_OPEN))) && Boolean.parseBoolean(paraConfigItemMap.get(Command.MQTT_OPEN));
    boolean openClient = (StringUtils.isNotEmpty(paraConfigItemMap.get(Command.MQTT_OPEN2))) && Boolean.parseBoolean(paraConfigItemMap.get(Command.MQTT_OPEN2));
    if((openSystem && clientId.indexOf(Command.MQTT_SYSTEM_NAME)>-1) || (openClient && clientId.indexOf(Command.MQTT_CLIENT_NAME)>-1)){
      //重连
      mqttUtils.reconnect(paraConfigItemMap.get(Command.MQTT_URL),clientId,
              paraConfigItemMap.get(Command.MQTT_USERNAME), paraConfigItemMap.get(Command.MQTT_PASSWORD),
              paraConfigItemMap.get(Command.MQTT_TOPICS), this,cause);
    }
  }

  /**
   * publish发布成功后会执行到这里
   */
  @Override
  public void deliveryComplete(IMqttDeliveryToken token) {
    //logger.info("发布消息成功");
  }

  /**
   * subscribe订阅后得到的消息会执行到这里
   */
  @Override
  public void messageArrived(String topic, MqttMessage message) {
    //全部try，不能报错
    try {
      //此处可以将订阅得到的消息进行业务处理、数据存储
      String reportDataStr = new String(message.getPayload());
      mqttMessage.receive(topic,reportDataStr);
    }catch (Exception e){
      logger.info("--------------------处理mqtt发送的消息失败--------------------:{}",e.getMessage());
    }
  }

  public static String getClientId() {
    return clientId;
  }

  public static void setClientId(String clientId) {
    MQTTCallback.clientId = clientId;
  }
}
