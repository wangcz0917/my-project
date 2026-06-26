package com.deskmedia.rocketmq.consumer;

import com.deskmedia.enumer.rocketmq.RocketMQTagEnum;
import com.deskmedia.enumer.rocketmq.RocketMQTopicEnum;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQPushConsumerLifecycleListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Slf4j
//@Component
@RocketMQMessageListener(consumerGroup = "meeting_system_customer_group", topic = "")
public class RocketMQCustomerForSlicing implements RocketMQListener<MessageExt>, RocketMQPushConsumerLifecycleListener {

    @Override
    public void onMessage(MessageExt messageExt) {
        String tags = messageExt.getTags();
        String msgBody = new String(messageExt.getBody(), StandardCharsets.UTF_8);
        log.info("来自MQ的推送消息={}", msgBody);
    }


    @SneakyThrows
    @Override
    public void prepareStart(DefaultMQPushConsumer consumer) {
        consumer.subscribe(RocketMQTopicEnum.test.name(), RocketMQTagEnum.test_tag1.name());
    }
}
