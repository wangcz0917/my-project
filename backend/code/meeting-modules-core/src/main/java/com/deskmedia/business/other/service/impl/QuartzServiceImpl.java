package com.deskmedia.business.other.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.BooleanUtil;
import com.alibaba.fastjson.JSON;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.JobHandlerConstant;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.mqtt.entity.IMqttABSituation;
import com.deskmedia.business.other.entity.TaskJob;
import com.deskmedia.business.other.entity.TimingTask;
import com.deskmedia.business.other.mapper.TaskJobMapper;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.JobDTO;
import com.deskmedia.enumer.MeetingStatus;
import com.deskmedia.enumer.TimingTaskTypeEnum;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.job.TaskJobRelTypeEnum;
import com.deskmedia.enumer.job.TaskJobTaskTypeEnum;
import com.deskmedia.enumer.job.meeting.MeetingStatusJobEnum;
import com.deskmedia.scheduler.pojo.QuartzJob;
import com.deskmedia.scheduler.service.QuartzJobService;
import com.deskmedia.utils.CronUtil;
import com.deskmedia.vo.SysConst;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author: zhangs
 * @date: 2019/11/18 13:11
 */
@Service
public class QuartzServiceImpl implements JobService {

    private static final String METHOD_NAME = "execute";

    @Autowired
    private QuartzJobService quartzJobService;

    @Autowired
    private TaskJobMapper taskJobMapper;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private UserService userService;

    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;

    @Override
    public void addMeetingStaticJob(Meeting meeting) {

        //判断会议是否开启了定时任务
        ParamConfigBusiness enableAutoOpenCloseParam = paramConfigBusinessService.findOne(meeting.getPkid(), MeetingParamConfig.ENABLE_AUTO_OPEN_CLOSE.name());
        Boolean enableAutoOpenClose = Optional.ofNullable(enableAutoOpenCloseParam).map(ParamConfigBusiness::getConfigValue).map(BooleanUtil::toBoolean).orElse(false);

        if (enableAutoOpenClose) {
            return;
        }
        //会议创建人
        User user = Optional.ofNullable(userService.getById(meeting.getCreator())).orElseGet(User::new);

        //判断:开始时间还没过,就添加开始时间调度任务
        if (new Date().before(meeting.getOpenTime())) {

            QuartzJob quartzJob = new QuartzJob();
            quartzJob.setBeanName(JobHandlerConstant.MEETING_STATUS_HANDLER);
            quartzJob.setMethodName(METHOD_NAME);
            quartzJob.setRemark(StringUtils.isNotBlank(user.getNickname()) ? user.getNickname() : "无");
            quartzJob.setCronExpression(CronUtil.getCron(meeting.getOpenTime()));
            quartzJob.setJobName(meeting.getMeetingName().concat("-会议开始"));
            quartzJob.setParams(JSON.toJSONString(new JobDTO<Integer>().setRelId(meeting.getPkid()).setData(MeetingStatusJobEnum.KS.getCode())));
            quartzJobService.createJob(quartzJob);

            //id如果存在,存入数据库.任务调度实体类
            if (BaseEntity.validPrimaryKey(quartzJob.getPkid())) {
                TaskJob taskJobStart = new TaskJob();
                taskJobStart.setRelId(meeting.getPkid());
                taskJobStart.setRelType(TaskJobRelTypeEnum.HY.getCode());
                taskJobStart.setTaskId(quartzJob.getPkid());
                taskJobStart.setTaskType(TaskJobTaskTypeEnum.HYKS.getCode());
                taskJobMapper.insert(taskJobStart);
            }
        }

        //判断:结束时间还没过,就添加结束时间调度任务
        if (new Date().before(meeting.getCloseTime())) {
            QuartzJob quartzJob = new QuartzJob();
            quartzJob.setBeanName(JobHandlerConstant.MEETING_STATUS_HANDLER);
            quartzJob.setMethodName(METHOD_NAME);
            quartzJob.setRemark(StringUtils.isNotBlank(user.getNickname()) ? user.getNickname() : "无");
            quartzJob.setCronExpression(CronUtil.getCron(meeting.getCloseTime()));
            quartzJob.setJobName(meeting.getMeetingName().concat("-会议结束"));
            quartzJob.setParams(JSON.toJSONString(new JobDTO<Integer>().setRelId(meeting.getPkid()).setData(MeetingStatusJobEnum.JS.getCode())));
            quartzJobService.createJob(quartzJob);

            //id如果存在,存入数据库.任务调度实体类
            if (BaseEntity.validPrimaryKey(quartzJob.getPkid())) {
                TaskJob taskJobStart = new TaskJob();
                taskJobStart.setRelId(meeting.getPkid());
                taskJobStart.setRelType(TaskJobRelTypeEnum.HY.getCode());
                taskJobStart.setTaskId(quartzJob.getPkid());
                taskJobStart.setTaskType(TaskJobTaskTypeEnum.HYJS.getCode());
                taskJobMapper.insert(taskJobStart);
            }
            /*新增结束前通知客户端*/
            if (new Date().before(new Date(meeting.getCloseTime().getTime() - 300000))) {
                QuartzJob quartzMsgJob = new QuartzJob();
                quartzMsgJob.setBeanName(JobHandlerConstant.NOTICE_END_HANDLER);
                quartzMsgJob.setMethodName(METHOD_NAME);
                quartzJob.setRemark(StringUtils.isNotBlank(user.getNickname()) ? user.getNickname() : "无");
                quartzMsgJob.setCronExpression(CronUtil.getCron(new Date(meeting.getCloseTime().getTime() - 300000)));
                quartzMsgJob.setJobName(meeting.getMeetingName().concat("-会议结束通知"));
                quartzMsgJob.setParams(JSON.toJSONString(new JobDTO<Integer>().setRelId(meeting.getPkid()).setData(MeetingStatusJobEnum.JS.getCode())));
                quartzJobService.createJob(quartzMsgJob);

                //id如果存在,存入数据库.任务调度实体类
                if (BaseEntity.validPrimaryKey(quartzMsgJob.getPkid())) {
                    TaskJob taskJobStart = new TaskJob();
                    taskJobStart.setRelId(meeting.getPkid());
                    taskJobStart.setRelType(TaskJobRelTypeEnum.HY.getCode());
                    taskJobStart.setTaskId(quartzMsgJob.getPkid());
                    taskJobStart.setTaskType(TaskJobTaskTypeEnum.HYJSTX.getCode());
                    taskJobMapper.insert(taskJobStart);
                }
            }
        }

    }

