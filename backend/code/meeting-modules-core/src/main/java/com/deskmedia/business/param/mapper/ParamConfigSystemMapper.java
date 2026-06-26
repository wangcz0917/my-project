package com.deskmedia.business.param.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface ParamConfigSystemMapper extends BaseMapper<ParamConfigSystem> {


}
