package com.deskmedia.business.assignment.service;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.assignment.entity.TblAssignment;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 任务主表 服务类
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
public interface TblAssignmentService extends BaseService<TblAssignment> {
    List<TblAssignment> queryListByIds(String[] ids);

    List<TblAssignment> queryListByTblAssignment(TblAssignment tblAssignment);

    IPage<TblAssignment> queryPageByTblAssignment(IPage<TblAssignment> page, TblAssignment tblAssignment);

    ResultBean addTblAssignment(JSONObject params);

    TblAssignment queryTblAssignmentById(String id);


    void delete(Set<String> ids);

}
