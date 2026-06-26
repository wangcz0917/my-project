package com.deskmedia.thread;


import com.alibaba.ttl.TtlRunnable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Created with IntelliJ IDEA.
 * Description: 线程池配置
 * @Author:chenjiacheng
 * @Date:2019/3/7 10:30
 */
@Configuration
public class ThreadPoolConfig {

    /**
     * 公共线程池
     * @return org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
     * @author chenjc
     * @date 20/6/2024 17:30
     */
    @Bean("commonThreadPool")
    public ThreadPoolTaskExecutor commonThreadPool(){

        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        //核心线程池大小
        threadPoolTaskExecutor.setCorePoolSize(10);
        //空余线程存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(30);
        //设置队列大小
        threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);
        //设置阿里巴巴线程包装类，用于处理ThreadLocal父子线程间数据不更新问题
        threadPoolTaskExecutor.setTaskDecorator(TtlRunnable::get);
        return threadPoolTaskExecutor;

    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 创建切图专用线程池
     * @Author:chenjiacheng
     * @Date:2019/3/7 10:27
     */
    @Bean("slicingThreadPool")
    public ThreadPoolTaskExecutor slicingThreadPool(){

        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        //核心线程池大小
        threadPoolTaskExecutor.setCorePoolSize(5);
        //空余线程存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(0);
        //设置队列大小
        threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);
        //设置阿里巴巴线程包装类，用于处理ThreadLocal父子线程间数据不更新问题
        threadPoolTaskExecutor.setTaskDecorator(TtlRunnable::get);
        return threadPoolTaskExecutor;

    }


    /**
     * es数据同步线程池
     * @return org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
     * @author chenjc
     * @date 2024/2/22 15:25
     */
    @Bean("esDataSyncThreadPool")
    public ThreadPoolTaskExecutor esDataSyncThreadPool(){

        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        //核心线程池大小
        threadPoolTaskExecutor.setCorePoolSize(5);
        //空余线程存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(60);
        //设置队列大小
        threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);
        //设置阿里巴巴线程包装类，用于处理ThreadLocal父子线程间数据不更新问题
        threadPoolTaskExecutor.setTaskDecorator(TtlRunnable::get);
        return threadPoolTaskExecutor;

    }

    /**
     * 发送websocket线程池
     * @return org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
     * @author chenjc
     * @date 2024/2/22 15:25
     */
    @Bean("websocketSendThreadPool")
    public ThreadPoolTaskExecutor websocketSendThreadPool(){

        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        //核心线程池大小
        threadPoolTaskExecutor.setCorePoolSize(10);
        //空余线程存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(30);
        //设置队列大小
        threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);
        //设置阿里巴巴线程包装类，用于处理ThreadLocal父子线程间数据不更新问题
        threadPoolTaskExecutor.setTaskDecorator(TtlRunnable::get);
        return threadPoolTaskExecutor;

    }

}
