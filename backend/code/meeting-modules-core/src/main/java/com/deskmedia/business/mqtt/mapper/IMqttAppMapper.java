package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttApp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttAppMapper extends BaseMapper<IMqttApp> {

    public IPage<IMqttApp> findIMqttAppParams(IPage<IMqttApp> page, JSONObject params);

    public Integer updateTypeByIds(@Param("ids") List<String> ids, @Param("aType") Integer aType);

    List<IMqttApp> findByIds(@Param("ids") List<String> ids);
}
