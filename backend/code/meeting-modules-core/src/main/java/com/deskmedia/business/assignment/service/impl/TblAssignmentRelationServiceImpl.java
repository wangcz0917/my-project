package com.deskmedia.business.assignment.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.assignment.entity.TblAssignmentNode;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecuteRecord;
import com.deskmedia.business.assignment.entity.TblAssignmentRelation;
import com.deskmedia.business.assignment.mapper.TblAssignmentRelationMapper;
import com.deskmedia.business.assignment.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 任务关联表 服务实现类
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Service
public class TblAssignmentRelationServiceImpl extends BaseServiceImpl<TblAssignmentRelationMapper, TblAssignmentRelation> implements TblAssignmentRelationService {

    @Autowired
    private TblAssignmentNodeService tblAssignmentNodeService;
    @Autowired
    private TblAssignmentService tblAssignmentService;
    @Autowired
    private TblAssignmentNodeExecuteService tblAssignmentNodeExecuteService;
    @Autowired
    private TblAssignmentNodeExecuteRecordService assignmentNodeExecuteRecordService;

    @Override
    public void deleteAllAssignment(String relationId) {
//        TblAssignmentRelation tblAssignmentRelation = TblAssignmentRelation.builder()
//                .relationId(relationId)
//                .build();
        List<TblAssignmentRelation> relationList = this.list(new LambdaQueryWrapper<TblAssignmentRelation>()
                .eq(TblAssignmentRelation::getRelationId, relationId));
        if (CollectionUtil.isNotEmpty(relationList)) {
            for (TblAssignmentRelation relation : relationList) {
//                TblAssignmentNode tblAssignmentNode = TblAssignmentNode.builder()
//                        .assignmentId(relation.getAssignmentId())
//                        .build();
                List<TblAssignmentNode> tblAssignmentNodes = tblAssignmentNodeService.list(new LambdaQueryWrapper<TblAssignmentNode>()
                        .eq(TblAssignmentNode::getAssignmentId, relation.getAssignmentId()));
                if (CollectionUtil.isNotEmpty(tblAssignmentNodes)) {
                    for (TblAssignmentNode node : tblAssignmentNodes) {
//                        TblAssignmentNodeExecute execute = TblAssignmentNodeExecute.builder()
//                                .assignmentNodeId(node.getPkid())
//                                .build();
                        List<TblAssignmentNodeExecute> executeList = tblAssignmentNodeExecuteService.list(new LambdaQueryWrapper<TblAssignmentNodeExecute>()
                                .eq(TblAssignmentNodeExecute::getAssignmentNodeId, node.getPkid()));
                        if (CollectionUtil.isNotEmpty(executeList)) {
//                            TblAssignmentNodeExecuteRecord tblAssignmentNodeExecuteRecord = TblAssignmentNodeExecuteRecord.builder()
//                                    .nodeExecuteId(executeList.get(0).getPkid())
//                                    .build();
                            assignmentNodeExecuteRecordService.removeById(executeList.get(0).getPkid());
                        }
                        tblAssignmentNodeExecuteService.remove(new LambdaQueryWrapper<TblAssignmentNodeExecute>()
                                .eq(TblAssignmentNodeExecute::getAssignmentNodeId, node.getPkid()));
                        tblAssignmentNodeService.removeById(node.getPkid());
                    }
                }
                tblAssignmentService.removeById(relation.getAssignmentId());
                this.removeById(relation.getPkid());
            }
        }

    }
}
