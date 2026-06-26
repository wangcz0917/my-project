package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttMessage;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttMessageMapper extends BaseMapper<IMqttMessage> {

    public IPage<IMqttMessage> findIMqttMessageParams(IPage<IMqttMessage> page, JSONObject params);
}
