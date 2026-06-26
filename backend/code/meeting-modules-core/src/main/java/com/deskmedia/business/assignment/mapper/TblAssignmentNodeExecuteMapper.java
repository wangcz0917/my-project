package com.deskmedia.business.assignment.mapper;


import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecute;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * 任务节点执行表 Mapper 接口
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Mapper
public interface TblAssignmentNodeExecuteMapper extends BaseMapper<TblAssignmentNodeExecute> {
    List<TblAssignmentNodeExecute> queryListByTblAssignmentNodeExecuteService(TblAssignmentNodeExecute tblAssignmentNodeExecute);

    TblAssignmentNodeExecute queryTblAssignmentNodeExecuteByPkid(@Param("pkid")String pkid);

    List<TblAssignmentNodeExecute> queryListByAssignmentId(@Param("assignmentId") String assignmentId);
}
