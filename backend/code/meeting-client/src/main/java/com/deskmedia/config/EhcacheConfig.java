package com.deskmedia.config;

import com.deskmedia.auth.AuthInfo;
import com.deskmedia.base.ConstKit;
import org.ehcache.CacheManager;
import org.ehcache.config.CacheConfiguration;
import org.ehcache.config.builders.CacheConfigurationBuilder;
import org.ehcache.config.builders.CacheManagerBuilder;
import org.ehcache.config.builders.ResourcePoolsBuilder;
import org.ehcache.config.units.EntryUnit;
import org.ehcache.config.units.MemoryUnit;
import org.ehcache.expiry.Duration;
import org.ehcache.expiry.Expirations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;


@Configuration
public class EhcacheConfig {

    @Bean
    public CacheManager cacheManager() {

        // 配置默认缓存属性
        CacheConfiguration<String, AuthInfo> cacheConfiguration = CacheConfigurationBuilder.newCacheConfigurationBuilder(
                // 缓存数据K和V的数值类型
                // 在ehcache3.3中必须指定缓存键值类型,如果使用中类型与配置的不同,会报类转换异常
                String.class, AuthInfo.class,
                ResourcePoolsBuilder.newResourcePoolsBuilder()
                        //设置缓存堆容纳元素个数(JVM内存空间)超出个数后会存到offheap中
                        .heap(100L, EntryUnit.ENTRIES)
                        //设置堆外储存大小(内存存储) 超出offheap的大小会淘汰规则被淘汰
                        .offheap(10L, MemoryUnit.MB)

        ).withExpiry(
                //设置缓存距离上次访问24小时后自动过期
                Expirations.timeToIdleExpiration(Duration.of(24, TimeUnit.HOURS))
        ).build();




        // 配置默认缓存属性
        CacheConfiguration<String, String> cacheConfigurationFile = CacheConfigurationBuilder.newCacheConfigurationBuilder(
                // 缓存数据K和V的数值类型
                // 在ehcache3.3中必须指定缓存键值类型,如果使用中类型与配置的不同,会报类转换异常
                String.class, String.class,
                ResourcePoolsBuilder.newResourcePoolsBuilder()
                        //设置缓存堆容纳元素个数(JVM内存空间)超出个数后会存到offheap中
                        //设置堆外储存大小(内存存储) 超出offheap的大小会淘汰规则被淘汰
                        .offheap(100L, MemoryUnit.MB)

        ).withExpiry(
                //设置缓存距离上次访问24小时后自动过期
                Expirations.timeToIdleExpiration(Duration.of(24, TimeUnit.HOURS))
        ).build();


        // 配置默认缓存属性
        CacheConfiguration<String, String> cacheConfigurationVerifyCode = CacheConfigurationBuilder.newCacheConfigurationBuilder(
                // 缓存数据K和V的数值类型
                // 在ehcache3.3中必须指定缓存键值类型,如果使用中类型与配置的不同,会报类转换异常
                String.class, String.class,
                ResourcePoolsBuilder.newResourcePoolsBuilder()
                        //设置缓存堆容纳元素个数(JVM内存空间)超出个数后会存到offheap中
                        //设置堆外储存大小(内存存储) 超出offheap的大小会淘汰规则被淘汰
                        .offheap(30L, MemoryUnit.MB)

        ).withExpiry(
                //设置缓存距离上次访问5分钟后自动过期
                Expirations.timeToLiveExpiration(Duration.of(5, TimeUnit.MINUTES))
        ).build();

        // CacheManager管理缓存
        CacheManager cacheManager = CacheManagerBuilder.newCacheManagerBuilder()
                // 设置一个默认缓存配置
                .withCache(ConstKit.EHCACHE_AUTH_NAME, cacheConfiguration)
                .withCache(ConstKit.EHCACHE_SAVE_FILE, cacheConfigurationFile)
                .withCache(ConstKit.EHCACHE_VERIFY_CODE, cacheConfigurationVerifyCode)
                //创建之后立即初始化
                .build(true);
        return cacheManager;
    }

}
