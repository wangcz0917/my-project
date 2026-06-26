package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttScanSafeGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created on 2023/4/19.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttScanSafeGroupMapper extends BaseMapper<IMqttScanSafeGroup> {

    public IPage<IMqttScanSafeGroup> findIMqttScanSafeGroupParams(IPage<IMqttScanSafeGroup> page, JSONObject params);

    List<IMqttScanSafeGroup> findGroupRelScanSafe(@Param("groupIds") List<String> groupIds);
}
