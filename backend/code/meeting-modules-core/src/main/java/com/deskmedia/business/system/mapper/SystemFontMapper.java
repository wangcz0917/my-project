package com.deskmedia.business.system.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.system.entity.SystemFont;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface SystemFontMapper extends BaseMapper<SystemFont> {

    List<SystemFont> findListByParams(@Param("params") Map<String, Object> params);

    IPage<SystemFont> findPageByParams(IPage<SystemFont> page, @Param("params") Map<String, Object> params);
}
