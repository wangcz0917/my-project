package cn.hzdeskmedia.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;


/**
 * RedisTemplate配置
 *
 * @author hjh
 */
@Slf4j
@Configuration
public class RedisTemplateConfig {

    @Resource
    private LettuceConnectionFactory lettuceConnectionFactory;

    @Bean
    @ConditionalOnProperty(name = "spring.aggregate.redis.isOpen", havingValue = "true")
    public RedisTemplate<String, Object> redisTemplate() {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate();
        redisTemplate.setConnectionFactory(lettuceConnectionFactory);
        Jackson2JsonRedisSerializer jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer(Object.class);
        ObjectMapper om = new ObjectMapper();
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        jackson2JsonRedisSerializer.setObjectMapper(om);
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
        // key采用String的序列化方式
        redisTemplate.setKeySerializer(stringRedisSerializer);
        // hash的key也采用String的序列化方式
        redisTemplate.setHashKeySerializer(stringRedisSerializer);
        // value序列化方式采用jackson
        redisTemplate.setValueSerializer(stringRedisSerializer);
        // hash的value序列化方式采用jackson
        redisTemplate.setHashValueSerializer(stringRedisSerializer);
        // 设置支持事物
        redisTemplate.setEnableTransactionSupport(Boolean.TRUE);
        redisTemplate.afterPropertiesSet();
        boolean ischeck = false;
//        while (ischeck == false) {
//            try {
//                redisTemplate.opsForValue().get("");
//                ischeck = true;
//            } catch (Exception e) {
//                log.error(e.getMessage());
//                try {
//                    TimeUnit.SECONDS.sleep(5);
//                } catch (Exception e1) {
//                    log.info(e1.getMessage());
//                }
//            }
//        }
        return redisTemplate;
    }
}
