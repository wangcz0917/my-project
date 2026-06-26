package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttUserGroup;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * Created on 2023/4/10.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttUserGroupMapper extends BaseMapper<IMqttUserGroup> {

    public IPage<IMqttUserGroup> findIMqttUserGroupParams(IPage<IMqttUserGroup> page, JSONObject params);
}
