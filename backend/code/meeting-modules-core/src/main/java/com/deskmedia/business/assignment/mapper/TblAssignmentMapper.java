package com.deskmedia.business.assignment.mapper;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.assignment.entity.TblAssignment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * 任务主表 Mapper 接口
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Mapper
public interface TblAssignmentMapper extends BaseMapper<TblAssignment> {
    List<TblAssignment> queryTblAssignmentByIds(String[] ids);

    List<TblAssignment> queryListByTblAssignment(TblAssignment tblAssignment);

    IPage<TblAssignment> queryPageByTblAssignment(IPage<TblAssignment> page, @Param("tblAssignment") TblAssignment tblAssignment);

    TblAssignment queryTblAssignmentById(String id);
}
