package com.deskmedia.business.mqtt.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.mqtt.entity.IMqttMdmGroup;
import com.deskmedia.business.mqtt.entity.IMqttMessageRead;
import com.deskmedia.business.mqtt.mapper.IMqttMessageReadMapper;
import com.deskmedia.business.mqtt.service.IMqttMessageReadService;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttMessageReadServiceImpl extends BaseServiceImpl<IMqttMessageReadMapper, IMqttMessageRead> implements IMqttMessageReadService {

    private static Logger logger = LoggerFactory.getLogger(IMqttMessageReadServiceImpl.class);

    @Resource
    private IMqttMessageReadMapper imqttMessageReadMapper;

    @Override
    public IPage<IMqttMessageRead> findIMqttMessageReadPage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttMessageRead> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return imqttMessageReadMapper.findIMqttMessageReadParams(page, params);
    }

    @Override
    public void updateMessageRead(String mqttMessageID, String receiverMac) {
        imqttMessageReadMapper.updateMessageRead(mqttMessageID, receiverMac);
    }

    @Override
    public void deleteMessageReadList(List<String> nodeIds) {
        imqttMessageReadMapper.deleteMessageReadList(nodeIds);
    }
}
