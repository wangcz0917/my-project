package com.deskmedia.business.other.mapper;


import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.other.entity.TaskJob;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface TaskJobMapper extends BaseMapper<TaskJob> {

    /**
     * 根据关联timingnodeid删除定时任务
     * @param relIds
     */
    void deleteTakJobByRelId(@Param("relIds") List<String> relIds);
}