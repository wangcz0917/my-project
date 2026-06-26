package cn.hzdeskmedia.config;

import cn.hzdeskmedia.config.websocket.WebSocketEndpoint;
import cn.hzdeskmedia.redis.RedisConstant;
import cn.hzdeskmedia.redis.RedisSubscribe;
import cn.hzdeskmedia.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;

import javax.annotation.Resource;

/**
 * redis消息订阅配置类
 *
 * @author hjh
 */
@Slf4j
@Configuration
public class RedisMessageListenerConfig {

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private LettuceConnectionFactory lettuceConnectionFactory;

    @Bean
    @ConditionalOnProperty(name = "spring.aggregate.redis.isOpen", havingValue = "true")
    RedisMessageListenerContainer container(MessageListenerAdapter listenerAdapter) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(lettuceConnectionFactory);
        // 服务器启动之后获取之前的通道与现在的通道名称
//        new WebSocketEndpoint().prepareChannelName();
        // 服务器重启之后清除之前的Redis对应的通道数据
//        redisUtils.clearBeforeRedisChannelData();
        log.info(String.format("服务器进行redis订阅subscribe redis, channel %s, thread will be blocked", RedisConstant.CHANNEL));
        // 存放当前服务器的通道数据
//        redisUtils.sSet(RedisConstant.CHANNEL, WebSocketEndpoint.getCurrentNowChannelName());
        //这里将channel的订阅者添加到container中，并指定要消费的channel
        container.addMessageListener(listenerAdapter, new PatternTopic(RedisConstant.CHANNEL));
        return container;
    }

    @Bean
    public MessageListenerAdapter listenerAdapter(RedisSubscribe receiver) {
        return new MessageListenerAdapter(receiver, "receiveMessage");
    }

    @Bean
    public RedisSubscribe redisSubscribe() {
        return new RedisSubscribe();
    }
}
