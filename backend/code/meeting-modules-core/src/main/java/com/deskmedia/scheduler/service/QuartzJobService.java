package com.deskmedia.scheduler.service;


import com.deskmedia.base.BaseService;
import com.deskmedia.scheduler.pojo.QuartzJob;

import java.util.List;

/**
 * @author Jun
 */
public interface QuartzJobService extends BaseService<QuartzJob> {

    /**
     * 创建job
     * @param resources :
     * @return QuartzJob :
     */
    QuartzJob createJob(QuartzJob resources);

    /**
     * update
     * @param resources :
     */
    void updateJob(QuartzJob resources);

    /**
     * DEL
     * @param quartzJob :
     */
    void deleteJob(QuartzJob quartzJob);

    /**
     * 更改定时任务状态
     * @param quartzJob :
     */
    void updateIsPause(QuartzJob quartzJob);

    /**
     * 立即执行定时任务
     * @param quartzJob :
     */
    void execution(QuartzJob quartzJob);

    /**
     * 获取所有系统job
     * @return : job 集合
     */
    List<QuartzJob> getAllSysJob();
}
