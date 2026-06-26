package com.deskmedia.business.workflow.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.workflow.entity.TblWorkflowManage;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import com.deskmedia.business.workflow.mapper.TblWorkflowManageMapper;
import com.deskmedia.business.workflow.mapper.TblWorkflowNodeMapper;
import com.deskmedia.business.workflow.service.TblWorkflowManageService;
import com.deskmedia.business.workflow.service.TblWorkflowNodeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class TblWorkflowManageServiceImpl extends BaseServiceImpl<TblWorkflowManageMapper, TblWorkflowManage> implements TblWorkflowManageService {

    @Autowired
    private TblWorkflowNodeMapper tblWorkflowNodeMapper;
    @Autowired
    private TblWorkflowManageMapper tblWorkflowManageMapper;
    @Autowired
    private TblWorkflowNodeService tblWorkflowNodeService;

    @Override
    public IPage<TblWorkflowManage> findPage(Integer pageNo, Integer pageSize, Map<String, Object> params) {
        IPage<TblWorkflowManage> page = new Page<>(pageNo, pageSize);
        IPage<TblWorkflowManage> workflowManageList = tblWorkflowManageMapper.findListByParams(page, params);
        return workflowManageList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertAllWorkflow(TblWorkflowManage tblWorkflowManage, List<TblWorkflowNode> tblWorkflowNodeList) {
        try {
            tblWorkflowManageMapper.insert(tblWorkflowManage);
            tblWorkflowNodeMapper.insertBatch(tblWorkflowNodeList);
        } catch (Exception e) {
            log.error("Error during workflow insertion: {}", e.getMessage());
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAllWorkflow(TblWorkflowManage tblWorkflowManage, List<TblWorkflowNode> tblWorkflowNodeList) {
        try {
            tblWorkflowManageMapper.updateById(tblWorkflowManage);
            tblWorkflowNodeMapper.batchUpdateWorkflowNode(tblWorkflowNodeList);
        } catch (Exception e) {
            log.error("Error during workflow insertion: {}", e.getMessage());
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String insertAllWorkflowRelation(TblWorkflowManage tblWorkflowManage, List<TblWorkflowNode> tblWorkflowNodeList) {
        String workflowManageId = null;
        try {
            this.save(tblWorkflowManage);
            if (CollectionUtil.isNotEmpty(tblWorkflowNodeList)) {
                for (TblWorkflowNode tblWorkflowNode : tblWorkflowNodeList) {
                    tblWorkflowNode.setPkid(null);
                    tblWorkflowNode.setWorkflowId(tblWorkflowManage.getPkid());
                    tblWorkflowNode.setCreateTime(null);
                    tblWorkflowNode.setUpdateTime(null);
                }
                tblWorkflowNodeService.saveBatch(tblWorkflowNodeList);
            }
            workflowManageId = tblWorkflowManage.getPkid();
        } catch (Exception e) {
            log.error("Error during workflow insertion: {}", e.getMessage());
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }
        return workflowManageId;
    }

    @Override
    public void initDefaultTblWorkflowManageData() {
        long count = super.count(new LambdaQueryWrapperX<TblWorkflowManage>()
                .eq(TblWorkflowManage::getIsWorkflowTemplate, true));
        if (count == 0) {
            //保存会议流程模板
            log.info("初始化基础数据，审批流程模板，开始");
            {
                TblWorkflowManage tblWorkflowManage = TblWorkflowManage.builder()
                        .workflowName("会议审核模板")
                        .workflowType(0)
                        .isWorkflowTemplate(true)
                        .workflowStatus(0)
                        .build();
                boolean res = super.save(tblWorkflowManage);
                String workflowId = tblWorkflowManage.getPkid();
                List<TblWorkflowNode> tblWorkflowNodeList = Lists.newArrayList();
                tblWorkflowNodeList.add(TblWorkflowNode.builder()
                        .workflowId(workflowId)
                        .workflowNodeName("发起人")
                        .workflowNodeAction(0)
                        .workflowNodeStatus(0)
                        .workflowNodeSequence(0)
                        .workflowNodeUser("[]")
                        .build());
                tblWorkflowNodeList.add(TblWorkflowNode.builder()
                        .workflowId(workflowId)
                        .workflowNodeName("审批人")
                        .workflowNodeAction(1)
                        .workflowNodeStatus(0)
                        .workflowNodeSequence(1)
                        .workflowNodeType(5)
                        .workflowNodeUser("[]")
                        .build());
                tblWorkflowNodeList.add(TblWorkflowNode.builder()
                        .workflowId(workflowId)
                        .workflowNodeName("结束流程")
                        .workflowNodeAction(3)
                        .workflowNodeStatus(0)
                        .workflowNodeSequence(2)
                        .workflowNodeUser("[]")
                        .build());
                boolean result = tblWorkflowNodeService.saveBatch(tblWorkflowNodeList);
            }
            //保存议题审核流程模板
            {
                TblWorkflowManage tblWorkflowManage = TblWorkflowManage.builder()
                        .workflowName("议题审核模板")
                        .workflowType(3)
                        .isWorkflowTemplate(true)
                        .workflowStatus(0)
                        .build();
                boolean res = super.save(tblWorkflowManage);
                String workflowId = tblWorkflowManage.getPkid();
                List<TblWorkflowNode> tblWorkflowNodeList = Lists.newArrayList();
                tblWorkflowNodeList.add(TblWorkflowNode.builder()
                        .workflowId(workflowId)
                        .workflowNodeName("发起人")
                        .workflowNodeAction(0)
                        .workflowNodeStatus(0)
                        .workflowNodeSequence(0)
                        .workflowNodeUser("[]")
                        .build());
                tblWorkflowNodeList.add(TblWorkflowNode.builder()
                        .workflowId(workflowId)
                        .workflowNodeName("审批人")
                        .workflowNodeAction(1)
                        .workflowNodeStatus(0)
                        .workflowNodeSequence(1)
                        .workflowNodeType(2)
                        .workflowNodeUser("[]")
                        .build());
                tblWorkflowNodeList.add(TblWorkflowNode.builder()
                        .workflowId(workflowId)
                        .workflowNodeName("结束流程")
                        .workflowNodeAction(3)
                        .workflowNodeStatus(0)
                        .workflowNodeSequence(2)
                        .workflowNodeUser("[]")
                        .build());
                boolean result = tblWorkflowNodeService.saveBatch(tblWorkflowNodeList);
            }
            //保存议题任务审核流程模板
            {
                TblWorkflowManage tblWorkflowManage = TblWorkflowManage.builder()
                        .workflowName("任务审核模板")
                        .workflowType(2)
                        .isWorkflowTemplate(true)
                        .workflowStatus(0)
                        .build();
                boolean res = super.save(tblWorkflowManage);
                String workflowId = tblWorkflowManage.getPkid();
                List<TblWorkflowNode> tblWorkflowNodeList = Lists.newArrayList();
                tblWorkflowNodeList.add(TblWorkflowNode.builder()
                        .workflowId(workflowId)
                        .workflowNodeName("发起人")
                        .workflowNodeAction(0)
                        .workflowNodeStatus(0)
                        .workflowNodeSequence(0)
                        .workflowNodeUser("[]")
                        .build());
                tblWorkflowNodeList.add(TblWorkflowNode.builder()
                        .workflowId(workflowId)
                        .workflowNodeName("审批人")
                        .workflowNodeAction(1)
                        .workflowNodeStatus(0)
                        .workflowNodeSequence(1)
                        .workflowNodeType(2)
                        .workflowNodeUser("[]")
                        .build());
                tblWorkflowNodeList.add(TblWorkflowNode.builder()
                        .workflowId(workflowId)
                        .workflowNodeName("结束流程")
                        .workflowNodeAction(3)
                        .workflowNodeStatus(0)
                        .workflowNodeSequence(2)
                        .workflowNodeUser("[]")
                        .build());
                boolean result = tblWorkflowNodeService.saveBatch(tblWorkflowNodeList);
            }
        }
    }
}

