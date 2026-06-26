package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttMdmGroup;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * Created on 2023/4/17.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttMdmGroupMapper extends BaseMapper<IMqttMdmGroup> {

    public IPage<IMqttMdmGroup> findIMqttMdmGroupParams(IPage<IMqttMdmGroup> page, JSONObject params);
}
