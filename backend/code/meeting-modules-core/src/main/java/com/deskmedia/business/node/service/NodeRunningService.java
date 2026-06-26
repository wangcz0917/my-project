package com.deskmedia.business.node.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.node.entity.NodeRunning;

import java.util.List;

public interface NodeRunningService extends BaseService<NodeRunning> {
    List<NodeRunning> queryRunningNode();
}
