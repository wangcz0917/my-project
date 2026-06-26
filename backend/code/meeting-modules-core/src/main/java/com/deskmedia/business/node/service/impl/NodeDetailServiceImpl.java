package com.deskmedia.business.node.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.node.entity.NodeDetail;
import com.deskmedia.business.node.mapper.NodeDetailMapper;
import com.deskmedia.business.node.service.NodeDetailService;
import com.deskmedia.exception.OtherException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;


@Service
public class NodeDetailServiceImpl extends BaseServiceImpl<NodeDetailMapper, NodeDetail> implements NodeDetailService {


    @Autowired
    private NodeDetailMapper nodeDetailMapper;


    @Override
    public NodeDetail findByNodeId(String nodeId) {
//        NodeDetail nodeDetailParam = new NodeDetail();
//        nodeDetailParam.setNodeId(nodeId);
//        return super.queryOne(nodeDetailParam);
        return super.getOne(new LambdaQueryWrapperX<NodeDetail>()
                .eq(NodeDetail::getNodeId, nodeId));
    }


    @Override
    public List<NodeDetail> findByNodeIds(Set<String> nodeIds) {

        if(CollUtil.isEmpty(nodeIds)){
            return new ArrayList<>();
        }

        nodeIds.removeIf(BaseEntity::invalidPrimaryKey);
//        Weekend<NodeDetail> nodeDetailWeekend = Weekend.of(NodeDetail.class);
//        WeekendCriteria<NodeDetail, Object> nodeDetailObjectWeekendCriteria = nodeDetailWeekend.weekendCriteria();
//        nodeDetailObjectWeekendCriteria.andIn(NodeDetail::getNodeId, nodeIds);
//        return super.findListByExample(nodeDetailWeekend);
        return super.list(new LambdaQueryWrapperX<NodeDetail>()
                .in(NodeDetail::getNodeId, nodeIds));
    }

    @Override
    public NodeDetail saveNodeDetail(NodeDetail nodeDetailParam) {

        if(BaseEntity.invalidPrimaryKey(nodeDetailParam.getNodeId())){
           throw new OtherException("添加终端详细信息时，终端id不能为空");
        }

        super.saveOrUpdate(nodeDetailParam);
        return nodeDetailParam;
    }
}
