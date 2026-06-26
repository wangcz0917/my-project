package com.deskmedia.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;


/**
 * 初始化项目中的线程池
 * @author chenjiacheng
 * @since 2020/8/13 11:29
 */
@Configuration
public class InitializeThreadPoolConfig {




/*
	*/
/**
	 * 响应任务线程池
	 * @author chenjiacheng
	 * @since 2020/8/13 11:28
	 * @return org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
	 *//*

	@Bean(ConstKit.THREAD_POOL_RESPONSE_NAME)
	public ThreadPoolTaskExecutor responseThreadPool(){

		ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

		//核心线程池大小
		threadPoolTaskExecutor.setCorePoolSize(maxChannel);
		//最大线程池大小
		threadPoolTaskExecutor.setMaxPoolSize(maxChannel);
		//空余线程存活时间
		threadPoolTaskExecutor.setKeepAliveSeconds(0);
		//设置队列大小
		threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);

		return threadPoolTaskExecutor;

	}

*/


	/**
	 * 处理器任务线程池（每次只执行一个任务）
	 * @author chenjiacheng
	 * @since 2020/8/13 11:28
	 * @return org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
	 */
	@Bean("THREAD_POOL_HANDLER")
	public ThreadPoolTaskExecutor handlerThreadPool(){

		ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

		//核心线程池大小
		threadPoolTaskExecutor.setCorePoolSize(1);
		//最大线程池大小
		threadPoolTaskExecutor.setMaxPoolSize(Integer.MAX_VALUE);
		//空余线程存活时间
		threadPoolTaskExecutor.setKeepAliveSeconds(0);
		//设置队列大小
		threadPoolTaskExecutor.setQueueCapacity(Integer.MAX_VALUE);

		return threadPoolTaskExecutor;

	}






}
