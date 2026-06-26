package com.deskmedia.scheduler;

import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.other.entity.TaskJob;
import com.deskmedia.business.other.mapper.QuartzJobMapper;
import com.deskmedia.business.other.mapper.TaskJobMapper;
import com.deskmedia.business.mqtt.service.IMqttABSituationService;
import com.deskmedia.scheduler.pojo.QuartzJob;
import com.deskmedia.scheduler.utils.QuartzManage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Jun
 */
@Slf4j
@Component
public class SchedulerRunner implements ApplicationRunner {

    private final QuartzJobMapper quartzJobMapper;

    private final QuartzManage quartzManage;

    private final TaskJobMapper taskJobMapper;

    private final IMqttABSituationService imqttABSituationService;

    @Value("${natty.setting.enable.scheduler:true}")
    private Boolean enableScheduler;

    public SchedulerRunner(QuartzJobMapper quartzJobMapper, QuartzManage quartzManage, TaskJobMapper taskJobMapper, IMqttABSituationService imqttABSituationService) {
        this.quartzJobMapper = quartzJobMapper;
        this.quartzManage = quartzManage;
        this.taskJobMapper = taskJobMapper;
        this.imqttABSituationService = imqttABSituationService;
    }

    /**
     * 项目启动时重新激活启用的定时任务
     *
     * @param applicationArguments :
     */
    @Override
    public void run(ApplicationArguments applicationArguments) {

        if (enableScheduler != null && enableScheduler) {
            log.debug("--------------------注入定时任务---------------------");
            List<QuartzJob> quartzJobs = quartzJobMapper.selectList(new LambdaQueryWrapperX<QuartzJob>()
                    .eq(QuartzJob::getIsPause, false));
            quartzJobs.stream().forEach(e -> {
                if (QuartzManage.isValidateCanDoExpression(e.getCronExpression())) {
                    quartzManage.addJob(e);
                } else {
                    quartzJobMapper.deleteById(e.getPkid());
//                    Example example = new Example(TaskJob.class);
//                    example.and().andEqualTo("taskId", e.getPkid());
                    taskJobMapper.delete(new LambdaQueryWrapperX<TaskJob>()
                            .eq(TaskJob::getTaskId, e.getPkid()));
                }
            });
            //需要将在服务离线时开始/结束的场景修改状态
            imqttABSituationService.autoUnEffectiveSituation(true);
            log.debug("--------------------定时任务注入完成---------------------");
        }
    }
}
