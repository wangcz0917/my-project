package com.deskmedia.business.workflow.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.workflow.dto.TblWorkflowApprovalDTO;
import com.deskmedia.business.workflow.entity.TblWorkflowApproval;

import java.util.List;

public interface TblWorkflowApprovalService extends BaseService<TblWorkflowApproval> {
    IPage<TblWorkflowApprovalDTO> getWorkApprovalList(IPage<TblWorkflowApprovalDTO> page, String workflowId, String workflowNodeId, String approvalUser, Integer workflowApprovalStatus, List<Integer> relationType);

    List<TblWorkflowApprovalDTO> getWorkApprovalList(IPage<TblWorkflowApprovalDTO> page, String workflowId, String workflowNodeId, String approvalUser, List<Integer> workflowApprovalStatusList, List<Integer> relationType);


    void modifyWorkApproval(JSONObject params);

    Integer countApproval(String workflowId, String workflowNodeId, String approvalUser, Integer workflowApprovalStatus, Integer relationType);

}
