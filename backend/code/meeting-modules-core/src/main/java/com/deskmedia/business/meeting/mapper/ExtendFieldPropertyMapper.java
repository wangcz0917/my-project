package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.ExtendFieldProperty;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface ExtendFieldPropertyMapper extends BaseMapper<ExtendFieldProperty> {

    List<ExtendFieldProperty> findListByParams(@Param("params") Map<String, Object> params);

}
