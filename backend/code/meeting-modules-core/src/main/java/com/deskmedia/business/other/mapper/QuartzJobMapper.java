package com.deskmedia.business.other.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.scheduler.pojo.QuartzJob;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * @author Jun
 */
@Mapper
public interface QuartzJobMapper extends BaseMapper<QuartzJob> {

}
