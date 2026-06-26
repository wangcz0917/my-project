package cn.hzdeskmedia.queue;

import org.apache.commons.lang3.concurrent.BasicThreadFactory;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;

/**
 * Created on 2022/3/4.
 * 队列使用的常量类
 *
 * @author 杨敖迪
 */
public class QueueConstants {
    /**
     * 消费者,单一线程， 进行处理业务逻辑
     */
    public static final ScheduledExecutorService SCHEDULED_EXECUTOR_SERVICE = new ScheduledThreadPoolExecutor(1, new BasicThreadFactory.Builder().namingPattern("connect-concurrency-pool-%d").daemon(Boolean.TRUE).build());
}
