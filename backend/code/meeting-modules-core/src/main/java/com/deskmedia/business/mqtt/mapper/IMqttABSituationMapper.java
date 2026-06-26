package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttABSituation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created on 2023/4/10.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttABSituationMapper extends BaseMapper<IMqttABSituation> {

    public IPage<IMqttABSituation> findIMqttABSituationParams(IPage<IMqttABSituation> page, JSONObject params);

    public List<IMqttABSituation> findIMqttABSituationByNode(JSONObject params);

    public List<IMqttABSituation> findIMqttABSituationByScanSafe(JSONObject params);

    List<IMqttABSituation> findByIds(@Param("ids") List<String> ids);

    public Integer autoUpdateSituationSwitch();
}
