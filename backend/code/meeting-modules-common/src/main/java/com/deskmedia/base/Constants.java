package com.deskmedia.base;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Created on 2021/12/17.
 *
 * @author 杨敖迪
 */
public class Constants {
    /**
     * 消费者,单一线程， 进行处理业务逻辑
     */
    public static final ScheduledExecutorService SCHEDULED_EXECUTOR_SERVICE = Executors.newSingleThreadScheduledExecutor();
}
