package com.deskmedia.api.mqtt;

import com.deskmedia.mqtt.Command;
import com.deskmedia.mqtt.MQTTInit;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

/**
 * 项目启动 监听主题
 * @author : yuanlingxiang 2023/3/20 17:00
 * @version : v1.0.0
 */
@Slf4j
//@Component
public class MQTTRun implements ApplicationListener<ContextRefreshedEvent> {

  private static Logger logger = LoggerFactory.getLogger(MQTTRun.class);

  private MQTTInit mqttInit;

  @Autowired
  public MQTTRun(MQTTInit mqttInit) {
    this.mqttInit = mqttInit;
  }

  @Override
  public void onApplicationEvent(ContextRefreshedEvent contextRefreshedEvent) {
    logger.info("--------------------服务启动，查询是否需要连接mqtt服务器--------------------");
    mqttInit.init(Command.MQTT_SYSTEM_NAME);
  }
}


