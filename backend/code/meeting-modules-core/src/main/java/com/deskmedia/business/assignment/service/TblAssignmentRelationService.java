package com.deskmedia.business.assignment.service;


import com.deskmedia.base.BaseService;
import com.deskmedia.business.assignment.entity.TblAssignmentRelation;

/**
 * <p>
 * 任务关联表 服务类
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
public interface TblAssignmentRelationService extends BaseService<TblAssignmentRelation> {
     public void deleteAllAssignment(String relationId);
}
