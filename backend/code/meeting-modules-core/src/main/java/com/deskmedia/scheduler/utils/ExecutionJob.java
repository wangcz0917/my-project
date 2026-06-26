package com.deskmedia.scheduler.utils;


import com.alibaba.fastjson.JSON;
import com.deskmedia.scheduler.pojo.QuartzJob;
import com.deskmedia.scheduler.pojo.QuartzLog;
import com.deskmedia.scheduler.service.QuartzJobService;
import com.deskmedia.scheduler.service.QuartzLogService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.quartz.QuartzJobBean;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author : Jun
 */
@Async
@Slf4j
public class ExecutionJob extends QuartzJobBean {

    /**
     * 执行任务线程池
     * private ExecutorService executorService = new ScheduledThreadPoolExecutor(
     * 1,
     * new BasicThreadFactory.Builder().namingPattern("ScheduledPool-%d").daemon(Boolean.TRUE).build());
     */

    private ExecutorService executorService = Executors.newSingleThreadExecutor();


    @Override
    protected void executeInternal(JobExecutionContext context) {
        QuartzJob quartzJob = (QuartzJob) context.getMergedJobDataMap().get(QuartzJob.JOB_KEY);
        // 获取spring bean
        QuartzLogService quartzLogService = SpringContextUtil.getBean(QuartzLogService.class);
        QuartzJobService quartzJobService = SpringContextUtil.getBean(QuartzJobService.class);
        QuartzManage quartzManage = SpringContextUtil.getBean(QuartzManage.class);

        QuartzLog quartzlog = new QuartzLog();
        quartzlog.setJobName(quartzJob.getJobName());
        quartzlog.setBeanName(quartzJob.getBeanName());
        quartzlog.setMethodName(quartzJob.getMethodName());
        quartzlog.setParams(quartzJob.getParams());
        long startTime = System.currentTimeMillis();
        quartzlog.setCronExpression(quartzJob.getCronExpression());
        try {
            // 执行任务
            log.debug("任务准备执行，任务名称：{}", quartzJob.getJobName());
            QuartzRunnable task = new QuartzRunnable(quartzJob.getBeanName(), quartzJob.getMethodName(), quartzJob.getParams());
            executorService.submit(task);
            long times = System.currentTimeMillis() - startTime;
            quartzlog.setTime(times);
            // 任务状态
            quartzlog.setIsSuccess(true);
            log.debug("任务执行完毕，任务名称：{} 总共耗时：{} 毫秒", quartzJob.getJobName(), times);
        } catch (Exception e) {
            log.error("任务执行失败，任务名称：{}" + quartzJob.getJobName(), e);
            long times = System.currentTimeMillis() - startTime;
            quartzlog.setTime(times);
            // 任务状态 0：成功 1：失败
            quartzlog.setIsSuccess(false);
            quartzlog.setExceptionDetail(e.toString());
            //出错就暂停任务
            quartzManage.pauseJob(quartzJob);
            //更新状态
            quartzJobService.updateIsPause(quartzJob);
            quartzLogService.save(quartzlog);
        } finally {
            log.debug("日志:{}.", JSON.toJSONString(quartzlog));
        }
    }
}
