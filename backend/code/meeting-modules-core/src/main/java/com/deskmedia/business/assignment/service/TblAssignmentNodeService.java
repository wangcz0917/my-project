package com.deskmedia.business.assignment.service;


import com.deskmedia.base.BaseService;
import com.deskmedia.business.assignment.entity.TblAssignmentNode;

import java.util.List;

/**
 * <p>
 * 任务节点表 服务类
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
public interface TblAssignmentNodeService extends BaseService<TblAssignmentNode> {
    List<String> getAssignmentNodeUser(String assignmentId);

    List<TblAssignmentNode> getAssignmentNodeList(String assignmentId, Integer status);

    Integer getAssignmentCompletionRate(String assignmentId);

    List<String> getAssignmentNodeUserName(String assignmentId);
}