    @Override
    public void updateMeetingStaticJob(Meeting meeting) {
//        Example example = new Example(TaskJob.class);
//        example.and().andEqualTo("relType", TaskJobRelTypeEnum.HY.getCode()).andEqualTo("relId", meeting.getPkid());
//        Example.Criteria criteria = example.createCriteria();
//        example.and(criteria.orEqualTo("taskType", TaskJobTaskTypeEnum.HYKS.getCode()).orEqualTo("taskType", TaskJobTaskTypeEnum.HYJS.getCode()).orEqualTo("taskType", TaskJobTaskTypeEnum.HYJSTX.getCode()));
//        List<TaskJob> list = taskJobMapper.selectByExample(example);
        List<TaskJob> list = taskJobMapper.selectList(new LambdaQueryWrapperX<TaskJob>()
                .eq(TaskJob::getRelType, TaskJobRelTypeEnum.HY.getCode())
                .eq(TaskJob::getRelId, meeting.getPkid())
                .and(taskJob -> taskJob.eq(TaskJob::getTaskType, TaskJobTaskTypeEnum.HYJS.getCode())
                        .or()
                        .eq(TaskJob::getTaskType, TaskJobTaskTypeEnum.HYJSTX.getCode())
                        .or()
                        .eq(TaskJob::getTaskType, TaskJobTaskTypeEnum.HYKS.getCode())));

        String startId = null;
        String endId = null;
        String remindId = null;
        for (TaskJob item : list) {
            if (item.getTaskType().equals(TaskJobTaskTypeEnum.HYKS.getCode())) {
                startId = item.getTaskId();
            } else if (item.getTaskType().equals(TaskJobTaskTypeEnum.HYJS.getCode())) {
                endId = item.getTaskId();
            } else if (item.getTaskType().equals(TaskJobTaskTypeEnum.HYJSTX.getCode())) {
                remindId = item.getTaskId();
            }
        }
        //会议创建人
        User user = Optional.ofNullable(userService.getById(meeting.getCreator())).orElseGet(User::new);

        if (startId != null) {
            if (meeting.getRealOpenTime() != null && meeting.getStatus().equals(MeetingStatus.progress.getValue())) {
                quartzJobService.deleteJob(quartzJobService.getById(startId));
            } else {
                QuartzJob quartzJob = new QuartzJob();
                quartzJob.setPkid(startId);
                quartzJob.setBeanName(JobHandlerConstant.MEETING_STATUS_HANDLER);
                quartzJob.setMethodName(METHOD_NAME);
                quartzJob.setRemark(StringUtils.isNotBlank(user.getNickname()) ? user.getNickname() : "无");
                quartzJob.setCronExpression(CronUtil.getCron(meeting.getOpenTime()));
                quartzJob.setJobName(meeting.getMeetingName().concat("-会议开始"));
                quartzJob.setParams(JSON.toJSONString(new JobDTO<Integer>().setRelId(meeting.getPkid()).setData(MeetingStatusJobEnum.KS.getCode())));
                quartzJobService.updateJob(quartzJob);
            }
        }
        if (endId != null) {
            if (meeting.getRealCloseTime() != null && meeting.getStatus().equals(MeetingStatus.ended.getValue())) {
                quartzJobService.deleteJob(quartzJobService.getById(endId));
                if (org.springframework.util.StringUtils.isEmpty(remindId)) {
                    quartzJobService.deleteJob(quartzJobService.getById(remindId));
                }
            } else {
                QuartzJob quartzJob = new QuartzJob();
                quartzJob.setPkid(endId);
                quartzJob.setBeanName(JobHandlerConstant.MEETING_STATUS_HANDLER);
                quartzJob.setMethodName(METHOD_NAME);
                quartzJob.setRemark(StringUtils.isNotBlank(user.getNickname()) ? user.getNickname() : "无");
                quartzJob.setCronExpression(CronUtil.getCron(meeting.getCloseTime()));
                quartzJob.setJobName(meeting.getMeetingName().concat("-会议结束"));
                quartzJob.setParams(JSON.toJSONString(new JobDTO<Integer>().setRelId(meeting.getPkid()).setData(MeetingStatusJobEnum.JS.getCode())));
                quartzJobService.updateJob(quartzJob);
            }
        }
    }

