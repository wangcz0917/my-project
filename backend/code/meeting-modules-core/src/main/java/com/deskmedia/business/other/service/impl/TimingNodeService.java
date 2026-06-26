package com.deskmedia.business.other.service.impl;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.other.entity.TimingNode;

import java.util.List;

/**
 * @author: zhangs
 * @date: 2020/1/10 18:00
 */
public interface TimingNodeService extends BaseService<TimingNode> {

    /**
     * 删除终端关联的定时任务数据
     * @param nodeId
     */
    void deleteNodeTaskJob(String nodeId);

    /**
     * 批量删除终端时，删除终端关联的定时任务数据
     *
     * @param nodeIds
     * @return void
     * @author zhouxiong
     * @date 2022年12月14日13:46:41
     */
    void deleteNodeListTaskJob(List<String> nodeIds);
}
