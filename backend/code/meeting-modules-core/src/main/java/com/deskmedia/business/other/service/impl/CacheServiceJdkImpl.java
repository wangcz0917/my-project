package com.deskmedia.business.other.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * jdk 缓存实现，不配置默认启动
 *
 * @author Jun -> 2019-11-8 13:40
 * @version 1.0.0
 */
@ConditionalOnExpression("!'${spring.cache.type:caffeine}'.equals('redis')")
@Service
@Slf4j
public class CacheServiceJdkImpl implements CacheService {

    /**
     * 键值对集合
     *
     * @since 1.0
     */
    private final Map<String, Entity> map = new HashMap<>();

    /**
     * 定时器线程池，用于清除过期缓存
     *
     * @since 1.0
     */
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    /**
     * 添加缓存
     *
     * @param key  键
     * @param data 值
     * @since 1.0
     */
    @Override
    public synchronized void set(@NotNull String key, Object data) {
        set(key, data, 0);
    }

    /**
     * 添加缓存
     *
     * @param key    键
     * @param data   值
     * @param seconds 过期时间，单位：秒， 0表示无限长
     * @since 1.0
     */
    @Override
    public synchronized void set(@NotNull String key, Object data, long seconds) {
        //清除原键值对
        del(key);
        //设置过期时间
        if (seconds > 0) {
            Future future = executor.schedule(() -> {
                //过期后清除该键值对
                synchronized (CacheServiceJdkImpl.class) {
                    map.remove(key);
                    log.debug("缓存清除机制启动，清除key：{}。", key);
                }
            }, seconds, TimeUnit.SECONDS);
            map.put(key, new Entity(data, future));
        } else {
            //不设置过期时间
            map.put(key, new Entity(data, null));
        }
    }

    /**
     * 获取缓存
     *
     * @param key 键
     * @return : 缓存对象
     * @since 1.0
     */
    @Override
    public synchronized Object get(@NotNull String key) {
        Entity entity = map.get(key);
        return entity == null ? null : entity.getValue();
    }

    /**
     * 获取缓存
     *
     * @param key 键
     *            * @param clazz 值类型
     * @return :
     * @since 1.0
     */
    @Override
    public synchronized <T> T get(@NotNull String key, @NotNull Class<T> clz) {
        return clz.cast(get(key));
    }

    /**
     * 清除缓存
     *
     * @param key : key
     * @return : 获取的值
     * @since 1.0
     */
    @Override
    public synchronized Object del(@NotNull String key) {
        //清除原缓存数据
        Entity entity = map.remove(key);
        if (entity == null) {
            return null;
        }
        //清除原键值对定时器
        Future future = entity.getFuture();
        if (future != null) {
            future.cancel(true);
        }
        return entity.getValue();
    }

    /**
     * 清除缓存
     *
     * @param keys : keys
     * @since 1.0
     */
    @Override
    public synchronized void del(@NotNull String... keys) {
        for (String key : keys) {
            Entity entity = map.remove(key);
            //清除原键值对定时器
            Future future = entity.getFuture();
            if (entity.getFuture() != null) {
                future.cancel(true);
            }
        }
    }

    /**
     * 查询缓存的键值对数量
     *
     * @return : size
     * @since 1.0
     */
    @Override
    public synchronized int size() {
        return map.size();
    }

    @Override
    public boolean hasKey(String key) {
        return map.containsKey(key);
    }

    /**
     * 缓存实体类
     *
     * @since 1.0
     */
    private static class Entity {
        //键值对的value
        private Object value;
        //定时器Future
        private Future future;

        Entity(Object value, Future future) {
            this.value = value;
            this.future = future;
        }

        /**
         * 获取值
         *
         * @return :
         */
        public Object getValue() {
            return value;
        }

        /**
         * 获取Future对象
         *
         * @return :
         */
        Future getFuture() {
            return future;
        }
    }

}
