package com.deskmedia.thread;

import cn.hutool.core.thread.ThreadFactoryBuilder;

import java.util.concurrent.*;

/**
 * 线程池配置
 * @author chenjc
 * @date 4/7/2024 18:01
 */
public class EsThreadPoolConfig {

    /**
     * 解析文件内容的线程
     */
    public static ThreadPoolExecutor analysisFileTextThreadPool;
    static {
        //有且只有2个线程执行
        ThreadFactory nalysisFileTextThreadPool = new ThreadFactoryBuilder().setNamePrefix("nalysisFileTextThreadPool").build();
        analysisFileTextThreadPool = new ThreadPoolExecutor(2, 2, 1, TimeUnit.MINUTES, new LinkedBlockingQueue<Runnable>(), nalysisFileTextThreadPool);
    }
}
