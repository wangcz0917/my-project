package com.deskmedia.business.node.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.node.entity.NodeRunning;
import com.deskmedia.business.node.mapper.NodeRunningMapper;
import com.deskmedia.business.node.service.NodeRunningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NodeRunningServiceImpl extends BaseServiceImpl<NodeRunningMapper, NodeRunning> implements NodeRunningService {

    @Autowired
    private NodeRunningMapper nodeRunningMapper;

    @Override
    public List<NodeRunning> queryRunningNode() {
        return nodeRunningMapper.queryRunningNode();
    }
}
