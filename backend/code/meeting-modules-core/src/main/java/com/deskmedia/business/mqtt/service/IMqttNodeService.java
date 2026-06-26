package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mqtt.entity.IMqttNode;


import java.util.List;

public interface IMqttNodeService extends BaseService<IMqttNode> {

    //修改或新增
    void updateInsertMqttNode(String ClientId,int status);
    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取连接全部列表
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    IPage<IMqttNode> findIMqttNodePage(JSONObject params, Integer pageNo, Integer pageSize);

    ResultBean findIMqttNode(String pkid);

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改mqtt的配置
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    void updateMqttConfig(JSONObject params);

    /**
     * 批量删除终端时，删除可立控终端相关记录
     * @param nodeIds
     */
    public void deleteMqttNode(List<String> nodeIds);

    /**
     * 验证终端是否可以删除
     * @param roomNodeIds
     * @return
     */
    public ResultBean checkMqttNode(String roomNodeIds);
}
