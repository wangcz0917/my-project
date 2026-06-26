package com.deskmedia.business.assignment.mapper;


import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.assignment.entity.TblAssignmentNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * 任务节点表 Mapper 接口
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Mapper
public interface TblAssignmentNodeMapper extends BaseMapper<TblAssignmentNode> {
    List<String> selectAssignmentNodeUser(@Param("assignmentId") String assignmentId);

    List<String> selectAssignmentNodeUserName(@Param("assignmentId") String assignmentId);
}