    @Override
    public void delMeetingStaticJob(String meetingId) {
//        Example example = new Example(TaskJob.class);
//        example.and().andEqualTo("relType", TaskJobRelTypeEnum.HY.getCode()).andEqualTo("relId", meetingId);
//        Example.Criteria criteria = example.createCriteria();
//        example.and(criteria.orEqualTo("taskType", TaskJobTaskTypeEnum.HYKS.getCode()).orEqualTo("taskType", TaskJobTaskTypeEnum.HYJS.getCode()).orEqualTo("taskType", TaskJobTaskTypeEnum.HYJSTX.getCode()));
        List<TaskJob> list = taskJobMapper.selectList(new LambdaQueryWrapperX<TaskJob>()
                .eq(TaskJob::getRelType, TaskJobRelTypeEnum.HY.getCode())
                .eq(TaskJob::getRelId, meetingId)
                .and(taskJob -> taskJob.eq(TaskJob::getTaskType, TaskJobTaskTypeEnum.HYJS.getCode())
                        .or()
                        .eq(TaskJob::getTaskType, TaskJobTaskTypeEnum.HYJSTX.getCode())
                        .or()
                        .eq(TaskJob::getTaskType, TaskJobTaskTypeEnum.HYKS.getCode())));
        String startId = null;
        String endId = null;
        String remindId = null;
        for (TaskJob item : list) {
            if (item.getTaskType().equals(TaskJobTaskTypeEnum.HYKS.getCode())) {
                startId = item.getTaskId();
            } else if (item.getTaskType().equals(TaskJobTaskTypeEnum.HYJS.getCode())) {
                endId = item.getTaskId();
            } else if (item.getTaskType().equals(TaskJobTaskTypeEnum.HYJSTX.getCode())) {
                remindId = item.getTaskId();
            }
        }
        if (startId != null) {
            quartzJobService.deleteJob(quartzJobService.getById(startId));
        }
        if (endId != null) {
            quartzJobService.deleteJob(quartzJobService.getById(endId));
        }
        if (remindId != null) {
            quartzJobService.deleteJob(quartzJobService.getById(remindId));
        }
    }


