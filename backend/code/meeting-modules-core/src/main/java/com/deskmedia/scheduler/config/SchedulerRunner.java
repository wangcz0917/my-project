//package com.deskmedia.scheduler.config;
//
//import com.deskmedia.core.other.mapper.QuartzJobMapper;
//import com.deskmedia.scheduler.pojo.QuartzJob;
//import com.deskmedia.scheduler.utils.QuartzManage;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.ApplicationArguments;
//import org.springframework.boot.ApplicationRunner;
//
//import java.util.List;
//
///**
// * @author Jun
// */
//@Slf4j
////@Component
//public class SchedulerRunner implements ApplicationRunner {
//
//    private final QuartzJobMapper quartzJobMapper;
//
//    private final QuartzManage quartzManage;
//
//    @Value("${natty.setting.enable.scheduler:true}")
//    private Boolean enableScheduler;
//
//    public SchedulerRunner(QuartzJobMapper quartzJobMapper, QuartzManage quartzManage) {
//        this.quartzJobMapper = quartzJobMapper;
//        this.quartzManage = quartzManage;
//    }
//
//    /**
//     * 项目启动时重新激活启用的定时任务
//     *
//     * @param applicationArguments :
//     */
//    @Override
//    public void run(ApplicationArguments applicationArguments) {
//
//        if (enableScheduler != null && enableScheduler) {
//            log.debug("--------------------注入定时任务---------------------");
//            List<QuartzJob> quartzJobs = quartzJobMapper.select(new QuartzJob().setIsPause(Boolean.FALSE));
//            quartzJobs.stream().forEach(e->{
//                if(quartzManage.isValidateCanDoExpression(e.getCronExpression())){
//                    quartzManage.addJob(e);
//                }else {
//                    quartzJobMapper.deleteByPrimaryKey(e.getPkid());
//                }
//            });
////              quartzJobs.forEach(quartzManage::addJob);
//            log.debug("--------------------定时任务注入完成---------------------");
//        }
//    }
//}
