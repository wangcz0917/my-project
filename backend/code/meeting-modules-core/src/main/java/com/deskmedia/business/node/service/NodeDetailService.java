package com.deskmedia.business.node.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.node.entity.NodeDetail;

import java.util.List;
import java.util.Set;

public interface NodeDetailService extends BaseService<NodeDetail> {


    NodeDetail findByNodeId(String nodeId);

    List<NodeDetail> findByNodeIds(Set<String> nodeIds);

    NodeDetail saveNodeDetail(NodeDetail nodeDetail);

}
