package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.mqtt.entity.IMqttMessageRead;


import java.util.List;

public interface IMqttMessageReadService extends BaseService<IMqttMessageRead> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取消息阅读列表
     * @Author:yuanlingxiang
     * @Date:2023/4/6 16:04
     */
    IPage<IMqttMessageRead> findIMqttMessageReadPage(JSONObject params, Integer pageNo, Integer pageSize);

    /**
     * 将node接收到的指定消息改为已读
     */
    void updateMessageRead(String mqttMessageID,String receiverMac);

    /**
     * 批量删除终端时，删除阅读记录
     * @param nodeIds
     */
    public void deleteMessageReadList(List<String> nodeIds);
}
