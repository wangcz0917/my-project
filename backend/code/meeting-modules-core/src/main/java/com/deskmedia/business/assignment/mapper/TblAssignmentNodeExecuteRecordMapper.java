package com.deskmedia.business.assignment.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecuteRecord;

/**
 * <p>
 * 任务节点执行记录 Mapper 接口
 * </p>
 *
 * @author lyk
 * @since 2024-01-16
 */
public interface TblAssignmentNodeExecuteRecordMapper extends BaseMapper<TblAssignmentNodeExecuteRecord> {
    public TblAssignmentNodeExecuteRecord queryAssignmentNodeExecuteRecordByTime(String nodeExecuteId);
}
