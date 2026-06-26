package com.deskmedia.business.other.service.impl;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.other.entity.TimingNode;
import com.deskmedia.business.other.entity.TimingTask;

import java.util.List;

/**
 * @author: zhangs
 * @date: 2020/1/10 17:59
 */
public interface TimingTaskService extends BaseService<TimingTask> {
    IPage<TimingTask> selectList(IPage<TimingTask> page, String search);

    int addTimingTask(TimingTask timingTask);
    int updateTimingTask(TimingTask timingTask);
    int dels(List<String> ids);
    int updateStatus(String id,Integer status);

    List<TimingNode> getNodes(String id);
}
