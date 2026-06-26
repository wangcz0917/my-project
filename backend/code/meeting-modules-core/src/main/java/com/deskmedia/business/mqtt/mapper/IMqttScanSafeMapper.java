package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttScanSafe;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created on 2023/4/18.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttScanSafeMapper extends BaseMapper<IMqttScanSafe> {

    public IPage<IMqttScanSafe> findIMqttScanSafeParams(IPage<IMqttScanSafe> page, JSONObject params);

    List<IMqttScanSafe> findByIds(@Param("ids") List<String> ids);
}
