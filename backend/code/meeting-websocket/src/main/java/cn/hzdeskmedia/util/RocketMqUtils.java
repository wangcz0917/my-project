package cn.hzdeskmedia.util;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class RocketMqUtils {

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    public void pushMessage(String topic, String message){
        rocketMQTemplate.convertAndSend(topic, message);
    }
}
