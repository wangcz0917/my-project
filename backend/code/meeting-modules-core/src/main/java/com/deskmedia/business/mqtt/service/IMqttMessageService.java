package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.mqtt.entity.IMqttMessage;


import java.util.List;

public interface IMqttMessageService extends BaseService<IMqttMessage> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取消息全部列表
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    IPage<IMqttMessage> findIMqttMessagePage(JSONObject params, Integer pageNo, Integer pageSize);

    IMqttMessage saveIMqttMessage(IMqttMessage imqttMessage);

    void deleteIMqttMessages(String ids);

    //查询消息所属终端的mac，返回null代表所有mac都满足
    public List<String> findNodeMacByIMqttMessageId(String imqttMessageId);

}
