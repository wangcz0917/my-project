package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttABSituationNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created on 2023/4/12.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttABSituationNodeMapper extends BaseMapper<IMqttABSituationNode> {

    public IPage<IMqttABSituationNode> findIMqttABSituationNodeParams(IPage<IMqttABSituationNode> page, JSONObject params);

    List<IMqttABSituationNode> findRelBySituationsAndNodes(@Param("situationIds") List<String> situationIds, @Param("nodeIds") List<String> nodeIds);

    /**
     * 批量删除终端时，删除场景终端记录
     *
     * @param nodeIds
     * @return void
     * @author yuanlx
     * @date 2023年4月21日13:46:41
     */
    void deleteSituNodeList(@Param("nodeIds") List<String> nodeIds);
}
