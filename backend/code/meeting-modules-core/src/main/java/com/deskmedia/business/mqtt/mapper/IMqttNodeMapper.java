package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttNode;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttNodeMapper extends BaseMapper<IMqttNode> {

    public IPage<IMqttNode> findIMqttNodeParams(IPage<IMqttNode> page, JSONObject params);
}
