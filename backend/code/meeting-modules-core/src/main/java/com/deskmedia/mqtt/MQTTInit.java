package com.deskmedia.mqtt;

import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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
 * 项目启动 监听主题
 *
 * @author Mr.Qu
 * @since 2020/11/18 0018
 */
@Slf4j
@Component
public class MQTTInit {

  private static final Logger logger = LoggerFactory.getLogger(MQTTInit.class);

  private static String clientId = "Client" + (int) (Math.random() * 100000000);
  @Autowired
  private MQTTUtils mqttUtils;
  @Autowired
  private MQTTCallback mqttCallback;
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
  //开启服务
  public void init(String SystemName) {
    //取系统设置受否开启
    List<ParamConfigSystem> paramConfigSystemList = paramConfigSystemService.findList(Command.PARA_NOS);
    //转map
    Map<String, String> paraConfigItemMap = paramConfigSystemList.stream().collect(Collectors.toMap(ParamConfigSystem::getConfigNo, ParamConfigSystem::getConfigValue));
    //pad主题需要每次连接前重新赋值
    mqttUtils.setPad_topic(paraConfigItemMap.get(Command.MQTT_PAD_TOPICS));
    boolean openSystem = (StringUtils.isNotEmpty(paraConfigItemMap.get(Command.MQTT_OPEN))) && Boolean.parseBoolean(paraConfigItemMap.get(Command.MQTT_OPEN));
    boolean openClient = (StringUtils.isNotEmpty(paraConfigItemMap.get(Command.MQTT_OPEN2))) && Boolean.parseBoolean(paraConfigItemMap.get(Command.MQTT_OPEN2));
    if((openSystem && SystemName.equals(Command.MQTT_SYSTEM_NAME)) || (openClient && SystemName.equals(Command.MQTT_CLIENT_NAME))){
      //静态化clientId
      if(clientId.indexOf(SystemName) == -1) clientId = SystemName+":"+clientId;
      MQTTCallback.setClientId(clientId);
      //连接mqtt服务器
      logger.info("--------------------服务启动，初始化连接mqtt服务器--------------------");
      mqttUtils.connect(paraConfigItemMap.get(Command.MQTT_URL),clientId,
              paraConfigItemMap.get(Command.MQTT_USERNAME), paraConfigItemMap.get(Command.MQTT_PASSWORD),
              paraConfigItemMap.get(Command.MQTT_TOPICS) , mqttCallback);
    }else {
      logger.info("--------------------服务启动，关闭mqtt服务器--------------------");
      mqttUtils.close();
    }
  }
}


