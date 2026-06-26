package com.deskmedia.scheduler.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.other.mapper.QuartzJobMapper;
import com.deskmedia.scheduler.annotation.Job;
import com.deskmedia.scheduler.pojo.QuartzJob;
import com.deskmedia.scheduler.service.QuartzJobService;
import com.deskmedia.scheduler.task.Task;
import com.deskmedia.scheduler.utils.QuartzManage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author Jun
 */
@Service("quartzJobService")
public class QuartzJobServiceImpl extends BaseServiceImpl<QuartzJobMapper, QuartzJob> implements QuartzJobService {

    private final QuartzJobMapper quartzJobMapper;

    private final QuartzManage quartzManage;

    @Autowired
    public QuartzJobServiceImpl(QuartzJobMapper quartzJobMapper, QuartzManage quartzManage) {
        this.quartzJobMapper = quartzJobMapper;
        this.quartzManage = quartzManage;
    }

    @Override
    public QuartzJob createJob(QuartzJob resources) {
        quartzJobMapper.insert(resources);
        quartzManage.addJob(resources);
        return resources;

    }

    @Override
    public void updateJob(QuartzJob resources) {
        quartzManage.updateJobCron(resources);
        quartzJobMapper.updateById(resources);
    }

    @Override
    public void updateIsPause(QuartzJob quartzJob) {
        if (quartzJob.getIsPause() != null && quartzJob.getIsPause()) {
            quartzManage.pauseJob(quartzJob);
            quartzJob.setIsPause(true);
        } else {
            quartzManage.resumeJob(quartzJob);
            quartzJob.setIsPause(false);
        }
        quartzJobMapper.updateById(quartzJob);
    }

    @Override
    public void execution(QuartzJob quartzJob) {
        quartzManage.runJobNow(quartzJob);
    }

    @Override
    public void deleteJob(QuartzJob quartzJob) {
        quartzManage.deleteJob(quartzJob);
        if (quartzJob != null && quartzJob.getPkid() != null) {
            quartzJobMapper.deleteById(quartzJob.getPkid());
        }
    }

    @Override
    public List<QuartzJob> getAllSysJob() {
        List<QuartzJob> list = new ArrayList<>();
        Method[] methods = Task.class.getDeclaredMethods();
        Arrays.stream(methods).forEach(
                method -> {
                    if (method.isAnnotationPresent(Job.class)) {
                        StringBuilder params = new StringBuilder();
                        for (Class clz : method.getParameterTypes()) {
                            params.append(clz.getSimpleName()).append(",");
                        }
                        if (params.length() > 0) {
                            params.deleteCharAt(params.length() - 1);
                        }
                        QuartzJob job = new QuartzJob();
                        job.setBeanName("task")
                                .setMethodName(method.getName())
                                .setParams(params.toString());
                        list.add(job);
                    }
                }
        );
        return list;
    }

}