    @Override
    public void delMeetingCancel() {
        QuartzJob quartzJob = new QuartzJob();
        quartzJob.setBeanName(JobHandlerConstant.MEETING_NOT_APPROVED_HANDLER);
        quartzJob.setMethodName(METHOD_NAME);
        quartzJob.setRemark("System");
        quartzJob.setCronExpression(" 0 0/10 * * * ? ");
        quartzJob.setJobName("定时每小时清理过期会议审核记录");
        quartzJob.setParams("{}");
        quartzJobService.createJob(quartzJob);
        if (quartzJob.getPkid() != null) {
            //放入redis 程序重新启动 重新开启
            cacheService.set(JobHandlerConstant.MEETING_NOT_APPROVED_HANDLER, quartzJob.getPkid());
        }
    }


    @Override
    public void addCycleMeetingJob(String cycleChildId, Meeting meeting, Date openTime) {
        QuartzJob quartzJob = new QuartzJob();
        Date date = DateUtil.date();
        long betweenDay = DateUtil.between(openTime, date, DateUnit.HOUR);

        Date newDate;

        if (Math.abs(betweenDay) <= 24) {
            newDate = DateUtil.offset(new Date(), DateField.MINUTE, 2);
            quartzJob.setCronExpression(CronUtil.getCron(newDate));
        } else {
            //默认提前24小时
            quartzJob.setCronExpression(CronUtil.getCron(DateUtil.offsetHour(openTime, -24)));
        }

        //会议创建人
        User user = Optional.ofNullable(userService.getById(meeting.getCreator())).orElseGet(User::new);

        quartzJob.setBeanName(JobHandlerConstant.MEETING_CYCLE_HANDLER);
        quartzJob.setMethodName(METHOD_NAME);
        quartzJob.setRemark(StringUtils.isNotBlank(user.getNickname()) ? user.getNickname() : "无");
        quartzJob.setJobName(meeting.getMeetingName().concat("周期会议-会议自动添加"));
        quartzJob.setParams(JSON.toJSONString(new JobDTO<Integer>().setRelId(cycleChildId).setData(MeetingStatusJobEnum.ADD.getCode())));
        quartzJobService.createJob(quartzJob);

        if (BaseEntity.validPrimaryKey(quartzJob.getPkid())) {
            TaskJob taskJob = new TaskJob();
            taskJob.setRelId(cycleChildId);
            taskJob.setRelType(TaskJobRelTypeEnum.ZQHY.getCode());
            taskJob.setTaskId(quartzJob.getPkid());
            taskJob.setTaskType(TaskJobTaskTypeEnum.ZQHY.getCode());
            taskJobMapper.insert(taskJob);
        }
    }

    @Override
    public void delCycleMeetingStaticJob(String cycleChildId) {
//        Example example = new Example(TaskJob.class);
//        example.and().andEqualTo("relType", TaskJobRelTypeEnum.ZQHY.getCode()).andEqualTo("relId", cycleChildId);
//        Example.Criteria criteria = example.createCriteria();
//        example.and(criteria.orEqualTo("taskType", TaskJobTaskTypeEnum.ZQHY.getCode()));
        List<TaskJob> list = taskJobMapper.selectList(new LambdaQueryWrapperX<TaskJob>()
                .eq(TaskJob::getRelType, TaskJobRelTypeEnum.ZQHY.getCode())
                .eq(TaskJob::getRelId, cycleChildId)
                .eq(TaskJob::getTaskType, TaskJobTaskTypeEnum.ZQHY.getCode()));

        for (TaskJob item : list) {
            quartzJobService.deleteJob(quartzJobService.getById(item.getTaskId()));
        }
    }

