package com.deskmedia.business.room.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.room.entity.Area;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface AreaMapper extends BaseMapper<Area> {

    List<Area> findListByParams(@Param("params") Map<String, Object> params);

}
