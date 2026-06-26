package com.deskmedia.business.workflow.mapper;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.workflow.dto.TblWorkflowApprovalDTO;
import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * 流程节点审批表 Mapper 接口
 * </p>
 *
 * @author lyk
 * @since 2023-11-10
 */
@Mapper
public interface TblWorkflowApprovalMapper extends BaseMapper<TblWorkflowApproval> {
    int insertWorkflowApproval(TblWorkflowApproval workflowApproval);

    // 根据主键查询审批记录
    TblWorkflowApproval selectWorkflowApprovalById(String PKID);

    // 更新审批记录
    int updateWorkflowApproval(TblWorkflowApproval workflowApproval);

    // 根据主键删除审批记录
    int deleteWorkflowApprovalById(String PKID);

    List<TblWorkflowApprovalDTO> selectWorkflowApprovalByAll(@Param("workflowId") String workflowId, @Param("workflowNodeId") String workflowNodeId, @Param("approvalUser") String approvalUser, @Param("workflowApprovalStatus") Integer workflowApprovalStatus);

    IPage<TblWorkflowApprovalDTO> selectWorkflowApproval(IPage<TblWorkflowApprovalDTO> page, @Param("workflowId") String workflowId, @Param("workflowNodeId") String workflowNodeId, @Param("approvalUser") String approvalUser, @Param("workflowApprovalStatus") Integer workflowApprovalStatus, @Param("relationType") List<Integer> relationType);

    List<TblWorkflowApprovalDTO> selectWorkflowApprovalList(IPage<TblWorkflowApprovalDTO> page, @Param("workflowId") String workflowId, @Param("workflowNodeId") String workflowNodeId, @Param("approvalUser") String approvalUser, @Param("workflowApprovalStatusList") List<Integer> workflowApprovalStatusList, @Param("relationType") List<Integer> relationType);

    Integer countApproval(@Param("workflowId") String workflowId, @Param("workflowNodeId") String workflowNodeId, @Param("approvalUser") String approvalUser, @Param("workflowApprovalStatus") Integer workflowApprovalStatus, @Param("relationType") Integer relationType);
}
