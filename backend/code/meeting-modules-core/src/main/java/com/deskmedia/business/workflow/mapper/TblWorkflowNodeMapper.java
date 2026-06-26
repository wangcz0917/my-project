package com.deskmedia.business.workflow.mapper;


import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * 流程节点表 Mapper 接口
 * </p>
 *
 * @author lyk
 * @since 2023-11-10
 */
@Mapper
public interface TblWorkflowNodeMapper extends BaseMapper<TblWorkflowNode> {


    void insertWorkflowNode(TblWorkflowNode workflowNode);

    TblWorkflowNode selectWorkflowNodeById(String pkid);

    void updateWorkflowNode(TblWorkflowNode workflowNode);

    void deleteWorkflowNodeById(String pkid);

    Integer batchUpdateWorkflowNode(List<TblWorkflowNode> list);

    List<TblWorkflowNode> selectWorkflowNodeByWorkflowId(String workflowId);

    List<TblWorkflowNode> selectWorkflowNodeAndApprovalByWorkflowId(String workflowId);
}
