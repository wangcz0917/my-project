package com.deskmedia.business.other.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.other.entity.TimingNode;
import com.deskmedia.business.other.mapper.TaskJobMapper;
import com.deskmedia.business.other.mapper.TimingNodeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author: zhangs
 * @date: 2020/1/10 18:00
 */
@Service
public class TimingNodeServiceImpl extends BaseServiceImpl<TimingNodeMapper, TimingNode> implements TimingNodeService {

    @Autowired
    private TimingNodeMapper timingNodeMapper;
    @Autowired
    private TaskJobMapper taskJobMapper;

    @Override
    public void deleteNodeTaskJob(String nodeId) {
        List<TimingNode> timingNodeList = timingNodeMapper.findTimingNodeInfoByNodeId(nodeId);
        if (CollectionUtil.isNotEmpty(timingNodeList)) {
            List<String> timingNodeIds = timingNodeList.stream().map(TimingNode::getPkid).collect(Collectors.toList());
            taskJobMapper.deleteTakJobByRelId(timingNodeIds);
            timingNodeMapper.deleteTimingNodeInfoByNodeId(nodeId);
        }
    }

    @Override
    public void deleteNodeListTaskJob(List<String> nodeIds) {
        List<TimingNode> timingNodeList = timingNodeMapper.findTimingNodeInfoByNodeIds(nodeIds);
        if (CollectionUtil.isNotEmpty(timingNodeList)) {
            List<String> timingNodeIds = timingNodeList.stream().map(TimingNode::getPkid).collect(Collectors.toList());
            taskJobMapper.deleteTakJobByRelId(timingNodeIds);
            timingNodeMapper.deleteTimingNodeInfoByNodeIds(nodeIds);
        }
    }
}
