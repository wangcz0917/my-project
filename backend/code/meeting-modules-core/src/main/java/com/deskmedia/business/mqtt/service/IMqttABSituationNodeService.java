package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.mqtt.entity.IMqttABSituationNode;


import java.util.List;

public interface IMqttABSituationNodeService extends BaseService<IMqttABSituationNode> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取场景终端列表
     * @Author:yuanlingxiang
     * @Date:2023/4/12 16:04
     */
    IPage<IMqttABSituationNode> findIMqttABSituationNodePage(JSONObject params, Integer pageNo, Integer pageSize);

    List<IMqttABSituationNode> findRelBySituationsAndNodes(List<String> situationIds,List<String> nodeIds);

    void saveRelBySituationAndNodes(String situationId,String nodeIds);

    void deleteRelBySituationsAndNodes(List<String> situationIds, List<String> nodeIds);

    /**
     * 批量删除终端时，删除场景终端记录
     * @param nodeIds
     */
    public void deleteSituNodeList(List<String> nodeIds);
}
