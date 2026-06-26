package com.slicing.thread;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Created with IntelliJ IDEA.
 * Description: 线程池配置
 * @Author:chenjiacheng
 * @Date:2019/3/7 10:30
 */
@Configuration
public class ThreadPoolConfig {


    @Value("${slicing.core.number}")
    private Integer slicingCoreNumber;
    @Value("${thread.pool.number.convert-pdf}")
    private Integer threadPoolNumberConvertPdf;




    /**
     * Created with IntelliJ IDEA.
     * Description: 创建切图专用线程池
     * @Author:chenjiacheng
     * @Date:2019/3/7 10:27
     */
    @Bean("convertPdfThreadPool")
    public ThreadPoolTaskExecutor convertPdfThreadPool(){

        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        //核心线程池大小
        threadPoolTaskExecutor.setCorePoolSize(threadPoolNumberConvertPdf);
        //最大线程池大小
        threadPoolTaskExecutor.setMaxPoolSize(threadPoolNumberConvertPdf);
        //空余线程存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(60);
        //设置队列大小
        threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);

        return threadPoolTaskExecutor;

    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 创建切图专用线程池
     * @Author:chenjiacheng
     * @Date:2019/3/7 10:27
     */
    @Bean("convertHTMLThreadPool")
    public ThreadPoolTaskExecutor convertHTMLThreadPool(){

        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        //核心线程池大小
        threadPoolTaskExecutor.setCorePoolSize(1);
        //最大线程池大小
        threadPoolTaskExecutor.setMaxPoolSize(Integer.MAX_VALUE);
        //空余线程存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(60);
        //设置队列大小
        threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);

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
        threadPoolTaskExecutor.setCorePoolSize(slicingCoreNumber);
        //最大线程池大小
        threadPoolTaskExecutor.setMaxPoolSize(Integer.MAX_VALUE);
        //空余线程存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(60);
        //设置队列大小
        threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);

        return threadPoolTaskExecutor;

    }

    /**
     * CAD文件单个线程池
     * @param
     * @return org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
     * @author yangaodi
     * @date 2020/9/28
     */
    @Bean("slicingCadThreadPool")
    public ThreadPoolTaskExecutor slicingCadThreadPool(){

        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        //核心线程池大小
        threadPoolTaskExecutor.setCorePoolSize(1);
        //最大线程池大小
        threadPoolTaskExecutor.setMaxPoolSize(1);
        //空余线程存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(60);
        //设置队列大小
        threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);

        return threadPoolTaskExecutor;

    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 创建切图结果回调专用线程池
     * @Author:chenjiacheng
     * @Date:2019/3/7 10:27
     */
    @Bean("callbackThreadPool")
    public ThreadPoolTaskExecutor callbackThreadPool(){

        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        //核心线程池大小
        threadPoolTaskExecutor.setCorePoolSize(3);
        //最大线程池大小
        threadPoolTaskExecutor.setMaxPoolSize(Integer.MAX_VALUE);
        //空余线程存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(0);
        //设置队列大小
        threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);

        return threadPoolTaskExecutor;
    }

    /**
     * 文件解密线程池
     * @return org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
     * @author chenjc
     * @date 2025-03-05 14:26
     */
    @Bean("decryptFileThreadPool")
    public ThreadPoolTaskExecutor decryptFileThreadPool(){

        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        //核心线程池大小
        threadPoolTaskExecutor.setCorePoolSize(2);
        //最大线程池大小
        threadPoolTaskExecutor.setMaxPoolSize(Integer.MAX_VALUE);
        //空余线程存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(60);
        //设置队列大小
        threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);

        return threadPoolTaskExecutor;

    }

    /**
     * 文件加密线程池
     * @return org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
     * @author chenjc
     * @date 2025-03-05 14:26
     */
    @Bean("encryptFileThreadPool")
    public ThreadPoolTaskExecutor encryptFileThreadPool(){

        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        //核心线程池大小
        threadPoolTaskExecutor.setCorePoolSize(2);
        //最大线程池大小
        threadPoolTaskExecutor.setMaxPoolSize(Integer.MAX_VALUE);
        //空余线程存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(60);
        //设置队列大小
        threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);

        return threadPoolTaskExecutor;

    }


    /**
     * 文件密码检查线程池
     * @return org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
     * @author chenjc
     * @date 2025-12-18 16:50
     */
    @Bean("checkPasswdThreadPool")
    public ThreadPoolTaskExecutor checkPasswdThreadPool(){

        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        //核心线程池大小
        threadPoolTaskExecutor.setCorePoolSize(1);
        //最大线程池大小
        threadPoolTaskExecutor.setMaxPoolSize(Integer.MAX_VALUE);
        //空余线程存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(60);
        //设置队列大小
        threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);

        return threadPoolTaskExecutor;

    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 测试监控使用
     * @Author:chenjiacheng
     * @Date:2019/3/7 10:27
     */
    @Bean("singleThreadPool")
    public ExecutorService singleThreadPool(){

        return Executors.newSingleThreadExecutor();
    }



}