    @Override
    public void addNodeOperationJob(TimingTask timingTask) {
        QuartzJob quartzJob = new QuartzJob();
        quartzJob.setDeleted(false);
        quartzJob.setUpdateTime(new Date());
        quartzJob.setBeanName(JobHandlerConstant.NODE_OPERATION_HANDLER);
        quartzJob.setMethodName(TimingTaskTypeEnum.START.getCode().equals(timingTask.getTaskType()) ? JobHandlerConstant.NODE_START_HANDLER : JobHandlerConstant.NODE_SHUTDOWN_HANDLER);
        quartzJob.setRemark(timingTask.getTaskName());
        quartzJob.setCronExpression(timingTask.getTaskCron());
        quartzJob.setJobName(TimingTaskTypeEnum.START.getCode().equals(timingTask.getTaskType()) ? "设备开机" : "设备关机");
        quartzJob.setParams(JSON.toJSONString(timingTask));
        quartzJobService.createJob(quartzJob);
        //id如果存在,存入数据库.任务调度实体类
        if (BaseEntity.validPrimaryKey(quartzJob.getPkid())) {
            TaskJob taskJobStart = new TaskJob();
            taskJobStart.setRelId(timingTask.getPkid());
            taskJobStart.setRelType(TaskJobRelTypeEnum.TIMING.getCode());
            taskJobStart.setTaskId(quartzJob.getPkid());
            taskJobStart.setTaskType(TaskJobTaskTypeEnum.SHUTDOWN.getCode());

            taskJobMapper.insert(taskJobStart);
        }
    }

    @Override
    public void updateNodeOperationJob(TimingTask timingTask) {
        String jobName = "";
//        Example example = new Example(TaskJob.class);
//        example.and().andEqualTo("relType", TaskJobRelTypeEnum.TIMING.getCode()).andEqualTo("relId", timingTask.getPkid());
        if (TimingTaskTypeEnum.START.getCode().equals(timingTask.getTaskType())) {
            jobName = "设备开机";
        } else {
            jobName = "设备关机";
        }
        List<TaskJob> list = taskJobMapper.selectList(new LambdaQueryWrapperX<TaskJob>()
                .eq(TaskJob::getRelType, TaskJobRelTypeEnum.TIMING.getCode())
                .eq(TaskJob::getRelId, timingTask.getPkid()));
        if (!list.isEmpty()) {
            TaskJob taskJob = list.get(0);
            QuartzJob quartzJob = new QuartzJob();
            quartzJob.setPkid(taskJob.getTaskId());
            quartzJob.setBeanName(JobHandlerConstant.NODE_OPERATION_HANDLER);
            quartzJob.setMethodName(TimingTaskTypeEnum.START.getCode().equals(timingTask.getTaskType()) ? JobHandlerConstant.NODE_START_HANDLER : JobHandlerConstant.NODE_SHUTDOWN_HANDLER);
            quartzJob.setRemark(timingTask.getTaskName());
            quartzJob.setCronExpression(timingTask.getTaskCron());
            quartzJob.setJobName(jobName);
            quartzJob.setParams(JSON.toJSONString(timingTask));
            quartzJob.setIsPause(timingTask.getStatus() != 1);
            quartzJobService.updateJob(quartzJob);
            taskJob.setTaskId(quartzJob.getPkid());
            taskJobMapper.updateById(taskJob);
        }

    }

    @Override
    public void delNodeOperationJob(List<String> taskIds) {
//        Example example = new Example(TaskJob.class);
//        example.and().andEqualTo("relType", TaskJobRelTypeEnum.TIMING.getCode()).andIn("relId", taskIds);
        LambdaQueryWrapperX<TaskJob> wrapperX = new LambdaQueryWrapperX<TaskJob>()
                .eq(TaskJob::getRelType, TaskJobRelTypeEnum.TIMING.getCode())
                .in(TaskJob::getRelId, taskIds);
        List<TaskJob> list = taskJobMapper.selectList(wrapperX);
        if (!list.isEmpty()) {
            list.forEach(item ->
                    quartzJobService.removeById(item.getTaskId())
            );
        }
        taskJobMapper.delete(wrapperX);
    }

    @Override
    public void updateStatusNodeOperationJob(String taskId, Integer status) {
//        Example example = new Example(TaskJob.class);
//        example.and().andEqualTo("relType", TaskJobRelTypeEnum.TIMING.getCode()).andEqualTo("relId", taskId);
        List<TaskJob> list = taskJobMapper.selectList(new LambdaQueryWrapperX<TaskJob>()
                .eq(TaskJob::getRelType, TaskJobRelTypeEnum.TIMING.getCode())
                .eq(TaskJob::getRelId, taskId));
        if (!list.isEmpty()) {
            QuartzJob quartzJob = quartzJobService.getById(list.get(0).getTaskId());
            if (null != quartzJob) {
                quartzJob.setIsPause(!SysConst.ENABLE.equals(status));
                quartzJobService.updateIsPause(quartzJob);
            }

        }

    }

