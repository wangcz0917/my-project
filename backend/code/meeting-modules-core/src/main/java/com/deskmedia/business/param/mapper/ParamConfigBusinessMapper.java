package com.deskmedia.business.param.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface ParamConfigBusinessMapper extends BaseMapper<ParamConfigBusiness> {

    List<ParamConfigBusiness> findAllByBusinessIdAndConfigNos(@Param("businessId") String businessId, @Param("configNos") List<String> configNos);

    List<ParamConfigBusiness> findAllByBusinessIdsAndConfigNo(@Param("businessIds") List<String> businessIds, @Param("configNo") String configNo);
}
