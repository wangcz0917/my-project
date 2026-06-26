package com.deskmedia.business.other.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.other.entity.TimingTask;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
public interface TimingTaskMapper extends BaseMapper<TimingTask> {
}