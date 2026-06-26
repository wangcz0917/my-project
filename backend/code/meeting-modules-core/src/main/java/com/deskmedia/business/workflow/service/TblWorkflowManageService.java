package com.deskmedia.business.workflow.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.workflow.entity.TblWorkflowManage;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;

import java.util.List;
import java.util.Map;

public interface TblWorkflowManageService extends BaseService<TblWorkflowManage> {

    IPage<TblWorkflowManage> findPage(Integer pageNo, Integer pageSize, Map<String, Object> params);

    void insertAllWorkflow(TblWorkflowManage tblWorkflowManage, List<TblWorkflowNode> tblWorkflowNodeList);

    void updateAllWorkflow(TblWorkflowManage tblWorkflowManage, List<TblWorkflowNode> tblWorkflowNodeList);

    String insertAllWorkflowRelation(TblWorkflowManage tblWorkflowManage, List<TblWorkflowNode> tblWorkflowNodeList);

    /**
     * 初始化默认流程审批数据
     * @author chenjc
     * @date 2024-10-10 10:27
     */
    void initDefaultTblWorkflowManageData();
}

