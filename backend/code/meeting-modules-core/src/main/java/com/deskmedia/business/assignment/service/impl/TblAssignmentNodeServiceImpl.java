package com.deskmedia.business.assignment.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.assignment.entity.TblAssignmentNode;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecuteRecord;
import com.deskmedia.business.assignment.mapper.TblAssignmentNodeExecuteRecordMapper;
import com.deskmedia.business.assignment.mapper.TblAssignmentNodeMapper;
import com.deskmedia.business.assignment.service.TblAssignmentNodeExecuteService;
import com.deskmedia.business.assignment.service.TblAssignmentNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * <p>
 * 任务节点表 服务实现类
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Service
public class TblAssignmentNodeServiceImpl extends BaseServiceImpl<TblAssignmentNodeMapper, TblAssignmentNode> implements TblAssignmentNodeService {

    @Autowired
    private TblAssignmentNodeMapper tblAssignmentNodeMapper;
    @Autowired
    private TblAssignmentNodeExecuteService tblAssignmentNodeExecuteService;
    @Autowired
    private TblAssignmentNodeExecuteRecordMapper tblAssignmentNodeExecuteRecordMapper;

    @Override
    public List<String> getAssignmentNodeUser(String assignmentId) {
        return tblAssignmentNodeMapper.selectAssignmentNodeUser(assignmentId);
    }

    @Override
    public List<TblAssignmentNode> getAssignmentNodeList(String assignmentId, Integer status) {
        return null;
    }

    @Override
    public Integer getAssignmentCompletionRate(String assignmentId) {
//        TblAssignmentNode tblAssignmentNode = TblAssignmentNode.builder()
//                .assignmentId(assignmentId)
//                .build();
        List<TblAssignmentNode> nodes = this.list(new LambdaQueryWrapper<TblAssignmentNode>().eq(TblAssignmentNode::getAssignmentId, assignmentId));
        Integer all = nodes.size();
        Integer record = 0;
        for (TblAssignmentNode assignmentNode : nodes) {
//            TblAssignmentNodeExecute tblAssignmentNodeExecute = TblAssignmentNodeExecute.builder()
//                    .assignmentNodeId(assignmentNode.getPkid())
//                    .build();
            TblAssignmentNodeExecute tblAssignmentNodeExecute;
            List<TblAssignmentNodeExecute> executeList = tblAssignmentNodeExecuteService.list(new LambdaQueryWrapperX<TblAssignmentNodeExecute>()
                    .eq(TblAssignmentNodeExecute::getAssignmentNodeId, assignmentNode.getPkid()));
            if (CollectionUtil.isNotEmpty(executeList)) {
                tblAssignmentNodeExecute = executeList.get(0);
                TblAssignmentNodeExecuteRecord executeRecord = tblAssignmentNodeExecuteRecordMapper.queryAssignmentNodeExecuteRecordByTime(tblAssignmentNodeExecute.getPkid());
                if (executeRecord != null) {
                    record += (Optional.ofNullable(executeRecord.getRecordRate()).orElse(0));
                }
            }
        }
        return (record / all);
    }

    @Override
    public List<String> getAssignmentNodeUserName(String assignmentId) {
        return tblAssignmentNodeMapper.selectAssignmentNodeUserName(assignmentId);
    }
}
