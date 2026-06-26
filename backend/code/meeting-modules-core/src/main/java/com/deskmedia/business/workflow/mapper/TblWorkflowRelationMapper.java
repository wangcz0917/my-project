package com.deskmedia.business.workflow.mapper;


import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import lombok.Data;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 流程关联表 Mapper 接口
 * </p>
 *
 * @author lyk
 * @since 2023-12-04
 */
@Mapper
public interface TblWorkflowRelationMapper extends BaseMapper<TblWorkflowRelation> {
    List<TblWorkflowRelation> getListByTblWorkflowRelation(TblWorkflowRelation tblWorkflowRelation);

    List<TblWorkflowRelation> findListByParams(@Param("params") Map<String, Object> params);
}


