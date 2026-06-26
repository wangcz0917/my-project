package com.deskmedia.business.assignment.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.assignment.entity.TblAssignmentRelation;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * 任务关联表 Mapper 接口
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Mapper
public interface TblAssignmentRelationMapper extends BaseMapper<TblAssignmentRelation> {

}