    @Override
    public void addSituationJob(IMqttABSituation situation) {
        //存在任务不进行新增
//        Example example = new Example(TaskJob.class);
//        example.and().andEqualTo("relType", TaskJobRelTypeEnum.CJ.getCode()).andEqualTo("relId", situation.getPkid());
        List<TaskJob> list = taskJobMapper.selectList(new LambdaQueryWrapperX<TaskJob>()
                .eq(TaskJob::getRelType, TaskJobRelTypeEnum.CJ.getCode())
                .eq(TaskJob::getRelId, situation.getPkid()));
        if (CollectionUtil.isNotEmpty(list)) {
            return;
        }
        //判断:开始时间还没过,就添加开始时间调度任务
        if (new Date().before(situation.getOpenTime())) {
            QuartzJob quartzJob = situationJob(situation, MeetingStatusJobEnum.KS, situation.getOpenTime());
            quartzJobService.createJob(quartzJob);
            taskJobMapper.insert(new TaskJob(situation.getPkid(), quartzJob.getPkid(), TaskJobRelTypeEnum.CJ.getCode(), TaskJobTaskTypeEnum.HYKS.getCode()));
        }
        //判断:结束时间还没过,就添加结束时间调度任务
        if (new Date().before(situation.getCloseTime())) {
            QuartzJob quartzJob = situationJob(situation, MeetingStatusJobEnum.JS, situation.getCloseTime());
            quartzJobService.createJob(quartzJob);
            taskJobMapper.insert(new TaskJob(situation.getPkid(), quartzJob.getPkid(), TaskJobRelTypeEnum.CJ.getCode(), TaskJobTaskTypeEnum.HYJS.getCode()));
        }
    }

    @Override
    public void updateSituationJob(IMqttABSituation situation) {
//        Example example = new Example(TaskJob.class);
//        example.and().andEqualTo("relType", TaskJobRelTypeEnum.CJ.getCode()).andEqualTo("relId", situation.getPkid());
        List<TaskJob> list = taskJobMapper.selectList(new LambdaQueryWrapperX<TaskJob>()
                .eq(TaskJob::getRelType, TaskJobRelTypeEnum.CJ.getCode())
                .eq(TaskJob::getRelId, situation.getPkid()));
        for (TaskJob item : list) {
            if (item.getTaskId() != null && item.getTaskType().equals(TaskJobTaskTypeEnum.HYKS.getCode())) {
                QuartzJob quartzJob = situationJob(situation, MeetingStatusJobEnum.KS, situation.getOpenTime());
                quartzJob.setPkid(item.getTaskId());
                quartzJobService.updateJob(quartzJob);
            }
            if (item.getTaskId() != null && item.getTaskType().equals(TaskJobTaskTypeEnum.HYJS.getCode())) {
                QuartzJob quartzJob = situationJob(situation, MeetingStatusJobEnum.JS, situation.getCloseTime());
                quartzJob.setPkid(item.getTaskId());
                quartzJobService.updateJob(quartzJob);
            }
        }
    }

    @Override
    public void delSituationJob(String situationId) {
//        Example example = new Example(TaskJob.class);
//        example.and().andEqualTo("relType", TaskJobRelTypeEnum.CJ.getCode()).andEqualTo("relId", situationId);
        List<TaskJob> list = taskJobMapper.selectList(new LambdaQueryWrapperX<TaskJob>()
                .eq(TaskJob::getRelType, TaskJobRelTypeEnum.CJ.getCode())
                .eq(TaskJob::getRelId, situationId));
        for (TaskJob item : list) {
            if ((item.getTaskId() != null && item.getTaskType().equals(TaskJobTaskTypeEnum.HYKS.getCode())) || (item.getTaskId() != null && item.getTaskType().equals(TaskJobTaskTypeEnum.HYJS.getCode()))) {
                quartzJobService.deleteJob(quartzJobService.getById(item.getTaskId()));
                taskJobMapper.deleteById(item.getPkid());
            }
        }
    }

    //默认模板，定时任务
    public QuartzJob situationJob(IMqttABSituation situation, MeetingStatusJobEnum code, Date date) {
        return new QuartzJob(JobHandlerConstant.SITUATION_STATUS_HANDLER,
                situation.getSituationName() + code.getMessage(), situation.getCreatorName(), date,
                situation.getPkid(), code.getCode());
    }
}
