package com.deskmedia.business.assignment.service;


import com.deskmedia.base.BaseService;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;

import java.util.List;

/**
 * <p>
 * 任务节点执行表 服务类
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
public interface TblAssignmentNodeExecuteService extends BaseService<TblAssignmentNodeExecute> {
    public List<TblAssignmentNodeExecute> queryListByTblAssignmentNodeExecuteService(TblAssignmentNodeExecute tblAssignmentNodeExecute);

    public TblAssignmentNodeExecute queryTblAssignmentNodeExecuteByPkid(String pkid);

    public List<TblAssignmentNodeExecute> queryListByAssignmentId(String assignmentId);
}
