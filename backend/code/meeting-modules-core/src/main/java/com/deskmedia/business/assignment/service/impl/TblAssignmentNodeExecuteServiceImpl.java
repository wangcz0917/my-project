package com.deskmedia.business.assignment.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;
import com.deskmedia.business.assignment.mapper.TblAssignmentNodeExecuteMapper;
import com.deskmedia.business.assignment.service.TblAssignmentNodeExecuteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 任务节点执行表 服务实现类
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Service
public class TblAssignmentNodeExecuteServiceImpl extends BaseServiceImpl<TblAssignmentNodeExecuteMapper, TblAssignmentNodeExecute> implements TblAssignmentNodeExecuteService {

    @Autowired
    private TblAssignmentNodeExecuteMapper tblAssignmentNodeExecuteMapper;

    @Override
    public List<TblAssignmentNodeExecute> queryListByTblAssignmentNodeExecuteService(TblAssignmentNodeExecute tblAssignmentNodeExecute) {
        return tblAssignmentNodeExecuteMapper.queryListByTblAssignmentNodeExecuteService(tblAssignmentNodeExecute);
    }

    @Override
    public TblAssignmentNodeExecute queryTblAssignmentNodeExecuteByPkid(String pkid) {
        return tblAssignmentNodeExecuteMapper.queryTblAssignmentNodeExecuteByPkid(pkid);
    }

    @Override
    public List<TblAssignmentNodeExecute> queryListByAssignmentId(String assignmentId) {
        return tblAssignmentNodeExecuteMapper.queryListByAssignmentId(assignmentId);
    }
}
