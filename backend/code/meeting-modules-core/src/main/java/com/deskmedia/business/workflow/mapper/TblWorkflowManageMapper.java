package com.deskmedia.business.workflow.mapper;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.workflow.entity.TblWorkflowManage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 流程管理表 Mapper 接口
 * </p>
 *
 * @author lyk
 * @since 2023-11-10
 */
@Mapper
public interface TblWorkflowManageMapper extends BaseMapper<TblWorkflowManage> {

    IPage<TblWorkflowManage> findListByParams(IPage<TblWorkflowManage> page, @Param("params") Map<String, Object> params);

    // 插入一条流程管理记录
    int insertWorkflowManage(TblWorkflowManage workflowManage);

    // 根据主键查询流程管理记录
    TblWorkflowManage selectWorkflowManageById(String PKID);

    // 更新流程管理记录
    int updateWorkflowManage(TblWorkflowManage workflowManage);

    // 根据主键删除流程管理记录
    int deleteWorkflowManageById(String PKID);

    //插入流程返回主键id
    void insertRelationWorkflowManage(TblWorkflowManage workflowManage);
}
