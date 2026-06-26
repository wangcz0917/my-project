package com.deskmedia.business.other.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.other.entity.TimingNode;
import com.deskmedia.business.other.entity.TimingTask;
import com.deskmedia.business.other.mapper.TimingNodeMapper;
import com.deskmedia.business.other.mapper.TimingTaskMapper;
import com.deskmedia.utils.CronUtil;
import com.deskmedia.vo.SysConst;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author: zhangs
 * @date: 2020/1/10 17:59
 */
@Service
public class TimingTaskServiceimpl extends BaseServiceImpl<TimingTaskMapper, TimingTask> implements TimingTaskService {

    @Autowired
    private TimingTaskMapper timingTaskMapper;
    @Autowired
    private TimingNodeMapper timingNodeMapper;
    @Autowired
    private JobService jobService;


    @Override
    public IPage<TimingTask> selectList(IPage<TimingTask> page, String search) {
//        Example example = new Example(TimingTask.class);
        LambdaQueryWrapperX<TimingTask> wrapperX = new LambdaQueryWrapperX<>();
        if (StringUtils.isNotEmpty(search)) {
//            example.and().andLike("taskName", "%" + search + "%");
            wrapperX.like(TimingTask::getTaskName, "%" + search + "%");
        }
        return timingTaskMapper.selectPage(page, wrapperX);
    }

    @Override
    public int addTimingTask(TimingTask timingTask) {
        if (SysConst.ENABLE.equals(timingTask.getIsCycle())) {
            timingTask.setTaskCron(CronUtil.getWeeklyCron(StringUtils.isNotEmpty(timingTask.getTaskCycle()) ? timingTask.getTaskCycle().split(",") : null, timingTask.getTaskTime()));
        } else {
            timingTask.setTaskCron(CronUtil.getCron(timingTask.getTaskTime()));
        }
        int res = timingTaskMapper.insert(timingTask);
        if (CollectionUtils.isNotEmpty(timingTask.getTimingNodeList())) {
            List<TimingNode> timingNodeList = timingTask.getTimingNodeList().stream().map(item -> item.setTaskId(timingTask.getPkid())).collect(Collectors.toList());
            timingNodeMapper.insertBatch(timingNodeList);
        }
        jobService.addNodeOperationJob(timingTask);
        return res;
    }

    @Override
    public int updateTimingTask(TimingTask timingTask) {
        if (SysConst.ENABLE.equals(timingTask.getIsCycle())) {
            timingTask.setTaskCron(CronUtil.getWeeklyCron(StringUtils.isNotEmpty(timingTask.getTaskCycle()) ? timingTask.getTaskCycle().split(",") : null, timingTask.getTaskTime()));
        } else {
            timingTask.setTaskCron(CronUtil.getCron(timingTask.getTaskTime()));
        }
        int res = timingTaskMapper.updateById(timingTask);
//        Example example = new Example(TimingNode.class);
//        example.and().andEqualTo("taskId", timingTask.getPkid());
        timingNodeMapper.delete(new LambdaQueryWrapperX<TimingNode>()
                .eq(TimingNode::getTaskId, timingTask.getPkid()));
        if (CollectionUtils.isNotEmpty(timingTask.getTimingNodeList())) {
            List<TimingNode> timingNodeList = timingTask.getTimingNodeList().stream().map(item -> item.setTaskId(timingTask.getPkid())).collect(Collectors.toList());
            timingNodeMapper.insertBatch(timingNodeList);
        }
        jobService.updateNodeOperationJob(timingTask);
        return res;
    }

    @Override
    public int dels(List<String> ids) {
//        Example example = new Example(TimingTask.class);
//        example.and().andIn("pkid", ids);
        int res = timingTaskMapper.deleteByIds(ids);
//        Example nodeExample = new Example(TimingNode.class);
//        nodeExample.or().andIn("taskId", ids);
        timingNodeMapper.delete(new LambdaQueryWrapperX<TimingNode>()
                .in(TimingNode::getTaskId, ids));
        jobService.delNodeOperationJob(ids);
        return res;
    }

    @Override
    public int updateStatus(String id, Integer status) {
        TimingTask timingTask = timingTaskMapper.selectById(id);
        if (timingTask != null) {
            timingTask.setStatus(status);
        }
        int res = timingTaskMapper.updateById(timingTask);
        jobService.updateStatusNodeOperationJob(id, status);
        return res;

    }

    @Override
    public List<TimingNode> getNodes(String id) {
//        Example example = new Example(TimingNode.class);
//        example.and().andEqualTo("taskId", id);
        return timingNodeMapper.selectList(new LambdaQueryWrapperX<TimingNode>()
                .eq(TimingNode::getTaskId, id));
    }
}
