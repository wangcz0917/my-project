package com.deskmedia.business.mdmcontrol.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface MdmControlCollectMapper extends BaseMapper<MdmControlCollect> {


    List<MdmControlCollect> findListByParams(@Param("params") Map<String, Object> params);

}
