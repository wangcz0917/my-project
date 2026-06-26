package cn.hzdeskmedia.config;

import cn.hzdeskmedia.config.properties.RedisProperties;
import cn.hzdeskmedia.config.websocket.WebSocketEndpoint;
import cn.hzdeskmedia.redis.RedisConstant;
import cn.hzdeskmedia.redis.RedisSubscribe;
import cn.hzdeskmedia.util.RedisUtils;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.lettuce.core.*;
import io.lettuce.core.cluster.ClusterClientOptions;
import io.lettuce.core.cluster.ClusterTopologyRefreshOptions;
import io.lettuce.core.cluster.RedisClusterClient;
import io.lettuce.core.resource.ClientResources;
import io.lettuce.core.resource.DefaultClientResources;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.*;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionProvider;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.*;

/**
 * redis配置类
 *
 * @author hjh
 */
@Slf4j
@Configuration
@ConfigurationProperties(prefix = "spring.redis.cluster")
public class RedisConfig {

    @Resource
    private RedisProperties redisProperties;

    /**
     * 注册LettuceConnectionFactory连接工厂
     */
    @Bean
    @ConditionalOnProperty(name = "spring.aggregate.redis.isOpen", havingValue = "true")
    public LettuceConnectionFactory lettuceConnectionFactory() {
        log.info("creating LettuceConnectionFactory");
        GenericObjectPoolConfig genericObjectPoolConfig = new GenericObjectPoolConfig();
        genericObjectPoolConfig.setMaxIdle(redisProperties.getLettuce().getPool().getMaxIdle());
        genericObjectPoolConfig.setMinIdle(redisProperties.getLettuce().getPool().getMinIdle());
        genericObjectPoolConfig.setMaxTotal(redisProperties.getLettuce().getPool().getMaxActive());
        genericObjectPoolConfig.setMaxWait(Duration.ofMillis(redisProperties.getLettuce().getPool().getMaxWait()));
        ClientOptions clientOptions = ClientOptions.builder().autoReconnect(true).build();
        LettucePoolingClientConfiguration lettuceClientConfiguration = LettucePoolingClientConfiguration.builder()
                .poolConfig(genericObjectPoolConfig)
                .clientOptions(clientOptions)
                .build();
        LettuceConnectionFactory factory;
        if (redisProperties.getMode().equals("cluster")) {
            //开启 自适应集群拓扑刷新和周期拓扑刷新
            ClusterTopologyRefreshOptions clusterTopologyRefreshOptions = ClusterTopologyRefreshOptions.builder()
                    // 开启自适应刷新,自适应刷新不开启,Redis集群变更时将会导致连接异常
                    .enableAdaptiveRefreshTrigger(ClusterTopologyRefreshOptions.RefreshTrigger.ASK_REDIRECT)
                    // 自适应刷新超时时间默认关闭,开启后时间为30秒
                    .adaptiveRefreshTriggersTimeout(Duration.ofSeconds(15))
                    // 默认关闭开启后时间为60秒 ClusterTopologyRefreshOptions.DEFAULT_REFRESH_PERIOD 60 .enablePeriodicRefresh(Duration.ofSeconds(2)) = .enablePeriodicRefresh().refreshPeriod(Duration.ofSeconds(2))
                    .enablePeriodicRefresh(Duration.ofSeconds(15))
                    .build();

            // https://github.com/lettuce-io/lettuce-core/wiki/Client-Options
            clientOptions = ClusterClientOptions.builder()
                    .topologyRefreshOptions(clusterTopologyRefreshOptions)
                    .disconnectedBehavior(ClientOptions.DisconnectedBehavior.REJECT_COMMANDS)
                    .autoReconnect(true)
                    .socketOptions(SocketOptions.builder().keepAlive(true).build())
                    // 取消校验集群节点的成员关系
                    .validateClusterNodeMembership(false)
                    .build();

            LettuceClientConfiguration clientConfig = LettucePoolingClientConfiguration.builder()
                    .poolConfig(genericObjectPoolConfig)
                    .readFrom(ReadFrom.MASTER_PREFERRED)
                    .clientOptions(clientOptions)
                    //默认RedisURI.DEFAULT_TIMEOUT 60
                    .commandTimeout(Duration.ofSeconds(15))
                    .build();

            RedisClusterConfiguration clusterConfiguration = new RedisClusterConfiguration(redisProperties.getCluster().getNodes());
            if (StringUtils.isNotBlank(redisProperties.getPassword())) {
                clusterConfiguration.setPassword(RedisPassword.of(redisProperties.getPassword().toCharArray()));
            }
            factory = new LettuceConnectionFactory(clusterConfiguration, clientConfig);
        } else if (redisProperties.getMode().equals("sentinel")) {
            RedisSentinelConfiguration redisSentinelConfiguration = new RedisSentinelConfiguration(redisProperties.getSentinel().getMaster(), new HashSet<>(redisProperties.getSentinel().getNodes()));
            redisSentinelConfiguration.setDatabase(redisProperties.getDatabase());
            if (StringUtils.isNotBlank(redisProperties.getPassword())) {
                redisSentinelConfiguration.setPassword(RedisPassword.of(redisProperties.getPassword().toCharArray()));
            }
            factory = new LettuceConnectionFactory(redisSentinelConfiguration, lettuceClientConfiguration);
        } else {
            RedisStandaloneConfiguration standaloneConfiguration = new RedisStandaloneConfiguration();
            standaloneConfiguration.setDatabase(redisProperties.getDatabase());
            standaloneConfiguration.setHostName(redisProperties.getHost());
            standaloneConfiguration.setPort(redisProperties.getPort());
            if (StringUtils.isNotBlank(redisProperties.getPassword())) {
                standaloneConfiguration.setPassword(RedisPassword.of(redisProperties.getPassword().toCharArray()));
            }
            factory = new LettuceConnectionFactory(standaloneConfiguration, lettuceClientConfiguration);
        }
        factory.setShareNativeConnection(false);
        factory.afterPropertiesSet();
        // 重置底层共享连接, 在接下来的访问时初始化
        factory.resetConnection();

        return factory;
    }
}
